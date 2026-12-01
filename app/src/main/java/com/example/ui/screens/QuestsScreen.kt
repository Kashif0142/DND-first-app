package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Send
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CharacterSheet
import com.example.data.model.Combatant
import com.example.data.model.Encounter
import com.example.data.model.MessageSender
import com.example.data.model.QuestStatus
import com.example.data.model.UiState
import com.example.data.srd.SrdCatalog
import com.example.utils.DiceEngine
import com.example.utils.DiceRollResult
import com.example.utils.RollMode

@Composable
fun QuestsScreen(
    campaignsState: UiState<List<Campaign>>,
    selectedCampaignId: String?,
    campaignMessagesState: UiState<List<CampaignMessage>>,
    encountersState: UiState<List<Encounter>>,
    characters: List<CharacterSheet>,
    quickActions: List<String>,
    dmThinking: Boolean,
    onSelectCampaign: (String?) -> Unit,
    onStartSoloCampaign: (title: String, setting: String, hook: String, hero: CharacterSheet?) -> Unit,
    onSendSoloAction: (Campaign, CharacterSheet?, List<CampaignMessage>, String, String) -> Unit,
    onCompleteCampaign: (String, String) -> Unit,
    onDeleteCampaign: (String) -> Unit,
    onCreateEncounter: (String, List<Combatant>) -> Unit,
    onUpdateEncounter: (Encounter) -> Unit,
    onDeleteEncounter: (String) -> Unit,
    onRollSkillCheck: (Int, Int, String, RollMode) -> DiceRollResult
) {
    val campaigns = (campaignsState as? UiState.Success)?.data ?: emptyList()
    val activeCampaign = campaigns.firstOrNull { it.id == selectedCampaignId }

    if (activeCampaign != null) {
        val hero = characters.firstOrNull { it.id == activeCampaign.characterId }
        val messages = (campaignMessagesState as? UiState.Success)?.data ?: emptyList()
        SoloCampaignPlayView(
            campaign = activeCampaign,
            hero = hero,
            messages = messages,
            quickActions = quickActions,
            dmThinking = dmThinking,
            onBack = { onSelectCampaign(null) },
            onSendAction = { text, roll -> onSendSoloAction(activeCampaign, hero, messages, text, roll) },
            onCompleteQuest = { onCompleteCampaign(activeCampaign.id, activeCampaign.summary) },
            onRollSkillCheck = onRollSkillCheck
        )
        return
    }

    var subTab by remember { mutableIntStateOf(0) } // 0 = Solo AI Quests, 1 = DM Encounters

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            listOf("Solo AI Quests", "DM Tracker").forEachIndexed { idx, label ->
                SegmentedButton(
                    selected = subTab == idx,
                    onClick = { subTab = idx },
                    shape = SegmentedButtonDefaults.itemShape(idx, 2)
                ) {
                    Text(label)
                }
            }
        }

        if (subTab == 0) {
            SoloQuestsLobby(
                campaignsState = campaignsState,
                characters = characters,
                dmThinking = dmThinking,
                onSelectCampaign = { onSelectCampaign(it.id) },
                onStartSoloCampaign = onStartSoloCampaign,
                onDeleteCampaign = onDeleteCampaign
            )
        } else {
            DmEncounterTracker(
                encountersState = encountersState,
                characters = characters,
                onCreateEncounter = onCreateEncounter,
                onUpdateEncounter = onUpdateEncounter,
                onDeleteEncounter = onDeleteEncounter
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SoloQuestsLobby(
    campaignsState: UiState<List<Campaign>>,
    characters: List<CharacterSheet>,
    dmThinking: Boolean,
    onSelectCampaign: (Campaign) -> Unit,
    onStartSoloCampaign: (String, String, String, CharacterSheet?) -> Unit,
    onDeleteCampaign: (String) -> Unit
) {
    var selectedHero by remember(characters) { mutableStateOf(characters.firstOrNull()) }
    var showCustomQuestDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(160.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_solo_quest),
                    contentDescription = "Solo AI Dungeon Master Quest Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                listOf(Color.Transparent, MaterialTheme.colorScheme.background.copy(alpha = 0.92f))
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(16.dp)
                ) {
                    Text("Solo AI Dungeon Master", style = MaterialTheme.typography.headlineMedium, color = MaterialTheme.colorScheme.primary)
                    Text("Learn 5e basics or run a full solo delve anytime — no group required.", style = MaterialTheme.typography.bodySmall)
                }
            }
        }

        if (characters.isNotEmpty()) {
            item {
                Text("Select Hero for Adventure", style = MaterialTheme.typography.titleSmall)
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    characters.forEach { hero ->
                        FilterChip(
                            selected = selectedHero?.id == hero.id,
                            onClick = { selectedHero = hero },
                            label = { Text("${hero.name} (L${hero.level})") }
                        )
                    }
                }
            }
        }

        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Starter Solo Campaigns", style = MaterialTheme.typography.titleMedium)
                TextButton(onClick = { showCustomQuestDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Custom Quest")
                }
            }
        }

        items(SrdCatalog.soloQuestStarters) { starter ->
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                shape = RoundedCornerShape(16.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(starter.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                        AssistChip(onClick = {}, label = { Text(starter.difficulty, style = MaterialTheme.typography.labelSmall) })
                    }
                    Text(starter.hook, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Button(
                        onClick = { onStartSoloCampaign(starter.title, starter.setting, starter.hook, selectedHero) },
                        enabled = !dmThinking,
                        modifier = Modifier.testTag("start_quest_${starter.title}")
                    ) {
                        if (dmThinking) {
                            CircularProgressIndicator(modifier = Modifier.size(18.dp), strokeWidth = 2.dp, color = MaterialTheme.colorScheme.onPrimary)
                        } else {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Begin Quest")
                        }
                    }
                }
            }
        }

        when (campaignsState) {
            is UiState.Success -> {
                if (campaignsState.data.isNotEmpty()) {
                    item {
                        Text("Active & Past Quests", style = MaterialTheme.typography.titleMedium)
                    }
                    items(campaignsState.data, key = { it.id }) { camp ->
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectCampaign(camp) },
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(14.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(14.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(camp.title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                                    Text(
                                        "${camp.characterName} • Turn ${camp.turnCount} • ${camp.questStatus}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.primary
                                    )
                                }
                                IconButton(onClick = { onDeleteCampaign(camp.id) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete campaign")
                                }
                            }
                        }
                    }
                }
            }
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(campaignsState.message, color = MaterialTheme.colorScheme.error) }
        }
    }

    if (showCustomQuestDialog) {
        var title by remember { mutableStateOf("") }
        var setting by remember { mutableStateOf("") }
        var hook by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showCustomQuestDialog = false },
            title = { Text("Create Custom Solo Quest") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Quest Title") }, singleLine = true)
                    OutlinedTextField(value = setting, onValueChange = { setting = it }, label = { Text("Setting") }, singleLine = true)
                    OutlinedTextField(value = hook, onValueChange = { hook = it }, label = { Text("Opening Hook") }, minLines = 3)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (title.isNotBlank()) {
                        onStartSoloCampaign(
                            title.trim(),
                            setting.ifBlank { "Forgotten Frontier" },
                            hook.ifBlank { "You arrive at the tavern gates as storm clouds gather." },
                            selectedHero
                        )
                        showCustomQuestDialog = false
                    }
                }) { Text("Launch") }
            },
            dismissButton = {
                TextButton(onClick = { showCustomQuestDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun SoloCampaignPlayView(
    campaign: Campaign,
    hero: CharacterSheet?,
    messages: List<CampaignMessage>,
    quickActions: List<String>,
    dmThinking: Boolean,
    onBack: () -> Unit,
    onSendAction: (actionText: String, rollSummary: String) -> Unit,
    onCompleteQuest: () -> Unit,
    onRollSkillCheck: (Int, Int, String, RollMode) -> DiceRollResult
) {
    BackHandler(onBack = onBack)

    var actionInput by remember { mutableStateOf("") }
    val listState = rememberLazyListState()
    val latestSuggestedCheck = messages.lastOrNull { it.sender == MessageSender.DM.name }?.suggestedCheck ?: ""
    val isCompleted = campaign.questStatus == QuestStatus.COMPLETED.name

    LaunchedEffect(messages.size) {
        if (messages.isNotEmpty()) {
            listState.animateScrollToItem(messages.size - 1)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        TopAppBar(
            title = {
                Column {
                    Text(campaign.title, style = MaterialTheme.typography.titleMedium, maxLines = 1)
                    Text(
                        "${campaign.characterName} • ${campaign.questStatus}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            },
            navigationIcon = {
                IconButton(onClick = onBack, modifier = Modifier.testTag("quest_back_button")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to quests")
                }
            },
            actions = {
                if (!isCompleted) {
                    IconButton(onClick = onCompleteQuest) {
                        Icon(Icons.Default.CheckCircle, contentDescription = "Mark quest complete")
                    }
                }
            }
        )

        if (dmThinking) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(messages, key = { it.id }) { msg ->
                val isDm = msg.sender == MessageSender.DM.name
                val bg = when {
                    isDm -> MaterialTheme.colorScheme.surfaceVariant
                    msg.sender == MessageSender.ROLL.name -> MaterialTheme.colorScheme.secondaryContainer
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
                Card(
                    colors = CardDefaults.cardColors(containerColor = bg),
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = when (msg.sender) {
                                MessageSender.DM.name -> "Dungeon Master"
                                MessageSender.ROLL.name -> "Dice Check"
                                else -> campaign.characterName.ifBlank { "Player" }
                            },
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(msg.content, style = MaterialTheme.typography.bodyMedium)
                        if (msg.rollSummary.isNotBlank()) {
                            Text(msg.rollSummary, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }
        }

        if (!isCompleted) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(MaterialTheme.colorScheme.surface)
                    .padding(12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (latestSuggestedCheck.isNotBlank()) {
                    Button(
                        onClick = {
                            val mod = inferModifierForCheck(latestSuggestedCheck, hero)
                            val roll = onRollSkillCheck(20, mod, latestSuggestedCheck, RollMode.NORMAL)
                            onSendAction(
                                "I attempt $latestSuggestedCheck.",
                                "Rolled ${roll.total} (${roll.formula})"
                            )
                        },
                        enabled = !dmThinking,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Roll $latestSuggestedCheck")
                    }
                }

                if (quickActions.isNotEmpty()) {
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        quickActions.forEach { act ->
                            AssistChip(
                                onClick = { if (!dmThinking) onSendAction(act, "") },
                                label = { Text(act, maxLines = 1) }
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = actionInput,
                        onValueChange = { actionInput = it },
                        placeholder = { Text("What does your hero do?") },
                        singleLine = true,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("solo_action_input")
                    )
                    IconButton(
                        onClick = {
                            if (actionInput.isNotBlank() && !dmThinking) {
                                onSendAction(actionInput.trim(), "")
                                actionInput = ""
                            }
                        },
                        enabled = !dmThinking && actionInput.isNotBlank(),
                        modifier = Modifier.testTag("solo_send_button")
                    ) {
                        Icon(Icons.AutoMirrored.Filled.Send, contentDescription = "Send action", tint = MaterialTheme.colorScheme.primary)
                    }
                }
            }
        } else {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
            ) {
                Text(
                    "Quest Complete! Start a new adventure from the Quests tab anytime.",
                    modifier = Modifier.padding(14.dp),
                    color = MaterialTheme.colorScheme.onTertiaryContainer
                )
            }
        }
    }
}

private fun inferModifierForCheck(checkText: String, hero: CharacterSheet?): Int {
    if (hero == null) return 2
    val matchedSkill = SrdCatalog.skills.firstOrNull { (skill, _) ->
        checkText.contains(skill, ignoreCase = true)
    }
    if (matchedSkill != null) {
        val prof = if (hero.skillProficiencies.contains(matchedSkill.first)) hero.proficiencyBonus else 0
        return hero.modifierFor(matchedSkill.second) + prof
    }
    val abil = listOf("STR", "DEX", "CON", "INT", "WIS", "CHA").firstOrNull {
        checkText.contains(it, ignoreCase = true)
    }
    return if (abil != null) hero.modifierFor(abil) else 2
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DmEncounterTracker(
    encountersState: UiState<List<Encounter>>,
    characters: List<CharacterSheet>,
    onCreateEncounter: (String, List<Combatant>) -> Unit,
    onUpdateEncounter: (Encounter) -> Unit,
    onDeleteEncounter: (String) -> Unit
) {
    var showNewDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("DM Encounter Tracker", style = MaterialTheme.typography.titleLarge)
                    Text("Track initiative, HP, and status conditions", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Button(
                    onClick = { showNewDialog = true },
                    modifier = Modifier.testTag("new_encounter_button")
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("New")
                }
            }
        }

        when (encountersState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(encountersState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (encountersState.data.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "No active encounters. Tap 'New' to add PCs and monsters and roll initiative.",
                                modifier = Modifier.padding(18.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(encountersState.data, key = { it.id }) { encounter ->
                        EncounterCard(
                            encounter = encounter,
                            onUpdate = onUpdateEncounter,
                            onDelete = { onDeleteEncounter(encounter.id) }
                        )
                    }
                }
            }
        }
    }

    if (showNewDialog) {
        var encName by remember { mutableStateOf("Ambush at Dusk") }
        val draftCombatants = remember { mutableStateListOf<Combatant>() }
        LaunchedEffect(Unit) {
            characters.forEach { hero ->
                val init = DiceEngine.rollDie(20, 1, hero.modifierFor("DEX")).total
                draftCombatants.add(
                    Combatant(
                        name = hero.name,
                        initiative = init,
                        hp = hero.currentHp,
                        maxHp = hero.maxHp,
                        ac = hero.armorClass,
                        playerControlled = true
                    )
                )
            }
        }

        AlertDialog(
            onDismissRequest = { showNewDialog = false },
            title = { Text("Build DM Encounter") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = encName, onValueChange = { encName = it }, label = { Text("Encounter Name") }, singleLine = true)
                    Text("Tap to add Monsters (auto-rolls Initiative):", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        SrdCatalog.monsterPresets.forEach { monster ->
                            AssistChip(
                                onClick = {
                                    val roll = DiceEngine.rollDie(20, 1, monster.initBonus).total
                                    draftCombatants.add(SrdCatalog.toCombatant(monster, roll))
                                },
                                label = { Text("+ ${monster.name}") }
                            )
                        }
                    }
                    Text("Roster (${draftCombatants.size}): ${draftCombatants.joinToString(", ") { "${it.name} (${it.initiative})" }}", style = MaterialTheme.typography.bodySmall)
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (encName.isNotBlank()) {
                        onCreateEncounter(encName.trim(), draftCombatants.toList())
                        showNewDialog = false
                    }
                }) { Text("Start Combat") }
            },
            dismissButton = {
                TextButton(onClick = { showNewDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun EncounterCard(
    encounter: Encounter,
    onUpdate: (Encounter) -> Unit,
    onDelete: () -> Unit
) {
    val conditions = listOf("None", "Concentrating", "Poisoned", "Prone", "Stunned", "Blinded")

    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(encounter.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Text("Round ${encounter.round}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    FilledTonalButton(onClick = {
                        if (encounter.combatants.isNotEmpty()) {
                            val nextIdx = encounter.activeIndex + 1
                            val wrap = nextIdx >= encounter.combatants.size
                            onUpdate(
                                encounter.copy(
                                    activeIndex = if (wrap) 0 else nextIdx,
                                    round = if (wrap) encounter.round + 1 else encounter.round
                                )
                            )
                        }
                    }) {
                        Icon(Icons.Default.SkipNext, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Next Turn")
                    }
                    IconButton(onClick = onDelete) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete encounter")
                    }
                }
            }

            encounter.combatants.forEachIndexed { idx, c ->
                val isTurn = idx == encounter.activeIndex
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(if (isTurn) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface)
                        .padding(horizontal = 10.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            "${c.initiative} • ${c.name}" + if (isTurn) "  (TURN)" else "",
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = if (isTurn) FontWeight.Bold else FontWeight.Normal
                        )
                        Text(
                            "AC ${c.ac} • Condition: ${c.condition}",
                            style = MaterialTheme.typography.labelSmall,
                            modifier = Modifier.clickable {
                                val nextCond = conditions[(conditions.indexOf(c.condition) + 1) % conditions.size]
                                val updatedList = encounter.combatants.toMutableList().apply {
                                    this[idx] = c.copy(condition = nextCond)
                                }
                                onUpdate(encounter.copy(combatants = updatedList))
                            }
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                        TextButton(onClick = {
                            val updatedList = encounter.combatants.toMutableList().apply {
                                this[idx] = c.copy(hp = (c.hp - 5).coerceAtLeast(0))
                            }
                            onUpdate(encounter.copy(combatants = updatedList))
                        }) { Text("-5") }
                        Text("${c.hp}/${c.maxHp}", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold)
                        TextButton(onClick = {
                            val updatedList = encounter.combatants.toMutableList().apply {
                                this[idx] = c.copy(hp = (c.hp + 5).coerceAtMost(c.maxHp))
                            }
                            onUpdate(encounter.copy(combatants = updatedList))
                        }) { Text("+5") }
                    }
                }
            }
        }
    }
}
