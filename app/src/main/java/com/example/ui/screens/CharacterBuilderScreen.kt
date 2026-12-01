package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.Check
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.model.CharacterSheet
import com.example.data.srd.SrdCatalog
import com.example.utils.DiceEngine
import kotlin.math.floor
import kotlin.math.roundToInt

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun CharacterBuilderScreen(
    onBack: () -> Unit,
    onCreateHero: (CharacterSheet) -> Unit
) {
    BackHandler(onBack = onBack)

    var name by remember { mutableStateOf("") }
    var selectedRace by remember { mutableStateOf(SrdCatalog.races.first()) }
    var selectedClass by remember { mutableStateOf(SrdCatalog.classes.first { it.name == "Fighter" }) }
    var selectedSubclass by remember { mutableStateOf(selectedClass.subclasses.first()) }
    var level by remember { mutableIntStateOf(1) }
    var background by remember { mutableStateOf(SrdCatalog.backgrounds.first()) }
    var alignment by remember { mutableStateOf(SrdCatalog.alignments[1]) }

    val selectedFightingStyles = remember { mutableStateListOf<String>() }
    val selectedSkills = remember { mutableStateListOf("Athletics", "Perception") }

    var str by remember { mutableIntStateOf(15) }
    var dex by remember { mutableIntStateOf(14) }
    var con by remember { mutableIntStateOf(13) }
    var intel by remember { mutableIntStateOf(10) }
    var wis by remember { mutableIntStateOf(12) }
    var cha by remember { mutableIntStateOf(8) }

    val selectedCantrips = remember { mutableStateListOf<String>() }
    val selectedSpells = remember { mutableStateListOf<String>() }

    val conMod = floor((con - 10) / 2.0).toInt()
    val dexMod = floor((dex - 10) / 2.0).toInt()
    val computedMaxHp = ((selectedClass.hitDie + conMod) + (level - 1) * ((selectedClass.hitDie / 2 + 1) + conMod)).coerceAtLeast(1)
    val computedAc = (10 + dexMod + (if (selectedClass.name in listOf("Fighter", "Paladin", "Cleric")) 4 else 0) +
        (if (selectedFightingStyles.contains("Defense")) 1 else 0)).coerceAtLeast(10)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Forge New Hero", style = MaterialTheme.typography.titleLarge) },
                navigationIcon = {
                    IconButton(onClick = onBack, modifier = Modifier.testTag("builder_back_button")) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { innerPadding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Hero Name") },
                    placeholder = { Text("e.g., Theren Ironfoot") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hero_name_input")
                )
            }

            // Level slider
            item {
                Card(
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Column(modifier = Modifier.padding(16.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("Starting Level: $level", style = MaterialTheme.typography.titleMedium)
                            Text(
                                "HP $computedMaxHp  •  AC $computedAc  •  Prof +${(level - 1) / 4 + 2}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Slider(
                            value = level.toFloat(),
                            onValueChange = { level = it.roundToInt().coerceIn(1, 20) },
                            valueRange = 1f..20f,
                            steps = 18
                        )
                    }
                }
            }

            // Race Picker
            item {
                Text("Race & Lineage", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SrdCatalog.races.forEach { race ->
                        FilterChip(
                            selected = selectedRace.name == race.name,
                            onClick = { selectedRace = race },
                            label = { Text(race.name) }
                        )
                    }
                }
                Text(
                    text = "${selectedRace.abilityBonuses} • Speed ${selectedRace.speed} ft. • ${selectedRace.traits.joinToString(", ")}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            // Class Picker (all 12 classes!)
            item {
                Text("Class (All 12 Unlocked)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SrdCatalog.classes.forEach { cls ->
                        FilterChip(
                            selected = selectedClass.name == cls.name,
                            onClick = {
                                selectedClass = cls
                                selectedSubclass = cls.subclasses.first()
                                selectedSkills.clear()
                                selectedSkills.addAll(cls.recommendedSkills.take(2))
                                selectedCantrips.clear()
                                selectedSpells.clear()
                            },
                            label = { Text("${cls.name} (d${cls.hitDie})") }
                        )
                    }
                }
            }

            // Subclass Picker (all subclasses unlocked!)
            item {
                Text("Subclass / Archetype", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    selectedClass.subclasses.forEach { sub ->
                        FilterChip(
                            selected = selectedSubclass == sub,
                            onClick = { selectedSubclass = sub },
                            label = { Text(sub) }
                        )
                    }
                }
            }

            // Fighting Styles (All 10 styles open for any martial/custom build!)
            item {
                Text("Fighting Styles (Optional / Multi-Select)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SrdCatalog.fightingStyles.forEach { style ->
                        val picked = selectedFightingStyles.contains(style.name)
                        FilterChip(
                            selected = picked,
                            onClick = {
                                if (picked) selectedFightingStyles.remove(style.name)
                                else selectedFightingStyles.add(style.name)
                            },
                            label = { Text(style.name) }
                        )
                    }
                }
                if (selectedFightingStyles.isNotEmpty()) {
                    val last = SrdCatalog.fightingStyles.firstOrNull { it.name == selectedFightingStyles.last() }
                    if (last != null) {
                        Text(
                            text = "${last.name}: ${last.summary}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }
                }
            }

            // Ability Scores
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Ability Scores", style = MaterialTheme.typography.titleMedium)
                    FilledTonalButton(
                        onClick = {
                            val rolled = List(6) { DiceEngine.roll4d6DropLowest() }.sortedDescending()
                            str = rolled[0]; dex = rolled[1]; con = rolled[2]
                            wis = rolled[3]; intel = rolled[4]; cha = rolled[5]
                        }
                    ) {
                        Icon(Icons.Default.Casino, contentDescription = null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Roll 4d6")
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    AbilityStepperRow("STR", str) { str = it }
                    AbilityStepperRow("DEX", dex) { dex = it }
                    AbilityStepperRow("CON", con) { con = it }
                    AbilityStepperRow("INT", intel) { intel = it }
                    AbilityStepperRow("WIS", wis) { wis = it }
                    AbilityStepperRow("CHA", cha) { cha = it }
                }
            }

            // Skill Proficiencies
            item {
                Text("Skill Proficiencies (${selectedSkills.size} selected)", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SrdCatalog.skills.forEach { (skill, abil) ->
                        val picked = selectedSkills.contains(skill)
                        FilterChip(
                            selected = picked,
                            onClick = {
                                if (picked) selectedSkills.remove(skill) else selectedSkills.add(skill)
                            },
                            label = { Text("$skill ($abil)") }
                        )
                    }
                }
            }

            // Spells if caster (or open for any character!)
            item {
                val classSpells = SrdCatalog.spells.filter { it.classes.contains(selectedClass.name) }
                if (classSpells.isNotEmpty()) {
                    Text("${selectedClass.name} Cantrips & Spells", style = MaterialTheme.typography.titleMedium)
                    Spacer(modifier = Modifier.height(8.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        classSpells.forEach { sp ->
                            val isCantrip = sp.level == 0
                            val targetList = if (isCantrip) selectedCantrips else selectedSpells
                            val picked = targetList.contains(sp.name)
                            FilterChip(
                                selected = picked,
                                onClick = {
                                    if (picked) targetList.remove(sp.name) else targetList.add(sp.name)
                                },
                                label = { Text("${if (isCantrip) "0" else "L${sp.level}"} • ${sp.name}") }
                            )
                        }
                    }
                }
            }

            // Background & Alignment
            item {
                Text("Background & Alignment", style = MaterialTheme.typography.titleMedium)
                Spacer(modifier = Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    SrdCatalog.backgrounds.forEach { bg ->
                        FilterChip(
                            selected = background == bg,
                            onClick = { background = bg },
                            label = { Text(bg) }
                        )
                    }
                }
            }

            item {
                Button(
                    onClick = {
                        val finalName = name.trim().ifBlank { "${selectedRace.name} ${selectedClass.name}" }
                        val spellSlots = if (selectedClass.spellcastingAbility != null) (level + 1).coerceIn(2, 16) else 0
                        val sheet = CharacterSheet(
                            name = finalName,
                            race = selectedRace.name,
                            charClass = selectedClass.name,
                            subclass = selectedSubclass,
                            level = level,
                            background = background,
                            alignment = alignment,
                            fightingStyles = selectedFightingStyles.toList(),
                            strength = str,
                            dexterity = dex,
                            constitution = con,
                            intelligence = intel,
                            wisdom = wis,
                            charisma = cha,
                            maxHp = computedMaxHp,
                            currentHp = computedMaxHp,
                            armorClass = computedAc,
                            speed = selectedRace.speed,
                            proficiencyBonus = (level - 1) / 4 + 2,
                            skillProficiencies = selectedSkills.toList(),
                            savingThrowProficiencies = selectedClass.savingThrows,
                            cantrips = selectedCantrips.toList(),
                            preparedSpells = selectedSpells.toList(),
                            spellSlotsMax = spellSlots,
                            spellSlotsUsed = 0,
                            wildShapesMax = selectedClass.wildShapeMaxBase + (if (level >= 3) 1 else 0),
                            wildShapesUsed = 0,
                            goldPieces = 25,
                            equipment = selectedClass.startingEquipment,
                            features = selectedClass.baseFeatures + selectedRace.traits
                        )
                        onCreateHero(sheet)
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(54.dp)
                        .testTag("save_new_hero_button"),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.Check, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Save & Sync Hero", style = MaterialTheme.typography.titleMedium)
                }
                Spacer(modifier = Modifier.height(24.dp))
            }
        }
    }
}

@Composable
private fun AbilityStepperRow(
    label: String,
    value: Int,
    onValueChange: (Int) -> Unit
) {
    val mod = floor((value - 10) / 2.0).toInt()
    val modText = if (mod >= 0) "+$mod" else "$mod"
    Card(
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(12.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("$label ($modText)", style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilledTonalButton(onClick = { if (value > 3) onValueChange(value - 1) }) { Text("-") }
                Text("$value", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                FilledTonalButton(onClick = { if (value < 20) onValueChange(value + 1) }) { Text("+") }
            }
        }
    }
}
