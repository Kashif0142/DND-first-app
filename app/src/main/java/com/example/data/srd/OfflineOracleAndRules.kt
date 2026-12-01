package com.example.data.srd

import kotlin.random.Random

data class RuleTopic(
    val title: String,
    val category: String,
    val summary: String
)

data class OraclePromptResult(
    val narration: String,
    val suggestedCheck: String,
    val quickActions: List<String>
)

object OfflineOracleAndRules {

    val quickRules: List<RuleTopic> = listOf(
        RuleTopic(
            title = "Actions in Combat",
            category = "Combat",
            summary = "On your turn you get 1 Action (Attack, Cast a Spell, Dash, Disengage, Dodge, Help, Hide, Ready, Search, Use an Object), Movement up to your Speed, 1 optional Bonus Action (if granted by a feature/spell), and 1 Reaction per round."
        ),
        RuleTopic(
            title = "Advantage & Disadvantage",
            category = "Core Dice",
            summary = "Roll two d20s. With Advantage, use the higher roll; with Disadvantage, use the lower roll. Multiple sources do not stack, and any mix of both cancels out to a normal single d20 roll."
        ),
        RuleTopic(
            title = "Concentration & Spellcasting",
            category = "Magic",
            summary = "You can maintain Concentration on only one spell at a time. When you take damage, make a Constitution saving throw with DC = max(10, half the damage taken). Casting a Bonus Action spell limits your Action spell that turn to a Cantrip."
        ),
        RuleTopic(
            title = "Death Saving Throws",
            category = "Dying",
            summary = "At 0 HP, roll a flat d20 at the start of each turn: 10+ is a success, 9 or lower is a failure. Three successes stabilize you; three failures mean death. A natural 20 restores 1 HP; a natural 1 counts as 2 failures."
        ),
        RuleTopic(
            title = "Short Rest vs. Long Rest",
            category = "Recovery",
            summary = "Short Rest (1+ hour): spend Hit Dice + CON mod to heal and recharge short-rest features (Action Surge, Ki, Pact Magic, Wild Shape). Long Rest (8 hours): regain all HP, up to half your max Hit Dice, and all spell slots."
        ),
        RuleTopic(
            title = "Cover & Opportunity Attacks",
            category = "Positioning",
            summary = "Half Cover grants +2 AC and DEX saves; Three-Quarters Cover grants +5 AC and DEX saves. Leaving a hostile creature's melee reach without Disengaging provokes 1 melee Opportunity Attack as a Reaction."
        ),
        RuleTopic(
            title = "Wild Shape (Druid)",
            category = "Class Rules",
            summary = "You assume a beast's physical stats (STR/DEX/CON) and HP while keeping your INT/WIS/CHA, proficiencies, and class features. You cannot cast spells while transformed unless a higher-level Druid feature allows it, though you can keep Concentration."
        )
    )

    private val yesNoAnswers = listOf(
        "No, and a sudden complication arises.",
        "No, the path forward is blocked.",
        "No, but you spot an unexpected clue.",
        "Yes, at a minor cost or noise.",
        "Yes, cleanly as you hoped.",
        "Yes, and you gain an unexpected advantage!"
    )

    private val sceneTwists = listOf(
        "Lanternlight flickers across carved stone runes as a distant lock clicks shut.",
        "Footsteps echo from an adjoining corridor—two guards arguing over a torn map.",
        "A cold draft carries sulfur and the low rattle of chains from below.",
        "An injured scout steps from the shadows, clutching a silver sigil.",
        "Moss hides a pressure plate linked to ancient brass gears in the wall.",
        "A hooded figure watches quietly from the balcony before slipping away."
    )

    private val suggestedChecks = listOf(
        "Perception DC 12",
        "Investigation DC 13",
        "Stealth DC 13",
        "Persuasion DC 12",
        "Athletics DC 14",
        "Arcana DC 13",
        "Insight DC 12",
        "Survival DC 13"
    )

    private val actionSets = listOf(
        listOf("Inspect the surroundings", "Move quietly forward", "Draw weapon and prepare"),
        listOf("Question the nearest figure", "Search for hidden doors", "Check for traps"),
        listOf("Create a distraction", "Take cover and observe", "Use a skill or spell")
    )

    fun rollOracleTurn(playerAction: String, rollSummary: String): OraclePromptResult {
        val yesNo = yesNoAnswers[Random.nextInt(yesNoAnswers.size)]
        val twist = sceneTwists[Random.nextInt(sceneTwists.size)]
        val check = suggestedChecks[Random.nextInt(suggestedChecks.size)]
        val actions = actionSets[Random.nextInt(actionSets.size)]
        val prefix = if (rollSummary.isNotBlank()) "Outcome ($rollSummary): " else "Oracle Result: "
        return OraclePromptResult(
            narration = "$prefix$yesNo\n\nScene Prompt: $twist",
            suggestedCheck = check,
            quickActions = actions
        )
    }
}
