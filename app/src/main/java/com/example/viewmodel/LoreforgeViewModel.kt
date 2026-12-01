package com.example.viewmodel

import android.content.Context
import android.graphics.Bitmap
import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.local.ArtStorage
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CampaignMode
import com.example.data.model.CharacterSheet
import com.example.data.model.Combatant
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry
import com.example.data.model.MessageSender
import com.example.data.model.QuestStatus
import com.example.data.model.UiState
import com.example.data.repository.LoreforgeRepository
import com.example.data.srd.OfflineOracleAndRules
import com.example.utils.DiceEngine
import com.example.utils.DiceRollResult
import com.example.utils.PdfExporter
import com.example.utils.RollMode
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

private const val TAG = "LoreforgeVM"
private const val STOP_TIMEOUT_MILLIS = 5000L

@OptIn(ExperimentalCoroutinesApi::class)
class LoreforgeViewModel(
    private val repository: LoreforgeRepository,
    private val artStorage: ArtStorage
) : ViewModel() {

    val charactersState: StateFlow<UiState<List<CharacterSheet>>> =
        repository.observeCharacters()
            .toUiStateFlow("Failed to load characters")

    val homebrewState: StateFlow<UiState<List<HomebrewEntry>>> =
        repository.observeHomebrew()
            .toUiStateFlow("Failed to load homebrew")

    val campaignsState: StateFlow<UiState<List<Campaign>>> =
        repository.observeCampaigns()
            .toUiStateFlow("Failed to load quests")

    val encountersState: StateFlow<UiState<List<Encounter>>> =
        repository.observeEncounters()
            .toUiStateFlow("Failed to load encounters")

    private val _selectedCampaignId = MutableStateFlow<String?>(null)
    val selectedCampaignId: StateFlow<String?> = _selectedCampaignId.asStateFlow()

    val campaignMessagesState: StateFlow<UiState<List<CampaignMessage>>> =
        _selectedCampaignId.flatMapLatest { campId ->
            if (campId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeCampaignMessages(campId)
                    .toUiStateFlow("Failed to load quest log")
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _soloQuickActions = MutableStateFlow(
        listOf("Inspect the surroundings", "Roll the Solo Oracle", "Ready my weapon")
    )
    val soloQuickActions: StateFlow<List<String>> = _soloQuickActions.asStateFlow()

    private val _savedArtFiles = MutableStateFlow(artStorage.listSavedArtFiles())
    val savedArtFiles: StateFlow<List<String>> = _savedArtFiles.asStateFlow()

    private val _diceHistory = MutableStateFlow<List<DiceRollResult>>(emptyList())
    val diceHistory: StateFlow<List<DiceRollResult>> = _diceHistory.asStateFlow()

    private val _latestRoll = MutableStateFlow<DiceRollResult?>(null)
    val latestRoll: StateFlow<DiceRollResult?> = _latestRoll.asStateFlow()

    private val _snackbarMessages = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val snackbarMessages: SharedFlow<String> = _snackbarMessages.asSharedFlow()

    // --- DICE ---

    fun rollDice(
        sides: Int,
        count: Int = 1,
        modifier: Int = 0,
        label: String = "${count}d$sides",
        mode: RollMode = RollMode.NORMAL
    ): DiceRollResult {
        val result = DiceEngine.rollDie(sides, count, modifier, label, mode)
        _latestRoll.value = result
        _diceHistory.value = (listOf(result) + _diceHistory.value).take(25)
        return result
    }

    fun clearDiceHistory() {
        _diceHistory.value = emptyList()
        _latestRoll.value = null
    }

    // --- CHARACTERS ---

    fun createCharacter(sheet: CharacterSheet, onCreated: (String) -> Unit = {}) {
        viewModelScope.launch {
            repository.createCharacter(sheet)
                .onSuccess { id ->
                    _snackbarMessages.tryEmit("${sheet.name} saved locally!")
                    onCreated(id)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to save character")
                }
        }
    }

    fun updateCharacterFields(characterId: String, updates: Map<String, Any>, toast: String? = null) {
        viewModelScope.launch {
            repository.updateCharacterFields(characterId, updates)
                .onSuccess {
                    if (!toast.isNullOrBlank()) _snackbarMessages.tryEmit(toast)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to update character")
                }
        }
    }

    fun deleteCharacter(characterId: String, onDeleted: () -> Unit = {}) {
        viewModelScope.launch {
            repository.deleteCharacter(characterId)
                .onSuccess {
                    _snackbarMessages.tryEmit("Character removed")
                    onDeleted()
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to delete character")
                }
        }
    }

    fun exportCharacterPdf(context: Context, sheet: CharacterSheet) {
        viewModelScope.launch {
            PdfExporter.exportCharacterSheetPdf(context, sheet)
                .onSuccess { file ->
                    PdfExporter.sharePdfFile(context, file)
                    _snackbarMessages.tryEmit("Exported ${sheet.name}_sheet.pdf")
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit("PDF export failed: ${e.localizedMessage ?: "error"}")
                }
        }
    }

    // --- HOMEBREW ---

    fun createHomebrew(entry: HomebrewEntry, onSaved: () -> Unit = {}) {
        viewModelScope.launch {
            repository.createHomebrew(entry)
                .onSuccess {
                    _snackbarMessages.tryEmit("${entry.name} added to your Forge!")
                    onSaved()
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to save homebrew")
                }
        }
    }

    fun deleteHomebrew(entryId: String) {
        viewModelScope.launch {
            repository.deleteHomebrew(entryId)
                .onSuccess { _snackbarMessages.tryEmit("Homebrew deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Delete failed") }
        }
    }

    // --- OFFLINE QUEST JOURNAL & TABLETOP ORACLE ---

    fun selectCampaign(campaignId: String?) {
        _selectedCampaignId.value = campaignId
    }

    fun startSoloCampaign(
        title: String,
        setting: String,
        openingHook: String,
        hero: CharacterSheet?,
        onStarted: (String) -> Unit
    ) {
        viewModelScope.launch {
            val campaign = Campaign(
                title = title,
                mode = CampaignMode.SOLO.name,
                setting = setting,
                characterId = hero?.id ?: "",
                characterName = hero?.name ?: "Solo Adventurer",
                summary = openingHook.take(240),
                turnCount = 1,
                questStatus = QuestStatus.ACTIVE.name
            )
            val openingMsg = CampaignMessage(
                sender = MessageSender.DM.name,
                content = openingHook,
                suggestedCheck = "Perception DC 12",
                rollSummary = ""
            )
            repository.createCampaignWithOpening(campaign, openingMsg)
                .onSuccess { id ->
                    _selectedCampaignId.value = id
                    onStarted(id)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Could not start quest")
                }
        }
    }

    fun sendSoloAction(
        campaign: Campaign,
        actionText: String,
        rollSummary: String = "",
        rollOracle: Boolean = true
    ) {
        if (campaign.questStatus == QuestStatus.COMPLETED.name) {
            _snackbarMessages.tryEmit("This quest is completed. Start a new adventure!")
            return
        }
        viewModelScope.launch {
            val playerMsg = CampaignMessage(
                campaignId = campaign.id,
                sender = if (rollSummary.isNotBlank()) MessageSender.ROLL.name else MessageSender.PLAYER.name,
                content = actionText,
                suggestedCheck = "",
                rollSummary = rollSummary
            )
            val appendPlayerRes = repository.appendCampaignTurn(
                campaignId = campaign.id,
                message = playerMsg,
                newTurnCount = campaign.turnCount + 1
            )
            if (appendPlayerRes.isFailure) {
                _snackbarMessages.tryEmit(appendPlayerRes.exceptionOrNull()?.localizedMessage ?: "Failed to record turn")
                return@launch
            }

            if (rollOracle) {
                val prompt = OfflineOracleAndRules.rollOracleTurn(actionText, rollSummary)
                _soloQuickActions.value = prompt.quickActions
                val dmMsg = CampaignMessage(
                    campaignId = campaign.id,
                    sender = MessageSender.DM.name,
                    content = prompt.narration,
                    suggestedCheck = prompt.suggestedCheck,
                    rollSummary = ""
                )
                repository.appendCampaignTurn(
                    campaignId = campaign.id,
                    message = dmMsg,
                    newTurnCount = campaign.turnCount + 2
                )
            }
        }
    }

    fun completeCampaign(campaignId: String, summary: String) {
        viewModelScope.launch {
            repository.completeCampaign(campaignId, summary)
                .onSuccess { _snackbarMessages.tryEmit("Quest marked Complete!") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to complete quest") }
        }
    }

    fun deleteCampaign(campaignId: String) {
        viewModelScope.launch {
            if (_selectedCampaignId.value == campaignId) _selectedCampaignId.value = null
            repository.deleteCampaign(campaignId)
                .onSuccess { _snackbarMessages.tryEmit("Quest deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Delete failed") }
        }
    }

    // --- DM ENCOUNTERS ---

    fun createEncounter(name: String, initialCombatants: List<Combatant>) {
        viewModelScope.launch {
            val sorted = initialCombatants.sortedByDescending { it.initiative }
            repository.createEncounter(
                Encounter(name = name, round = 1, activeIndex = 0, combatants = sorted)
            ).onSuccess {
                _snackbarMessages.tryEmit("Encounter '$name' created")
            }.onFailure { e ->
                _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to create encounter")
            }
        }
    }

    fun updateEncounter(encounter: Encounter) {
        viewModelScope.launch {
            repository.updateEncounter(encounter)
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to update encounter")
                }
        }
    }

    fun deleteEncounter(encounterId: String) {
        viewModelScope.launch {
            repository.deleteEncounter(encounterId)
                .onSuccess { _snackbarMessages.tryEmit("Encounter deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to delete encounter") }
        }
    }

    // --- LOCAL PORTRAITS ---

    fun savePortraitBitmap(bitmap: Bitmap, onSaved: (String) -> Unit = {}) {
        viewModelScope.launch {
            artStorage.saveBitmap(bitmap)
                .onSuccess { fileName ->
                    _savedArtFiles.value = artStorage.listSavedArtFiles()
                    _snackbarMessages.tryEmit("Portrait saved to vault")
                    onSaved(fileName)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to save portrait")
                }
        }
    }

    fun deletePortrait(fileName: String) {
        artStorage.deleteArtFile(fileName)
        _savedArtFiles.value = artStorage.listSavedArtFiles()
    }

    fun loadArtBitmap(fileName: String): Bitmap? = artStorage.loadArtFile(fileName)

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                if (error is CancellationException) throw error
                Log.w(TAG, fallbackError, error)
                emit(UiState.Error(error.localizedMessage ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    companion object {
        fun provideFactory(): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                LoreforgeViewModel(
                    repository = LoreforgeRepository(app),
                    artStorage = ArtStorage(app)
                )
            }
        }
    }
}
