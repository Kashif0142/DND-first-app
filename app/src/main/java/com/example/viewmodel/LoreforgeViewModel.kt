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
import com.example.R
import com.example.data.ai.LoreforgeAiRepository
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CampaignMode
import com.example.data.model.CharacterSheet
import com.example.data.model.Combatant
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry
import com.example.data.model.ImageGenUiState
import com.example.data.model.MessageSender
import com.example.data.model.QuestStatus
import com.example.data.model.UiState
import com.example.data.repository.LoreforgeRepository
import com.example.utils.DiceEngine
import com.example.utils.DiceRollResult
import com.example.utils.PdfExporter
import com.example.utils.RollMode
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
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
    private val aiRepository: LoreforgeAiRepository,
    private val currentUserId: String
) : ViewModel() {

    val charactersState: StateFlow<UiState<List<CharacterSheet>>> =
        repository.observeCharacters(currentUserId)
            .toUiStateFlow("Failed to load characters")

    val homebrewState: StateFlow<UiState<List<HomebrewEntry>>> =
        repository.observeHomebrew(currentUserId)
            .toUiStateFlow("Failed to load homebrew")

    val campaignsState: StateFlow<UiState<List<Campaign>>> =
        repository.observeCampaigns(currentUserId)
            .toUiStateFlow("Failed to load campaigns")

    val encountersState: StateFlow<UiState<List<Encounter>>> =
        repository.observeEncounters(currentUserId)
            .toUiStateFlow("Failed to load encounters")

    private val _selectedCampaignId = MutableStateFlow<String?>(null)
    val selectedCampaignId: StateFlow<String?> = _selectedCampaignId.asStateFlow()

    val campaignMessagesState: StateFlow<UiState<List<CampaignMessage>>> =
        _selectedCampaignId.flatMapLatest { campId ->
            if (campId.isNullOrBlank()) {
                flowOf(UiState.Success(emptyList()))
            } else {
                repository.observeCampaignMessages(currentUserId, campId)
                    .toUiStateFlow("Failed to load campaign log")
            }
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), UiState.Loading)

    private val _soloQuickActions = MutableStateFlow<List<String>>(
        listOf("Inspect the chamber carefully", "Listen for footsteps", "Ready my weapon")
    )
    val soloQuickActions: StateFlow<List<String>> = _soloQuickActions.asStateFlow()

    private val _dmThinking = MutableStateFlow(false)
    val dmThinking: StateFlow<Boolean> = _dmThinking.asStateFlow()

    private val _oracleState = MutableStateFlow<UiState<String>?>(null)
    val oracleState: StateFlow<UiState<String>?> = _oracleState.asStateFlow()

    private val _artState = MutableStateFlow<ImageGenUiState>(ImageGenUiState.Idle)
    val artState: StateFlow<ImageGenUiState> = _artState.asStateFlow()

    private val _savedArtFiles = MutableStateFlow<List<String>>(aiRepository.listSavedArtFiles())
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
            repository.createCharacter(currentUserId, sheet)
                .onSuccess { id ->
                    _snackbarMessages.tryEmit("${sheet.name} forged and synced!")
                    onCreated(id)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to save character")
                }
        }
    }

    fun updateCharacterFields(characterId: String, updates: Map<String, Any>, toast: String? = null) {
        viewModelScope.launch {
            repository.updateCharacterFields(currentUserId, characterId, updates)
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
            repository.deleteCharacter(currentUserId, characterId)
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
            repository.createHomebrew(currentUserId, entry)
                .onSuccess {
                    _snackbarMessages.tryEmit("${entry.name} added to your Forge!")
                    onSaved()
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to save homebrew")
                }
        }
    }

    fun updateHomebrew(entryId: String, updates: Map<String, Any>) {
        viewModelScope.launch {
            repository.updateHomebrewFields(currentUserId, entryId, updates)
                .onSuccess { _snackbarMessages.tryEmit("Homebrew updated") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Update failed") }
        }
    }

    fun deleteHomebrew(entryId: String) {
        viewModelScope.launch {
            repository.deleteHomebrew(currentUserId, entryId)
                .onSuccess { _snackbarMessages.tryEmit("Homebrew deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Delete failed") }
        }
    }

    // --- SOLO AI CAMPAIGNS ---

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
            _dmThinking.value = true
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
            // Ask Gemini DM to set the vivid opening scene based on the hook & hero
            val aiResult = aiRepository.runSoloDmTurn(
                questTitle = title,
                setting = setting,
                hero = hero,
                recentHistory = emptyList(),
                playerInput = "Begin the adventure with this opening hook: $openingHook. Introduce the first dilemma."
            )

            val openingMsg = aiResult.fold(
                onSuccess = { dm ->
                    _soloQuickActions.value = dm.quickActions
                    CampaignMessage(
                        sender = MessageSender.DM.name,
                        content = dm.narration,
                        suggestedCheck = dm.suggestedCheck,
                        rollSummary = ""
                    )
                },
                onFailure = { err ->
                    // Still surface AI error clearly if offline or App Check issue, while preserving hook
                    _snackbarMessages.tryEmit("AI DM note: ${err.localizedMessage ?: "Using starter hook"}")
                    CampaignMessage(
                        sender = MessageSender.DM.name,
                        content = openingHook,
                        suggestedCheck = "Perception DC 12",
                        rollSummary = ""
                    )
                }
            )

            repository.createCampaignWithOpening(currentUserId, campaign, openingMsg)
                .onSuccess { id ->
                    _selectedCampaignId.value = id
                    onStarted(id)
                }
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Could not start campaign")
                }
            _dmThinking.value = false
        }
    }

    fun sendSoloAction(
        campaign: Campaign,
        hero: CharacterSheet?,
        history: List<CampaignMessage>,
        actionText: String,
        rollSummary: String = ""
    ) {
        if (campaign.questStatus == QuestStatus.COMPLETED.name) {
            _snackbarMessages.tryEmit("This quest is completed. Start a new adventure!")
            return
        }
        viewModelScope.launch {
            _dmThinking.value = true
            val playerMsg = CampaignMessage(
                campaignId = campaign.id,
                sender = if (rollSummary.isNotBlank()) MessageSender.ROLL.name else MessageSender.PLAYER.name,
                content = actionText,
                suggestedCheck = "",
                rollSummary = rollSummary
            )
            val appendPlayerRes = repository.appendCampaignTurn(
                userId = currentUserId,
                campaignId = campaign.id,
                message = playerMsg,
                newTurnCount = campaign.turnCount + 1
            )
            if (appendPlayerRes.isFailure) {
                _dmThinking.value = false
                _snackbarMessages.tryEmit(appendPlayerRes.exceptionOrNull()?.localizedMessage ?: "Failed to record turn")
                return@launch
            }

            val recentLines = history.takeLast(6).map { "${it.sender}: ${it.content}" }
            val combinedInput = if (rollSummary.isNotBlank()) "$actionText [$rollSummary]" else actionText

            aiRepository.runSoloDmTurn(
                questTitle = campaign.title,
                setting = campaign.setting,
                hero = hero,
                recentHistory = recentLines,
                playerInput = combinedInput
            ).onSuccess { dm ->
                _soloQuickActions.value = dm.quickActions
                val dmMsg = CampaignMessage(
                    campaignId = campaign.id,
                    sender = MessageSender.DM.name,
                    content = dm.narration,
                    suggestedCheck = dm.suggestedCheck,
                    rollSummary = ""
                )
                repository.appendCampaignTurn(
                    userId = currentUserId,
                    campaignId = campaign.id,
                    message = dmMsg,
                    newTurnCount = campaign.turnCount + 2,
                    updatedSummary = dm.summaryUpdate
                )
            }.onFailure { err ->
                _snackbarMessages.tryEmit("AI DM error: ${err.localizedMessage ?: "Check connection"}")
            }
            _dmThinking.value = false
        }
    }

    fun completeCampaign(campaignId: String, summary: String) {
        viewModelScope.launch {
            repository.completeCampaign(currentUserId, campaignId, summary)
                .onSuccess { _snackbarMessages.tryEmit("Quest marked Complete!") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to complete quest") }
        }
    }

    fun deleteCampaign(campaignId: String) {
        viewModelScope.launch {
            if (_selectedCampaignId.value == campaignId) _selectedCampaignId.value = null
            repository.deleteCampaign(currentUserId, campaignId)
                .onSuccess { _snackbarMessages.tryEmit("Campaign deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Delete failed") }
        }
    }

    fun askRulesOracle(question: String) {
        viewModelScope.launch {
            _oracleState.value = UiState.Loading
            aiRepository.askRulesOracle(question)
                .onSuccess { _oracleState.value = UiState.Success(it) }
                .onFailure { e -> _oracleState.value = UiState.Error(e.localizedMessage ?: "Oracle failed") }
        }
    }

    fun clearOracle() {
        _oracleState.value = null
    }

    // --- DM ENCOUNTERS ---

    fun createEncounter(name: String, initialCombatants: List<Combatant>) {
        viewModelScope.launch {
            val sorted = initialCombatants.sortedByDescending { it.initiative }
            repository.createEncounter(
                currentUserId,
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
            repository.updateEncounter(currentUserId, encounter)
                .onFailure { e ->
                    _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to update encounter")
                }
        }
    }

    fun deleteEncounter(encounterId: String) {
        viewModelScope.launch {
            repository.deleteEncounter(currentUserId, encounterId)
                .onSuccess { _snackbarMessages.tryEmit("Encounter deleted") }
                .onFailure { e -> _snackbarMessages.tryEmit(e.localizedMessage ?: "Failed to delete encounter") }
        }
    }

    // --- AI ART STUDIO (gemini-nano-banana-2.1) ---

    fun generateArt(prompt: String, stylePreset: String) {
        if (prompt.isBlank()) {
            _artState.value = ImageGenUiState.Error("Enter a description of the hero, item, or scene.")
            return
        }
        viewModelScope.launch {
            _artState.value = ImageGenUiState.Loading
            aiRepository.generateArtImage(prompt, stylePreset)
                .onSuccess { (bitmap, fileName) ->
                    _savedArtFiles.value = aiRepository.listSavedArtFiles()
                    _artState.value = ImageGenUiState.Success(bitmap, fileName, prompt)
                }
                .onFailure { e ->
                    _artState.value = ImageGenUiState.Error(e.localizedMessage ?: "Image generation failed.")
                }
        }
    }

    fun editArt(inputBitmap: Bitmap, editInstruction: String) {
        if (editInstruction.isBlank()) {
            _artState.value = ImageGenUiState.Error("Enter an edit instruction (e.g., 'add glowing blue runes').")
            return
        }
        viewModelScope.launch {
            _artState.value = ImageGenUiState.Loading
            aiRepository.editArtImage(inputBitmap, editInstruction)
                .onSuccess { (bitmap, fileName) ->
                    _savedArtFiles.value = aiRepository.listSavedArtFiles()
                    _artState.value = ImageGenUiState.Success(bitmap, fileName, editInstruction)
                }
                .onFailure { e ->
                    _artState.value = ImageGenUiState.Error(e.localizedMessage ?: "Image editing failed.")
                }
        }
    }

    fun loadArtBitmap(fileName: String): Bitmap? = aiRepository.loadArtFile(fileName)

    fun resetArtState() {
        _artState.value = ImageGenUiState.Idle
    }

    private fun <T> Flow<T>.toUiStateFlow(fallbackError: String): StateFlow<UiState<T>> =
        this.map<T, UiState<T>> { UiState.Success(it) }
            .catch { error ->
                val firestoreError = generateSequence(error) { it.cause }
                    .filterIsInstance<FirebaseFirestoreException>()
                    .firstOrNull()
                if (firestoreError == null && error is CancellationException) throw error
                val rootError = firestoreError ?: error
                Log.w(TAG, fallbackError, rootError)
                emit(UiState.Error(rootError.localizedMessage ?: fallbackError))
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = UiState.Loading
            )

    companion object {
        fun provideFactory(currentUserId: String): ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = checkNotNull(this[APPLICATION_KEY]) {
                    "APPLICATION_KEY missing from CreationExtras"
                }
                val databaseId = app.getString(R.string.firestore_database_id)
                val db = FirebaseFirestore.getInstance(databaseId)
                LoreforgeViewModel(
                    repository = LoreforgeRepository(db),
                    aiRepository = LoreforgeAiRepository(app),
                    currentUserId = currentUserId
                )
            }
        }
    }
}
