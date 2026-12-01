package com.example.ui.screens

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.ImageDecoder
import android.os.Build
import android.provider.MediaStore
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.PersonAdd
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CharacterSheet
import com.example.data.model.HomebrewEntry
import com.example.data.model.HomebrewType
import com.example.data.model.UiState

@Composable
fun ForgeScreen(
    initialTab: Int = 0,
    homebrewState: UiState<List<HomebrewEntry>>,
    characters: List<CharacterSheet>,
    savedArtFiles: List<String>,
    loadArtBitmap: (String) -> Bitmap?,
    onCreateHomebrew: (HomebrewEntry) -> Unit,
    onDeleteHomebrew: (String) -> Unit,
    onSavePortraitBitmap: (Bitmap) -> Unit,
    onDeletePortrait: (String) -> Unit,
    onAttachPortraitToHero: (CharacterSheet, String) -> Unit
) {
    var subTab by remember(initialTab) { mutableIntStateOf(initialTab) }

    Column(modifier = Modifier.fillMaxSize()) {
        SingleChoiceSegmentedButtonRow(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp)
        ) {
            listOf("Homebrew Forge", "Portrait Vault").forEachIndexed { idx, label ->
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
            HomebrewForgeTab(
                homebrewState = homebrewState,
                onCreateHomebrew = onCreateHomebrew,
                onDeleteHomebrew = onDeleteHomebrew
            )
        } else {
            PortraitVaultTab(
                savedArtFiles = savedArtFiles,
                characters = characters,
                loadArtBitmap = loadArtBitmap,
                onSavePortraitBitmap = onSavePortraitBitmap,
                onDeletePortrait = onDeletePortrait,
                onAttachPortraitToHero = onAttachPortraitToHero
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomebrewForgeTab(
    homebrewState: UiState<List<HomebrewEntry>>,
    onCreateHomebrew: (HomebrewEntry) -> Unit,
    onDeleteHomebrew: (String) -> Unit
) {
    var showCreateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(150.dp)
                    .clip(RoundedCornerShape(20.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_homebrew_forge),
                    contentDescription = "Homebrew Forge Banner",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.92f),
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.35f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text("In-App Homebrew Forge", style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                    Text("Craft custom items, spells, subclasses & monsters right on mobile.", style = MaterialTheme.typography.bodySmall)
                    Button(
                        onClick = { showCreateDialog = true },
                        modifier = Modifier.testTag("create_homebrew_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Forge Homebrew")
                    }
                }
            }
        }

        when (homebrewState) {
            is UiState.Loading -> item { CircularProgressIndicator() }
            is UiState.Error -> item { Text(homebrewState.message, color = MaterialTheme.colorScheme.error) }
            is UiState.Success -> {
                if (homebrewState.data.isEmpty()) {
                    item {
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Text(
                                "No custom homebrew yet. Tap 'Forge Homebrew' to create magic weapons, spells (searchable in your Grimoire!), subclasses, or monsters.",
                                modifier = Modifier.padding(18.dp),
                                style = MaterialTheme.typography.bodyMedium
                            )
                        }
                    }
                } else {
                    items(homebrewState.data, key = { it.id }) { entry ->
                        Card(
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(16.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(entry.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                        Text(
                                            "${HomebrewType.fromRaw(entry.entryType).label} • ${entry.rarityOrLevel} • ${entry.category}",
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    IconButton(onClick = { onDeleteHomebrew(entry.id) }) {
                                        Icon(Icons.Default.Delete, contentDescription = "Delete homebrew")
                                    }
                                }
                                if (entry.damageOrBonus.isNotBlank()) {
                                    Text("Bonus / Effect: ${entry.damageOrBonus}", style = MaterialTheme.typography.labelMedium)
                                }
                                if (entry.summary.isNotBlank()) {
                                    Text(entry.summary, style = MaterialTheme.typography.bodySmall)
                                }
                                if (entry.mechanics.isNotBlank()) {
                                    Text(entry.mechanics, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                if (entry.tags.isNotEmpty()) {
                                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        entry.tags.forEach { t ->
                                            AssistChip(onClick = {}, label = { Text("#$t", style = MaterialTheme.typography.labelSmall) })
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCreateDialog) {
        var type by remember { mutableStateOf(HomebrewType.ITEM) }
        var name by remember { mutableStateOf("") }
        var category by remember { mutableStateOf("Longsword") }
        var rarity by remember { mutableStateOf("Rare") }
        var bonus by remember { mutableStateOf("+1, 1d6 Fire") }
        var summary by remember { mutableStateOf("") }
        var mechanics by remember { mutableStateOf("") }
        var tagsText by remember { mutableStateOf("fire, martial") }
        var attunement by remember { mutableStateOf(true) }

        AlertDialog(
            onDismissRequest = { showCreateDialog = false },
            title = { Text("Forge Homebrew Entry") },
            text = {
                LazyColumn(
                    modifier = Modifier.height(360.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    item {
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            HomebrewType.entries.forEach { ht ->
                                FilterChip(
                                    selected = type == ht,
                                    onClick = { type = ht },
                                    label = { Text(ht.label) }
                                )
                            }
                        }
                    }
                    item {
                        OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Name") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = category, onValueChange = { category = it }, label = { Text("Category / School") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = rarity, onValueChange = { rarity = it }, label = { Text("Rarity / Level / CR") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = bonus, onValueChange = { bonus = it }, label = { Text("Damage / Bonus") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = tagsText, onValueChange = { tagsText = it }, label = { Text("Tags (comma separated)") }, singleLine = true, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween, modifier = Modifier.fillMaxWidth()) {
                            Text("Requires Attunement / Concentration")
                            Switch(checked = attunement, onCheckedChange = { attunement = it })
                        }
                    }
                    item {
                        OutlinedTextField(value = summary, onValueChange = { summary = it }, label = { Text("Short Summary") }, modifier = Modifier.fillMaxWidth())
                    }
                    item {
                        OutlinedTextField(value = mechanics, onValueChange = { mechanics = it }, label = { Text("Full Mechanics") }, minLines = 3, modifier = Modifier.fillMaxWidth())
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    if (name.isNotBlank()) {
                        val tags = tagsText.split(",").map { it.trim().lowercase() }.filter { it.isNotBlank() }.take(12)
                        onCreateHomebrew(
                            HomebrewEntry(
                                entryType = type.name,
                                name = name.trim(),
                                category = category.trim(),
                                rarityOrLevel = rarity.trim(),
                                attunementRequired = attunement,
                                tags = tags,
                                summary = summary.trim(),
                                mechanics = mechanics.trim(),
                                damageOrBonus = bonus.trim()
                            )
                        )
                        showCreateDialog = false
                    }
                }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { showCreateDialog = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun PortraitVaultTab(
    savedArtFiles: List<String>,
    characters: List<CharacterSheet>,
    loadArtBitmap: (String) -> Bitmap?,
    onSavePortraitBitmap: (Bitmap) -> Unit,
    onDeletePortrait: (String) -> Unit,
    onAttachPortraitToHero: (CharacterSheet, String) -> Unit
) {
    val context = LocalContext.current
    var showAttachDialog by remember { mutableStateOf<String?>(null) }

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val bmp = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ImageDecoder.decodeBitmap(ImageDecoder.createSource(context.contentResolver, uri))
            } else {
                @Suppress("DEPRECATION")
                MediaStore.Images.Media.getBitmap(context.contentResolver, uri)
            }
            onSavePortraitBitmap(bmp)
        }
    }

    val bundledPresets = listOf(
        "Campaign Tome" to R.drawable.img_hero_campaign,
        "Dungeon Delve" to R.drawable.img_solo_quest,
        "Arcane Anvil" to R.drawable.img_homebrew_forge
    )

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Text("Local Portrait Vault", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Import character art from your device gallery or save bundled artwork offline to attach to any hero.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        item {
            Button(
                onClick = {
                    photoPickerLauncher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pick_portrait_button")
            ) {
                Icon(Icons.Default.Image, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text("Import Photo from Device")
            }
        }

        item {
            Text("Bundled Fantasy Presets", style = MaterialTheme.typography.titleMedium)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                bundledPresets.forEach { (label, resId) ->
                    Card(
                        modifier = Modifier
                            .weight(1f)
                            .clickable {
                                val bmp = BitmapFactory.decodeResource(context.resources, resId)
                                if (bmp != null) onSavePortraitBitmap(bmp)
                            },
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(14.dp)
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Image(
                                painter = painterResource(id = resId),
                                contentDescription = label,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(88.dp)
                            )
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelSmall,
                                modifier = Modifier.padding(8.dp)
                            )
                        }
                    }
                }
            }
        }

        if (savedArtFiles.isNotEmpty()) {
            item {
                Text("Saved Portraits", style = MaterialTheme.typography.titleMedium)
            }
            items(savedArtFiles, key = { it }) { fileName ->
                val bmp = remember(fileName) { loadArtBitmap(fileName) }
                if (bmp != null) {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Image(
                                bitmap = bmp.asImageBitmap(),
                                contentDescription = "Saved portrait",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(64.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                                if (characters.isNotEmpty()) {
                                    FilledTonalButton(onClick = { showAttachDialog = fileName }) {
                                        Icon(Icons.Default.PersonAdd, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text("Assign")
                                    }
                                }
                                OutlinedButton(onClick = { onDeletePortrait(fileName) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete portrait", modifier = Modifier.size(16.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAttachDialog != null) {
        val fileName = showAttachDialog!!
        AlertDialog(
            onDismissRequest = { showAttachDialog = null },
            title = { Text("Attach Portrait to Hero") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    characters.forEach { hero ->
                        FilledTonalButton(
                            onClick = {
                                onAttachPortraitToHero(hero, fileName)
                                showAttachDialog = null
                            },
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(hero.name)
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showAttachDialog = null }) { Text("Close") }
            }
        )
    }
}
