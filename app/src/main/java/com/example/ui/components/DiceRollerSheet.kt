package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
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
import androidx.compose.material.icons.filled.Casino
import androidx.compose.material.icons.filled.DeleteSweep
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.utils.DiceRollResult
import com.example.utils.RollMode

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun DiceRollerSheet(
    latestRoll: DiceRollResult?,
    history: List<DiceRollResult>,
    onRoll: (sides: Int, count: Int, modifier: Int, label: String, mode: RollMode) -> Unit,
    onClearHistory: () -> Unit,
    onDismiss: () -> Unit
) {
    var diceCount by remember { mutableIntStateOf(1) }
    var modifier by remember { mutableIntStateOf(0) }
    var rollMode by remember { mutableStateOf(RollMode.NORMAL) }
    val diceTypes = listOf(4, 6, 8, 10, 12, 20, 100)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Casino,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Dice Tray", style = MaterialTheme.typography.headlineMedium)
                }
                if (history.isNotEmpty()) {
                    TextButton(onClick = onClearHistory) {
                        Icon(Icons.Default.DeleteSweep, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Clear")
                    }
                }
            }

            if (latestRoll != null) {
                val containerColor = when {
                    latestRoll.isCrit -> MaterialTheme.colorScheme.primaryContainer
                    latestRoll.isFumble -> MaterialTheme.colorScheme.errorContainer
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = containerColor),
                    shape = RoundedCornerShape(18.dp)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = latestRoll.label,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${latestRoll.formula}  •  Dice: ${latestRoll.rolls.joinToString(", ")}" +
                                    (if (latestRoll.secondaryRoll != null) " (dropped ${latestRoll.secondaryRoll})" else ""),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (latestRoll.isCrit) {
                                Text("NATURAL 20!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            } else if (latestRoll.isFumble) {
                                Text("NATURAL 1!", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.error)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primary),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = "${latestRoll.total}",
                                style = MaterialTheme.typography.headlineMedium,
                                color = MaterialTheme.colorScheme.onPrimary
                            )
                        }
                    }
                }
            }

            // Advantage / Normal / Disadvantage
            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                RollMode.entries.forEachIndexed { index, mode ->
                    SegmentedButton(
                        selected = rollMode == mode,
                        onClick = { rollMode = mode },
                        shape = SegmentedButtonDefaults.itemShape(index, RollMode.entries.size)
                    ) {
                        Text(
                            when (mode) {
                                RollMode.NORMAL -> "Normal"
                                RollMode.ADVANTAGE -> "Advantage"
                                RollMode.DISADVANTAGE -> "Disadv."
                            },
                            style = MaterialTheme.typography.labelMedium
                        )
                    }
                }
            }

            // Count & Modifier steppers
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (diceCount > 1) diceCount-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease dice count")
                        }
                        Text("${diceCount}x Dice", style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = { if (diceCount < 12) diceCount++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase dice count")
                        }
                    }
                }
                Card(
                    modifier = Modifier.weight(1f),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 8.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(onClick = { if (modifier > -15) modifier-- }) {
                            Icon(Icons.Default.Remove, contentDescription = "Decrease modifier")
                        }
                        val modStr = if (modifier >= 0) "+$modifier" else "$modifier"
                        Text("Mod $modStr", style = MaterialTheme.typography.titleSmall)
                        IconButton(onClick = { if (modifier < 20) modifier++ }) {
                            Icon(Icons.Default.Add, contentDescription = "Increase modifier")
                        }
                    }
                }
            }

            // Die buttons
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                diceTypes.forEach { sides ->
                    val isD20 = sides == 20
                    if (isD20) {
                        Button(
                            onClick = {
                                onRoll(sides, diceCount, modifier, "${diceCount}d$sides Check", rollMode)
                            },
                            modifier = Modifier.testTag("roll_d$sides"),
                            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.primary)
                        ) {
                            Text("d$sides", fontWeight = FontWeight.Bold)
                        }
                    } else {
                        FilledTonalButton(
                            onClick = {
                                onRoll(sides, diceCount, modifier, "${diceCount}d$sides Roll", RollMode.NORMAL)
                            },
                            modifier = Modifier.testTag("roll_d$sides")
                        ) {
                            Text("d$sides")
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                HorizontalDivider()
                Text("Recent Rolls", style = MaterialTheme.typography.labelLarge)
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(150.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    items(history) { item ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f))
                                .padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(item.label, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.Medium)
                                Text(
                                    "${item.formula} -> [${item.rolls.joinToString()}]",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Text(
                                "${item.total}",
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
