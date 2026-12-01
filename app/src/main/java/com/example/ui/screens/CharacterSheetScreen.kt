package com.example.ui.screens

import android.graphics.Bitmap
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.PictureAsPdf
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.StarOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Tab
import androidx.compose.material3.TabRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CharacterSheet
import com.example.data.srd.SrdCatalog
import com.example.utils.RollMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterSheetScreen(
    hero: CharacterSheet,
    portraitBitmap: Bitmap?,
    onBack: () -> Unit,
    onUpdateFields: (String, Map<String, Any>, String?) -> Unit,
    onDeleteHero: (String) -> Unit,
    onExportPdf: (CharacterSheet) -> Unit,
    onRollCheck: (sides: Int, modifier: Int, label: String, mode: RollMode) -> Unit,
    onOpenArtForgeForHero: (CharacterSheet) -> Unit
) {
    BackHandler(onBack = onBack)

    var selectedTab by remember { mutableIntStateOf(0) }
    var showLevelUpDialog by remember { mutableStateOf(false) }
    var showSpellEditorDialog by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }
    var newGearItem by remember { mutableStateOf("") }
    var notesDraft by remember(hero.id, hero.notes) { mutableStateOf(hero.notes) }

    val classDef = SrdCatalog.classes.firstOrNull { it.name == hero.charClass }
    val resourceLabel = classDef?.resourceName ?: "Wild Shapes / Uses"

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(hero.name, style = MaterialTheme.typography.titleLarge, maxLines = 1)
                        Text(
                            "Lvl ${hero.level} ${hero.race} ${hero.charClass}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("sheet_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back to roster")
                    }
                },
                actions = {
                    IconButton(
                        onClick = { onExportPdf(hero) },
                        modifier = Modifier.testTag("export_pdf_button")
                    ) {
                        Icon(Icons.Default.PictureAsPdf, contentDescription = "Export PDF Sheet")
                    }
                    IconButton(
                        onClick = { showLevelUpDialog = true },
                        modifier = Modifier.testTag("level_up_button")
                    ) {
                        Icon(Icons.Default.TrendingUp, contentDescription = "Level up hero")
                    }
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_hero_button")
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = "Delete hero")
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            val tabs = listOf("Combat", "Stats & Skills", "Spells", "Gear & Notes")
            TabRow(selectedTabIndex = selectedTab) {
                tabs.forEachIndexed { idx, title ->
                    Tab(
                        selected = selectedTab == idx,
                        onClick = { selectedTab = idx },
                        text = { Text(title, maxLines = 1) }
                    )
                }
            }

            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                when (selectedTab) {
                    0 -> {
                        // Portrait & Quick Identity
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(72.dp)
                                            .clip(RoundedCornerShape(16.dp))
                                            .background(MaterialTheme.colorScheme.secondaryContainer)
                                            .clickable { onOpenArtForgeForHero(hero) },
                                        contentAlignment = Alignment.Center
                                    ) {
                                        if (portraitBitmap != null) {
                                            Image(
                                                bitmap = portraitBitmap.asImageBitmap(),
                                                contentDescription = "${hero.name} portrait",
                                                contentScale = ContentScale.Crop,
                                                modifier = Modifier.fillMaxSize()
                                            )
                                        } else {
                                            Icon(
                                                Icons.Default.AutoAwesome,
                                                contentDescription = "Generate AI Portrait",
                                                tint = MaterialTheme.colorScheme.onSecondaryContainer
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.width(14.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(
                                            hero.subclass.ifBlank { "Core ${hero.charClass}" },
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold
                                        )
                                        Text(
                                            "${hero.background} • ${hero.alignment}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                        Spacer(modifier = Modifier.height(6.dp))
                                        AssistChip(
                                            onClick = { onOpenArtForgeForHero(hero) },
                                            label = { Text("AI Portrait") },
                                            leadingIcon = { Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp)) }
                                        )
                                    }
                                    IconButton(
                                        onClick = {
                                            onUpdateFields(hero.id, mapOf("inspired" to !hero.inspired), null)
                                        }
                                    ) {
                                        Icon(
                                            if (hero.inspired) Icons.Default.Star else Icons.Outlined.StarOutline,
                                            contentDescription = "Toggle Heroic Inspiration",
                                            tint = if (hero.inspired) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                }
                            }
                        }

                        // HP & Damage/Heal
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(18.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Hit Points", style = MaterialTheme.typography.titleMedium)
                                        Text(
                                            "${hero.currentHp} / ${hero.maxHp}  (Temp: ${hero.tempHp})",
                                            style = MaterialTheme.typography.titleLarge,
                                            color = MaterialTheme.colorScheme.tertiary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        FilledTonalButton(
                                            onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("currentHp" to (hero.currentHp - 5).coerceAtLeast(0)),
                                                    null
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("-5") }
                                        FilledTonalButton(
                                            onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("currentHp" to (hero.currentHp - 1).coerceAtLeast(0)),
                                                    null
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("-1") }
                                        Button(
                                            onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("currentHp" to (hero.currentHp + 1).coerceAtMost(hero.maxHp)),
                                                    null
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("+1") }
                                        Button(
                                            onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("currentHp" to (hero.currentHp + 5).coerceAtMost(hero.maxHp)),
                                                    null
                                                )
                                            },
                                            modifier = Modifier.weight(1f)
                                        ) { Text("+5") }
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        TextButton(onClick = {
                                            onUpdateFields(
                                                hero.id,
                                                mapOf("tempHp" to (hero.tempHp + 5).coerceAtMost(999)),
                                                "+5 Temp HP"
                                            )
                                        }) { Text("+5 Temp HP") }
                                        TextButton(onClick = {
                                            onUpdateFields(
                                                hero.id,
                                                mapOf(
                                                    "currentHp" to hero.maxHp,
                                                    "tempHp" to 0,
                                                    "spellSlotsUsed" to 0,
                                                    "wildShapesUsed" to 0,
                                                    "deathSaveSuccesses" to 0,
                                                    "deathSaveFailures" to 0
                                                ),
                                                "Long Rest complete! HP & resources restored."
                                            )
                                        }) { Text("Long Rest") }
                                    }
                                }
                            }
                        }

                        // AC, Init, Speed, Prof
                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                VitalStatBox(
                                    label = "AC",
                                    value = "${hero.armorClass}",
                                    modifier = Modifier.weight(1f),
                                    onClick = {
                                        val nextAc = if (hero.armorClass >= 25) 10 else hero.armorClass + 1
                                        onUpdateFields(hero.id, mapOf("armorClass" to nextAc), "AC -> $nextAc")
                                    }
                                )
                                VitalStatBox(
                                    label = "INIT",
                                    value = hero.formatMod(hero.modifierFor("DEX")),
                                    modifier = Modifier.weight(1f),
                                    onClick = { onRollCheck(20, hero.modifierFor("DEX"), "Initiative", RollMode.NORMAL) }
                                )
                                VitalStatBox(
                                    label = "SPEED",
                                    value = "${hero.speed}ft",
                                    modifier = Modifier.weight(1f),
                                    onClick = {}
                                )
                                VitalStatBox(
                                    label = "PROF",
                                    value = "+${hero.proficiencyBonus}",
                                    modifier = Modifier.weight(1f),
                                    onClick = {}
                                )
                            }
                        }

                        // Editable Class Resource / Wild Shapes
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(resourceLabel, style = MaterialTheme.typography.titleMedium)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("wildShapesMax" to (hero.wildShapesMax - 1).coerceAtLeast(0)),
                                                    null
                                                )
                                            }) { Icon(Icons.Default.Remove, contentDescription = "Decrease max resource") }
                                            Text("${(hero.wildShapesMax - hero.wildShapesUsed).coerceAtLeast(0)} / ${hero.wildShapesMax}")
                                            IconButton(onClick = {
                                                onUpdateFields(
                                                    hero.id,
                                                    mapOf("wildShapesMax" to (hero.wildShapesMax + 1).coerceAtMost(10)),
                                                    null
                                                )
                                            }) { Icon(Icons.Default.Add, contentDescription = "Increase max resource") }
                                        }
                                    }
                                    if (hero.wildShapesMax > 0) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (i in 1..hero.wildShapesMax) {
                                                val expended = i <= hero.wildShapesUsed
                                                FilterChip(
                                                    selected = !expended,
                                                    onClick = {
                                                        val nextUsed = if (expended) i - 1 else i
                                                        onUpdateFields(hero.id, mapOf("wildShapesUsed" to nextUsed), null)
                                                    },
                                                    label = { Text(if (expended) "Used" else "Ready") }
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        // Death Saves & Fighting Styles / Features
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Text("Death Saves", style = MaterialTheme.typography.titleMedium)
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Success: ")
                                            (1..3).forEach { pip ->
                                                Checkbox(
                                                    checked = hero.deathSaveSuccesses >= pip,
                                                    onCheckedChange = { checked ->
                                                        val next = if (checked) pip else pip - 1
                                                        onUpdateFields(hero.id, mapOf("deathSaveSuccesses" to next), null)
                                                    }
                                                )
                                            }
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Fail: ")
                                            (1..3).forEach { pip ->
                                                Checkbox(
                                                    checked = hero.deathSaveFailures >= pip,
                                                    onCheckedChange = { checked ->
                                                        val next = if (checked) pip else pip - 1
                                                        onUpdateFields(hero.id, mapOf("deathSaveFailures" to next), null)
                                                    }
                                                )
                                            }
                                        }
                                    }
                                    if (hero.fightingStyles.isNotEmpty()) {
                                        Text("Fighting Styles: ${hero.fightingStyles.joinToString(", ")}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.primary)
                                    }
                                    Text("Features: ${hero.features.joinToString(" • ")}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                        }
                    }

                    1 -> {
                        // Stats & Skills (Editable offline + Tap to Roll!)
                        item {
                            Text("Tap any ability or skill to roll d20, or adjust scores directly:", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        item {
                            val stats = listOf(
                                Triple("STR", "strength", hero.strength),
                                Triple("DEX", "dexterity", hero.dexterity),
                                Triple("CON", "constitution", hero.constitution),
                                Triple("INT", "intelligence", hero.intelligence),
                                Triple("WIS", "wisdom", hero.wisdom),
                                Triple("CHA", "charisma", hero.charisma)
                            )
                            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                stats.forEach { (abbr, fieldName, score) ->
                                    val mod = hero.abilityModifier(score)
                                    Card(
                                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                        shape = RoundedCornerShape(14.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 12.dp, vertical = 8.dp),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .clickable {
                                                        onRollCheck(20, mod, "$abbr Check", RollMode.NORMAL)
                                                    }
                                            ) {
                                                Icon(Icons.Default.Casino, contentDescription = "Roll $abbr", tint = MaterialTheme.colorScheme.primary)
                                                Spacer(modifier = Modifier.width(10.dp))
                                                Text("$abbr  ${hero.formatMod(mod)}", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                            }
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                IconButton(onClick = {
                                                    onUpdateFields(hero.id, mapOf(fieldName to (score - 1).coerceAtLeast(1)), null)
                                                }) { Icon(Icons.Default.Remove, contentDescription = "Decrease $abbr") }
                                                Text("$score", style = MaterialTheme.typography.titleMedium)
                                                IconButton(onClick = {
                                                    onUpdateFields(hero.id, mapOf(fieldName to (score + 1).coerceAtMost(30)), null)
                                                }) { Icon(Icons.Default.Add, contentDescription = "Increase $abbr") }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        item {
                            Text("Skills", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                SrdCatalog.skills.forEach { (skill, abil) ->
                                    val isProf = hero.skillProficiencies.contains(skill)
                                    val bonus = hero.modifierFor(abil) + if (isProf) hero.proficiencyBonus else 0
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(12.dp))
                                            .background(MaterialTheme.colorScheme.surfaceVariant)
                                            .clickable {
                                                onRollCheck(20, bonus, "$skill ($abil)", RollMode.NORMAL)
                                            }
                                            .padding(horizontal = 12.dp, vertical = 6.dp),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Checkbox(
                                                checked = isProf,
                                                onCheckedChange = { checked ->
                                                    val updated = if (checked) (hero.skillProficiencies + skill).distinct()
                                                    else hero.skillProficiencies - skill
                                                    onUpdateFields(hero.id, mapOf("skillProficiencies" to updated), null)
                                                }
                                            )
                                            Text("$skill ($abil)", style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Text(
                                            hero.formatMod(bonus),
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    2 -> {
                        // Spells & Cantrips (Fully Editable In-App!)
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text("Spell Slots", style = MaterialTheme.typography.titleMedium)
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            IconButton(onClick = {
                                                onUpdateFields(hero.id, mapOf("spellSlotsMax" to (hero.spellSlotsMax - 1).coerceAtLeast(0)), null)
                                            }) { Icon(Icons.Default.Remove, contentDescription = "Decrease max slots") }
                                            Text("${(hero.spellSlotsMax - hero.spellSlotsUsed).coerceAtLeast(0)} / ${hero.spellSlotsMax}")
                                            IconButton(onClick = {
                                                onUpdateFields(hero.id, mapOf("spellSlotsMax" to (hero.spellSlotsMax + 1).coerceAtMost(30)), null)
                                            }) { Icon(Icons.Default.Add, contentDescription = "Increase max slots") }
                                        }
                                    }
                                    if (hero.spellSlotsMax > 0) {
                                        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            for (i in 1..hero.spellSlotsMax) {
                                                val used = i <= hero.spellSlotsUsed
                                                FilterChip(
                                                    selected = !used,
                                                    onClick = {
                                                        val nextUsed = if (used) i - 1 else i
                                                        onUpdateFields(hero.id, mapOf("spellSlotsUsed" to nextUsed), null)
                                                    },
                                                    label = { Text(if (used) "Expended" else "Slot $i") }
                                                )
                                            }
                                        }
                                    }
                                    Button(
                                        onClick = { showSpellEditorDialog = true },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .testTag("edit_spells_button")
                                    ) {
                                        Text("Edit Cantrips & Prepared Spells")
                                    }
                                }
                            }
                        }

                        item {
                            Text("Cantrips (${hero.cantrips.size})", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (hero.cantrips.isEmpty()) {
                                Text("No cantrips selected. Tap 'Edit Cantrips & Prepared Spells' above.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                    hero.cantrips.forEach { cantrip ->
                                        AssistChip(onClick = { showSpellEditorDialog = true }, label = { Text(cantrip) })
                                    }
                                }
                            }
                        }

                        item {
                            Text("Prepared Spells (${hero.preparedSpells.size})", style = MaterialTheme.typography.titleMedium)
                            Spacer(modifier = Modifier.height(6.dp))
                            if (hero.preparedSpells.isEmpty()) {
                                Text("No prepared spells yet.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            } else {
                                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    hero.preparedSpells.forEach { spellName ->
                                        val def = SrdCatalog.spells.firstOrNull { it.name == spellName }
                                        Card(
                                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                            shape = RoundedCornerShape(14.dp)
                                        ) {
                                            Column(modifier = Modifier.padding(12.dp)) {
                                                Text(
                                                    if (def != null) "${def.name} (Lvl ${def.level} ${def.school})" else spellName,
                                                    style = MaterialTheme.typography.titleSmall,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                if (def != null) {
                                                    Text(def.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    3 -> {
                        // Gear, Gold, Notes & PDF Export
                        item {
                            Card(
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                                shape = RoundedCornerShape(16.dp)
                            ) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(14.dp),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Text("Coin Pouch: ${hero.goldPieces} gp", style = MaterialTheme.typography.titleMedium)
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        FilledTonalButton(onClick = {
                                            onUpdateFields(hero.id, mapOf("goldPieces" to (hero.goldPieces - 10).coerceAtLeast(0)), null)
                                        }) { Text("-10") }
                                        Button(onClick = {
                                            onUpdateFields(hero.id, mapOf("goldPieces" to hero.goldPieces + 10), null)
                                        }) { Text("+10") }
                                    }
                                }
                            }
                        }

                        item {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                OutlinedTextField(
                                    value = newGearItem,
                                    onValueChange = { newGearItem = it },
                                    label = { Text("Add Equipment / Loot") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                Button(onClick = {
                                    if (newGearItem.isNotBlank()) {
                                        onUpdateFields(hero.id, mapOf("equipment" to (hero.equipment + newGearItem.trim()).take(60)), null)
                                        newGearItem = ""
                                    }
                                }) { Text("Add") }
                            }
                            Spacer(modifier = Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                                hero.equipment.forEach { gear ->
                                    AssistChip(
                                        onClick = {
                                            onUpdateFields(hero.id, mapOf("equipment" to (hero.equipment - gear)), "Removed $gear")
                                        },
                                        label = { Text("$gear  ×") }
                                    )
                                }
                            }
                        }

                        item {
                            OutlinedTextField(
                                value = notesDraft,
                                onValueChange = { notesDraft = it },
                                label = { Text("Session Notes & Backstory") },
                                minLines = 4,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                Button(
                                    onClick = { onUpdateFields(hero.id, mapOf("notes" to notesDraft.take(4000)), "Notes saved!") },
                                    modifier = Modifier.weight(1f)
                                ) { Text("Save Notes") }
                                OutlinedButton(
                                    onClick = { onExportPdf(hero) },
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.PictureAsPdf, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Export PDF")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showLevelUpDialog) {
        LevelUpDialog(
            hero = hero,
            onDismiss = { showLevelUpDialog = false },
            onConfirmLevelUp = { nextLevel, nextMaxHp, nextSubclass, nextStyle ->
                val updates = mutableMapOf<String, Any>(
                    "level" to nextLevel,
                    "maxHp" to nextMaxHp,
                    "currentHp" to (hero.currentHp + (nextMaxHp - hero.maxHp)).coerceAtLeast(1),
                    "proficiencyBonus" to ((nextLevel - 1) / 4 + 2),
                    "subclass" to nextSubclass
                )
                if (nextStyle.isNotBlank() && !hero.fightingStyles.contains(nextStyle)) {
                    updates["fightingStyles"] = (hero.fightingStyles + nextStyle).take(10)
                }
                onUpdateFields(hero.id, updates, "${hero.name} reached Level $nextLevel!")
                showLevelUpDialog = false
            }
        )
    }

    if (showSpellEditorDialog) {
        SpellEditorDialog(
            hero = hero,
            onDismiss = { showSpellEditorDialog = false },
            onSaveSpells = { cantrips, prepared ->
                onUpdateFields(
                    hero.id,
                    mapOf("cantrips" to cantrips.take(15), "preparedSpells" to prepared.take(40)),
                    "Spellbook updated!"
                )
                showSpellEditorDialog = false
            }
        )
    }

    if (showDeleteConfirm) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${hero.name}?") },
            text = { Text("This removes the character sheet from your cloud roster.") },
            confirmButton = {
                Button(onClick = {
                    showDeleteConfirm = false
                    onDeleteHero(hero.id)
                }) { Text("Delete") }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun VitalStatBox(
    label: String,
    value: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(14.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            Text(value, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.Bold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LevelUpDialog(
    hero: CharacterSheet,
    onDismiss: () -> Unit,
    onConfirmLevelUp: (nextLevel: Int, nextMaxHp: Int, subclass: String, addedStyle: String) -> Unit
) {
    val nextLevel = (hero.level + 1).coerceAtMost(20)
    val classDef = SrdCatalog.classes.firstOrNull { it.name == hero.charClass }
    val avgGain = ((classDef?.hitDie ?: 8) / 2 + 1 + hero.modifierFor("CON")).coerceAtLeast(1)
    var hpGain by remember { mutableIntStateOf(avgGain) }
    var subclass by remember { mutableStateOf(hero.subclass.ifBlank { classDef?.subclasses?.firstOrNull() ?: "" }) }
    var extraStyle by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Level Up to Level $nextLevel") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Max HP Increase: +$hpGain (New Max HP: ${hero.maxHp + hpGain})")
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilledTonalButton(onClick = { if (hpGain > 1) hpGain-- }) { Text("-1") }
                    FilledTonalButton(onClick = { hpGain++ }) { Text("+1") }
                }
                if (classDef != null) {
                    Text("Subclass:", style = MaterialTheme.typography.labelLarge)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        classDef.subclasses.forEach { sub ->
                            FilterChip(
                                selected = subclass == sub,
                                onClick = { subclass = sub },
                                label = { Text(sub) }
                            )
                        }
                    }
                }
                Text("Optional Fighting Style:", style = MaterialTheme.typography.labelLarge)
                FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    SrdCatalog.fightingStyles.take(5).forEach { st ->
                        FilterChip(
                            selected = extraStyle == st.name,
                            onClick = { extraStyle = if (extraStyle == st.name) "" else st.name },
                            label = { Text(st.name) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirmLevelUp(nextLevel, hero.maxHp + hpGain, subclass, extraStyle) }) {
                Text("Confirm Level $nextLevel")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SpellEditorDialog(
    hero: CharacterSheet,
    onDismiss: () -> Unit,
    onSaveSpells: (List<String>, List<String>) -> Unit
) {
    var cantrips by remember { mutableStateOf(hero.cantrips) }
    var prepared by remember { mutableStateOf(hero.preparedSpells) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Cantrips & Spells") },
        text = {
            LazyColumn(
                modifier = Modifier.height(340.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                item {
                    Text("Cantrips", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SrdCatalog.spells.filter { it.level == 0 }.forEach { sp ->
                            val active = cantrips.contains(sp.name)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    cantrips = if (active) cantrips - sp.name else cantrips + sp.name
                                },
                                label = { Text(sp.name) }
                            )
                        }
                    }
                }
                item {
                    Text("Leveled Spells", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        SrdCatalog.spells.filter { it.level > 0 }.forEach { sp ->
                            val active = prepared.contains(sp.name)
                            FilterChip(
                                selected = active,
                                onClick = {
                                    prepared = if (active) prepared - sp.name else prepared + sp.name
                                },
                                label = { Text("L${sp.level} ${sp.name}") }
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSaveSpells(cantrips, prepared) }) {
                Text("Save Spells")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
