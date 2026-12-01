package com.example.utils

import kotlin.random.Random

enum class RollMode {
    NORMAL,
    ADVANTAGE,
    DISADVANTAGE
}

data class DiceRollResult(
    val label: String,
    val formula: String,
    val rolls: List<Int>,
    val secondaryRoll: Int? = null,
    val modifier: Int,
    val total: Int,
    val rollMode: RollMode = RollMode.NORMAL,
    val isCrit: Boolean = false,
    val isFumble: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

object DiceEngine {
    fun rollDie(
        sides: Int,
        count: Int = 1,
        modifier: Int = 0,
        label: String = "${count}d$sides",
        mode: RollMode = RollMode.NORMAL
    ): DiceRollResult {
        if (sides == 20 && count == 1 && mode != RollMode.NORMAL) {
            val r1 = Random.nextInt(1, 21)
            val r2 = Random.nextInt(1, 21)
            val chosen = if (mode == RollMode.ADVANTAGE) maxOf(r1, r2) else minOf(r1, r2)
            val discarded = if (chosen == r1) r2 else r1
            return DiceRollResult(
                label = label,
                formula = "1d20" + formatMod(modifier) + if (mode == RollMode.ADVANTAGE) " (Adv)" else " (Dis)",
                rolls = listOf(chosen),
                secondaryRoll = discarded,
                modifier = modifier,
                total = chosen + modifier,
                rollMode = mode,
                isCrit = chosen == 20,
                isFumble = chosen == 1
            )
        }

        val rolls = List(count.coerceIn(1, 20)) { Random.nextInt(1, sides + 1) }
        val sum = rolls.sum()
        val isD20Single = sides == 20 && count == 1
        return DiceRollResult(
            label = label,
            formula = "${count}d$sides${formatMod(modifier)}",
            rolls = rolls,
            modifier = modifier,
            total = sum + modifier,
            rollMode = RollMode.NORMAL,
            isCrit = isD20Single && rolls.first() == 20,
            isFumble = isD20Single && rolls.first() == 1
        )
    }

    fun roll4d6DropLowest(): Int {
        val rolls = List(4) { Random.nextInt(1, 7) }.sortedDescending()
        return rolls.take(3).sum()
    }

    private fun formatMod(mod: Int): String = when {
        mod > 0 -> "+$mod"
        mod < 0 -> "$mod"
        else -> ""
    }
}
