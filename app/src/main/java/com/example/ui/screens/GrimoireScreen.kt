package com.example.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CharacterSheet
import com.example.data.model.HomebrewEntry
import com.example.data.model.HomebrewType
import com.example.data.model.UiState
import com.example.data.srd.SpellDef
import com.example.data.srd.SrdCatalog

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GrimoireScreen(
    characters: List<CharacterSheet>,
    homebrewEntries: List<HomebrewEntry>,
    oracleState: UiState<String>?,
    onAskOracle: (String) -> Unit,
    onClearOracle: () -> Unit,
    onPrepareSpellOnHero: (CharacterSheet, SpellDef) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedTag by remember { mutableStateOf<String?>(null) }
    var selectedLevel by remember { mutableStateOf<Int?>(null) }
    var selectedSpell by remember { mutableStateOf<SpellDef?>(null) }
    var showOracleDialog by remember { mutableStateOf(false) }

    val homebrewSpells = remember(homebrewEntries) {
        homebrewEntries
            .filter { it.entryType == HomebrewType.SPELL.name }
            .map { hb ->
                SpellDef(
                    name = hb.name,
                    level = hb.rarityOrLevel.filter { it.isDigit() }.toIntOrNull() ?: 1,
                    school = hb.category.ifBlank { "Homebrew" },
                    castingTime = "1 Action",
                    range = "60 ft.",
                    duration = "Instantaneous",
                    components = "V, S",
                    classes = listOf("Homebrew"),
                    tags = hb.tags.ifEmpty { listOf("homebrew") },
                    description = "${hb.summary}\n\n${hb.mechanics}".trim()
                )
            }
    }

    val allSpells = remember(homebrewSpells) { homebrewSpells + SrdCatalog.spells }

    val filteredSpells = remember(query, selectedTag, selectedLevel, allSpells) {
        allSpells.filter { sp ->
            val matchesQuery = query.isBlank() ||
                sp.name.contains(query, ignoreCase = true) ||
                sp.school.contains(query, ignoreCase = true) ||
                sp.tags.any { it.contains(query, ignoreCase = true) } ||
                sp.classes.any { it.contains(query, ignoreCase = true) }
            val matchesTag = selectedTag == null || sp.tags.contains(selectedTag)
            val matchesLevel = selectedLevel == null || sp.level == selectedLevel
            matchesQuery && matchesTag && matchesLevel
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text("Spell Grimoire", style = MaterialTheme.typography.headlineMedium)
                    Text("Search spells by tags, school, class, or level", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                FilledTonalButton(
                    onClick = { showOracleDialog = true },
                    modifier = Modifier.testTag("rules_oracle_button")
                ) {
                    Icon(Icons.Default.AutoAwesome, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("5e Oracle")
                }
            }

            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text("Search fireball, radiant, Wizard, ritual...") },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("grimoire_search_input"),
                shape = RoundedCornerShape(14.dp)
            )

            // Tag Search Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = selectedTag == null,
                    onClick = { selectedTag = null },
                    label = { Text("All Tags") }
                )
                SrdCatalog.allSpellTags.forEach { tag ->
                    FilterChip(
                        selected = selectedTag == tag,
                        onClick = { selectedTag = if (selectedTag == tag) null else tag },
                        label = { Text("#$tag") }
                    )
                }
            }

            // Level Filter Chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FilterChip(
                    selected = selectedLevel == null,
                    onClick = { selectedLevel = null },
                    label = { Text("Any Level") }
                )
                (0..5).forEach { lvl ->
                    FilterChip(
                        selected = selectedLevel == lvl,
                        onClick = { selectedLevel = if (selectedLevel == lvl) null else lvl },
                        label = { Text(if (lvl == 0) "Cantrip" else "Level $lvl") }
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            items(filteredSpells, key = { "${it.name}_${it.school}" }) { spell ->
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { selectedSpell = spell },
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(spell.name, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                            Text(
                                if (spell.level == 0) "Cantrip • ${spell.school}" else "Lvl ${spell.level} • ${spell.school}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Text(
                            spell.description,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 2
                        )
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            spell.tags.forEach { tag ->
                                AssistChip(
                                    onClick = { selectedTag = tag },
                                    label = { Text("#$tag", style = MaterialTheme.typography.labelSmall) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (selectedSpell != null) {
        val sp = selectedSpell!!
        AlertDialog(
            onDismissRequest = { selectedSpell = null },
            title = { Text(sp.name) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        "${if (sp.level == 0) "Cantrip" else "Level ${sp.level}"} ${sp.school} • ${sp.castingTime}",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text("Range: ${sp.range} • Duration: ${sp.duration} • Components: ${sp.components}", style = MaterialTheme.typography.bodySmall)
                    Text("Classes: ${sp.classes.joinToString(", ")}", style = MaterialTheme.typography.bodySmall)
                    Text(sp.description, style = MaterialTheme.typography.bodyMedium)
                    if (characters.isNotEmpty()) {
                        Text("Prepare directly onto a Hero:", style = MaterialTheme.typography.labelLarge)
                        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            characters.forEach { hero ->
                                FilledTonalButton(onClick = {
                                    onPrepareSpellOnHero(hero, sp)
                                    selectedSpell = null
                                }) {
                                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(hero.name)
                                }
                            }
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { selectedSpell = null }) { Text("Close") }
            }
        )
    }

    if (showOracleDialog) {
        var question by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = {
                showOracleDialog = false
                onClearOracle()
            },
            title = { Text("5e Rules & Spell Oracle") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = question,
                        onValueChange = { question = it },
                        label = { Text("Ask any 5e rule or spell interaction") },
                        placeholder = { Text("e.g., Can I cast Shield while Wild Shaped?") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    when (oracleState) {
                        is UiState.Loading -> CircularProgressIndicator()
                        is UiState.Success -> Text(oracleState.data, style = MaterialTheme.typography.bodySmall)
                        is UiState.Error -> Text(oracleState.message, color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
                        null -> {}
                    }
                }
            },
            confirmButton = {
                Button(onClick = { if (question.isNotBlank()) onAskOracle(question) }) {
                    Text("Ask Oracle")
                }
            },
            dismissButton = {
                TextButton(onClick = {
                    showOracleDialog = false
                    onClearOracle()
                }) { Text("Close") }
            }
        )
    }
}
