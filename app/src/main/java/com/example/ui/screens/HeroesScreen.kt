package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.model.CharacterSheet
import com.example.data.model.UiState

@Composable
fun HeroesScreen(
    charactersState: UiState<List<CharacterSheet>>,
    loadArtBitmap: (String) -> Bitmap?,
    onCreateNewHero: () -> Unit,
    onCreateStarterHero: (CharacterSheet) -> Unit,
    onSelectHero: (CharacterSheet) -> Unit
) {
    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(172.dp)
                    .clip(RoundedCornerShape(22.dp))
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_hero_campaign),
                    contentDescription = "Hero roster banner",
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
                                    MaterialTheme.colorScheme.background.copy(alpha = 0.45f)
                                )
                            )
                        )
                )
                Column(
                    modifier = Modifier
                        .align(Alignment.CenterStart)
                        .padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Unlimited Heroes",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    Text(
                        text = "All 12 classes, every subclass & fighting style unlocked. Edit offline anytime.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Button(
                        onClick = onCreateNewHero,
                        modifier = Modifier.testTag("forge_new_hero_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Forge Hero")
                    }
                }
            }
        }

        when (charactersState) {
            is UiState.Loading -> {
                item {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(32.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }
            }

            is UiState.Error -> {
                item {
                    Card(
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Sync issue: ${charactersState.message}",
                            color = MaterialTheme.colorScheme.onErrorContainer,
                            modifier = Modifier.padding(16.dp)
                        )
                    }
                }
            }

            is UiState.Success -> {
                val heroes = charactersState.data
                if (heroes.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
                            shape = RoundedCornerShape(20.dp)
                        ) {
                            Column(
                                modifier = Modifier.padding(20.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Your Roster Awaits",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "Build a custom 5e character from scratch or start right away with a ready-to-play Drunken Master Monk or Evocation Wizard.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    FilledTonalButton(
                                        onClick = { onCreateStarterHero(sampleDrunkenMonk()) },
                                        modifier = Modifier.testTag("quick_start_monk_button")
                                    ) {
                                        Icon(Icons.Default.Bolt, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Drunken Monk (Lvl 3)")
                                    }
                                    FilledTonalButton(
                                        onClick = { onCreateStarterHero(sampleEvokerWizard()) },
                                        modifier = Modifier.testTag("quick_start_wizard_button")
                                    ) {
                                        Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Evoker Wizard (Lvl 3)")
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(heroes, key = { it.id }) { hero ->
                        HeroCard(
                            hero = hero,
                            portraitBitmap = remember(hero.portraitFileName) { loadArtBitmap(hero.portraitFileName) },
                            onClick = { onSelectHero(hero) }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun HeroCard(
    hero: CharacterSheet,
    portraitBitmap: Bitmap?,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .testTag("hero_card_${hero.id}"),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
        shape = RoundedCornerShape(18.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(56.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.secondaryContainer),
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
                            Icons.Default.Person,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(14.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = hero.name,
                        style = MaterialTheme.typography.titleLarge,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Lvl ${hero.level} ${hero.race} ${hero.charClass}" +
                            if (hero.subclass.isNotBlank()) " • ${hero.subclass}" else "",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
                AssistChip(
                    onClick = onClick,
                    label = { Text("AC ${hero.armorClass}", style = MaterialTheme.typography.labelSmall) },
                    leadingIcon = { Icon(Icons.Default.Shield, contentDescription = null, modifier = Modifier.size(14.dp)) }
                )
            }

            val hpRatio = if (hero.maxHp > 0) (hero.currentHp.toFloat() / hero.maxHp).coerceIn(0f, 1f) else 0f
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Favorite,
                    contentDescription = "Hit points",
                    tint = MaterialTheme.colorScheme.tertiary,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                LinearProgressIndicator(
                    progress = { hpRatio },
                    modifier = Modifier
                        .weight(1f)
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = MaterialTheme.colorScheme.tertiary,
                    trackColor = MaterialTheme.colorScheme.background
                )
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "${hero.currentHp}/${hero.maxHp} HP",
                    style = MaterialTheme.typography.labelSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

private fun sampleDrunkenMonk(): CharacterSheet = CharacterSheet(
    name = "Kaelen Vane",
    race = "Half-Elf",
    charClass = "Monk",
    subclass = "Way of the Drunken Master",
    level = 3,
    background = "Folk Hero",
    alignment = "Chaotic Good",
    fightingStyles = listOf("Unarmed Fighting"),
    strength = 12,
    dexterity = 17,
    constitution = 14,
    intelligence = 10,
    wisdom = 16,
    charisma = 12,
    maxHp = 24,
    currentHp = 24,
    armorClass = 16,
    speed = 40,
    proficiencyBonus = 2,
    skillProficiencies = listOf("Acrobatics", "Performance", "Stealth", "Insight"),
    savingThrowProficiencies = listOf("STR", "DEX"),
    wildShapesMax = 3,
    wildShapesUsed = 0,
    goldPieces = 45,
    equipment = listOf("Quarterstaff", "10 Darts", "Brewer's Supplies", "Explorer's Pack"),
    features = listOf("Unarmored Defense", "Martial Arts (1d6)", "Flurry of Blows", "Drunken Technique"),
    notes = "Ready for solo dungeon delves."
)

private fun sampleEvokerWizard(): CharacterSheet = CharacterSheet(
    name = "Lyra Ashwhisper",
    race = "Elf",
    charClass = "Wizard",
    subclass = "School of Evocation",
    level = 3,
    background = "Sage",
    alignment = "Neutral Good",
    strength = 8,
    dexterity = 14,
    constitution = 14,
    intelligence = 17,
    wisdom = 12,
    charisma = 10,
    maxHp = 20,
    currentHp = 20,
    armorClass = 12,
    speed = 30,
    proficiencyBonus = 2,
    skillProficiencies = listOf("Arcana", "Investigation", "History", "Perception"),
    savingThrowProficiencies = listOf("INT", "WIS"),
    cantrips = listOf("Fire Bolt", "Mage Hand", "Minor Illusion"),
    preparedSpells = listOf("Magic Missile", "Shield", "Detect Magic", "Misty Step"),
    spellSlotsMax = 6,
    spellSlotsUsed = 0,
    wildShapesMax = 1,
    wildShapesUsed = 0,
    goldPieces = 60,
    equipment = listOf("Spellbook", "Crystal Arcane Focus", "Dagger", "Scholar's Pack"),
    features = listOf("Spellcasting", "Arcane Recovery", "Sculpt Spells", "Darkvision 60 ft."),
    notes = "Studying ancient draconic runes."
)
