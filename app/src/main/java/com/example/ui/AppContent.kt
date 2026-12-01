package com.example.ui

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Contrast
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.auth.attemptAutoSignIn
import com.example.auth.signOut
import com.example.data.model.CharacterSheet
import com.example.data.model.UiState
import com.example.ui.components.DiceRollerSheet
import com.example.ui.screens.AuthScreen
import com.example.ui.screens.CharacterBuilderScreen
import com.example.ui.screens.CharacterSheetScreen
import com.example.ui.screens.ForgeScreen
import com.example.ui.screens.GrimoireScreen
import com.example.ui.screens.HeroesScreen
import com.example.ui.screens.QuestsScreen
import com.example.ui.theme.LoreforgeTheme
import com.example.viewmodel.LoreforgeViewModel
import com.google.firebase.Firebase
import com.google.firebase.FirebaseApp
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

enum class TopDestination(val label: String, val icon: ImageVector) {
    HEROES("Heroes", Icons.Default.Groups),
    GRIMOIRE("Grimoire", Icons.AutoMirrored.Filled.MenuBook),
    QUESTS("Quests", Icons.Default.Explore),
    FORGE("Forge", Icons.Default.AutoAwesome)
}

@Composable
fun AppContent() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val credentialManager = remember(context) { CredentialManager.create(context) }

    val firebaseReady = remember(context) {
        FirebaseApp.getApps(context).isNotEmpty() || FirebaseApp.initializeApp(context) != null
    }
    var currentUser by remember {
        mutableStateOf(if (firebaseReady) Firebase.auth.currentUser else null)
    }
    var darkTheme by remember { mutableStateOf(true) }

    DisposableEffect(firebaseReady) {
        if (firebaseReady) {
            val listener = FirebaseAuth.AuthStateListener { auth ->
                currentUser = auth.currentUser
            }
            Firebase.auth.addAuthStateListener(listener)
            onDispose { Firebase.auth.removeAuthStateListener(listener) }
        } else {
            onDispose {}
        }
    }

    LaunchedEffect(firebaseReady) {
        if (firebaseReady && Firebase.auth.currentUser == null) {
            attemptAutoSignIn(
                context = context,
                credentialManager = credentialManager,
                onAuthSuccess = { currentUser = Firebase.auth.currentUser },
                onUnauthenticated = {},
                scope = scope
            )
        }
    }

    LoreforgeTheme(darkTheme = darkTheme) {
        val user = currentUser
        if (user == null) {
            AuthScreen(
                onAuthSuccess = {
                    currentUser = if (firebaseReady) Firebase.auth.currentUser else null
                }
            )
        } else {
            key(user.uid) {
                AuthenticatedLoreforgeShell(
                    uid = user.uid,
                    userDisplayName = user.displayName ?: user.email ?: "Adventurer",
                    darkTheme = darkTheme,
                    onToggleTheme = { darkTheme = !darkTheme },
                    onSignOut = {
                        signOut(credentialManager, scope) {
                            currentUser = null
                        }
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AuthenticatedLoreforgeShell(
    uid: String,
    userDisplayName: String,
    darkTheme: Boolean,
    onToggleTheme: () -> Unit,
    onSignOut: () -> Unit
) {
    val context = LocalContext.current
    val vm: LoreforgeViewModel = viewModel(
        key = uid,
        factory = LoreforgeViewModel.provideFactory(uid)
    )

    val charactersState by vm.charactersState.collectAsStateWithLifecycle()
    val homebrewState by vm.homebrewState.collectAsStateWithLifecycle()
    val campaignsState by vm.campaignsState.collectAsStateWithLifecycle()
    val selectedCampaignId by vm.selectedCampaignId.collectAsStateWithLifecycle()
    val campaignMessagesState by vm.campaignMessagesState.collectAsStateWithLifecycle()
    val encountersState by vm.encountersState.collectAsStateWithLifecycle()
    val soloQuickActions by vm.soloQuickActions.collectAsStateWithLifecycle()
    val dmThinking by vm.dmThinking.collectAsStateWithLifecycle()
    val oracleState by vm.oracleState.collectAsStateWithLifecycle()
    val artState by vm.artState.collectAsStateWithLifecycle()
    val savedArtFiles by vm.savedArtFiles.collectAsStateWithLifecycle()
    val diceHistory by vm.diceHistory.collectAsStateWithLifecycle()
    val latestRoll by vm.latestRoll.collectAsStateWithLifecycle()

    val characters = (charactersState as? UiState.Success)?.data ?: emptyList()
    val homebrewEntries = (homebrewState as? UiState.Success)?.data ?: emptyList()

    var selectedTab by remember { mutableStateOf(TopDestination.HEROES) }
    var forgeSubTab by remember { mutableIntStateOf(0) }
    var activeHeroId by remember { mutableStateOf<String?>(null) }
    var showBuilder by remember { mutableStateOf(false) }
    var showDiceSheet by remember { mutableStateOf(false) }
    var showAccountDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(vm) {
        vm.snackbarMessages.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    val activeHero = characters.firstOrNull { it.id == activeHeroId }

    // Sub-screens with BackHandler
    if (showBuilder) {
        CharacterBuilderScreen(
            onBack = { showBuilder = false },
            onCreateHero = { sheet ->
                vm.createCharacter(sheet) { newId ->
                    showBuilder = false
                    activeHeroId = newId
                }
            }
        )
        return
    }

    if (activeHero != null) {
        CharacterSheetScreen(
            hero = activeHero,
            portraitBitmap = remember(activeHero.portraitFileName) { vm.loadArtBitmap(activeHero.portraitFileName) },
            onBack = { activeHeroId = null },
            onUpdateFields = { id, updates, toast -> vm.updateCharacterFields(id, updates, toast) },
            onDeleteHero = { id ->
                vm.deleteCharacter(id) { activeHeroId = null }
            },
            onExportPdf = { sheet -> vm.exportCharacterPdf(context, sheet) },
            onRollCheck = { sides, mod, label, mode ->
                vm.rollDice(sides, 1, mod, label, mode)
                showDiceSheet = true
            },
            onOpenArtForgeForHero = {
                activeHeroId = null
                forgeSubTab = 1
                selectedTab = TopDestination.FORGE
            }
        )
        if (showDiceSheet) {
            DiceRollerSheet(
                latestRoll = latestRoll,
                history = diceHistory,
                onRoll = { s, c, m, l, mode -> vm.rollDice(s, c, m, l, mode) },
                onClearHistory = { vm.clearDiceHistory() },
                onDismiss = { showDiceSheet = false }
            )
        }
        return
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWide = maxWidth >= 700.dp

        Scaffold(
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    title = {
                        Text("LOREFORGE", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = MaterialTheme.colorScheme.surface),
                    actions = {
                        IconButton(onClick = onToggleTheme, modifier = Modifier.testTag("toggle_theme_button")) {
                            Icon(Icons.Default.Contrast, contentDescription = "Toggle Dark/Parchment Theme")
                        }
                        IconButton(onClick = { showAccountDialog = true }, modifier = Modifier.testTag("account_button")) {
                            Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = "Account & Sign Out")
                        }
                    }
                )
            },
            bottomBar = {
                if (!isWide) {
                    NavigationBar(
                        windowInsets = WindowInsets.navigationBars,
                        containerColor = MaterialTheme.colorScheme.surface
                    ) {
                        TopDestination.entries.forEach { dest ->
                            NavigationBarItem(
                                selected = selectedTab == dest,
                                onClick = { selectedTab = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }
            },
            floatingActionButton = {
                FloatingActionButton(
                    onClick = { showDiceSheet = true },
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.testTag("dice_fab")
                ) {
                    Icon(Icons.Default.Casino, contentDescription = "Open Dice Tray")
                }
            }
        ) { innerPadding ->
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                if (isWide) {
                    NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                        TopDestination.entries.forEach { dest ->
                            NavigationRailItem(
                                selected = selectedTab == dest,
                                onClick = { selectedTab = dest },
                                icon = { Icon(dest.icon, contentDescription = dest.label) },
                                label = { Text(dest.label) }
                            )
                        }
                    }
                }

                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    Box(modifier = Modifier.widthIn(max = 860.dp).fillMaxSize()) {
                        when (selectedTab) {
                            TopDestination.HEROES -> HeroesScreen(
                                charactersState = charactersState,
                                loadArtBitmap = { vm.loadArtBitmap(it) },
                                onCreateNewHero = { showBuilder = true },
                                onCreateStarterHero = { starter ->
                                    vm.createCharacter(starter) { newId -> activeHeroId = newId }
                                },
                                onSelectHero = { hero -> activeHeroId = hero.id }
                            )

                            TopDestination.GRIMOIRE -> GrimoireScreen(
                                characters = characters,
                                homebrewEntries = homebrewEntries,
                                oracleState = oracleState,
                                onAskOracle = { vm.askRulesOracle(it) },
                                onClearOracle = { vm.clearOracle() },
                                onPrepareSpellOnHero = { hero, sp ->
                                    if (sp.level == 0) {
                                        val next = (hero.cantrips + sp.name).distinct().take(15)
                                        vm.updateCharacterFields(hero.id, mapOf("cantrips" to next), "Added ${sp.name} to ${hero.name}")
                                    } else {
                                        val next = (hero.preparedSpells + sp.name).distinct().take(40)
                                        vm.updateCharacterFields(hero.id, mapOf("preparedSpells" to next), "Prepared ${sp.name} on ${hero.name}")
                                    }
                                }
                            )

                            TopDestination.QUESTS -> QuestsScreen(
                                campaignsState = campaignsState,
                                selectedCampaignId = selectedCampaignId,
                                campaignMessagesState = campaignMessagesState,
                                encountersState = encountersState,
                                characters = characters,
                                quickActions = soloQuickActions,
                                dmThinking = dmThinking,
                                onSelectCampaign = { vm.selectCampaign(it) },
                                onStartSoloCampaign = { title, setting, hook, hero ->
                                    vm.startSoloCampaign(title, setting, hook, hero) {}
                                },
                                onSendSoloAction = { camp, hero, msgs, act, roll ->
                                    vm.sendSoloAction(camp, hero, msgs, act, roll)
                                },
                                onCompleteCampaign = { id, summary -> vm.completeCampaign(id, summary) },
                                onDeleteCampaign = { vm.deleteCampaign(it) },
                                onCreateEncounter = { name, list -> vm.createEncounter(name, list) },
                                onUpdateEncounter = { vm.updateEncounter(it) },
                                onDeleteEncounter = { vm.deleteEncounter(it) },
                                onRollSkillCheck = { s, mod, label, mode -> vm.rollDice(s, 1, mod, label, mode) }
                            )

                            TopDestination.FORGE -> ForgeScreen(
                                initialTab = forgeSubTab,
                                homebrewState = homebrewState,
                                characters = characters,
                                artState = artState,
                                savedArtFiles = savedArtFiles,
                                loadArtBitmap = { vm.loadArtBitmap(it) },
                                onCreateHomebrew = { vm.createHomebrew(it) },
                                onDeleteHomebrew = { vm.deleteHomebrew(it) },
                                onGenerateArt = { p, st -> vm.generateArt(p, st) },
                                onEditArt = { bmp, instr -> vm.editArt(bmp, instr) },
                                onAttachPortraitToHero = { hero, fileName ->
                                    vm.updateCharacterFields(
                                        hero.id,
                                        mapOf("portraitFileName" to fileName),
                                        "Attached portrait to ${hero.name}!"
                                    )
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showDiceSheet) {
        DiceRollerSheet(
            latestRoll = latestRoll,
            history = diceHistory,
            onRoll = { s, c, m, l, mode -> vm.rollDice(s, c, m, l, mode) },
            onClearHistory = { vm.clearDiceHistory() },
            onDismiss = { showDiceSheet = false }
        )
    }

    if (showAccountDialog) {
        AlertDialog(
            onDismissRequest = { showAccountDialog = false },
            title = { Text("Adventurer Account") },
            text = { Text("Signed in as $userDisplayName.\nYour characters, homebrew, and quests sync automatically with offline editing enabled.") },
            confirmButton = {
                TextButton(onClick = {
                    showAccountDialog = false
                    onSignOut()
                }) { Text("Sign Out") }
            },
            dismissButton = {
                TextButton(onClick = { showAccountDialog = false }) { Text("Close") }
            }
        )
    }
}
