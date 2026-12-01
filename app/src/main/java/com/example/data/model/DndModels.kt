package com.example.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import java.util.UUID

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

enum class HomebrewType(val label: String) {
    ITEM("Magic Item"),
    SPELL("Spell"),
    SUBCLASS("Subclass"),
    MONSTER("Monster");

    companion object {
        fun fromRaw(raw: String): HomebrewType =
            entries.firstOrNull { it.name == raw } ?: ITEM
    }
}

enum class CampaignMode(val label: String) {
    SOLO("Solo Quest Journal"),
    DM("DM Campaign Log");

    companion object {
        fun fromRaw(raw: String): CampaignMode =
            entries.firstOrNull { it.name == raw } ?: SOLO
    }
}

enum class QuestStatus {
    ACTIVE,
    COMPLETED;

    companion object {
        fun fromRaw(raw: String): QuestStatus =
            entries.firstOrNull { it.name == raw } ?: ACTIVE
    }
}

enum class MessageSender {
    PLAYER,
    DM,
    ROLL;

    companion object {
        fun fromRaw(raw: String): MessageSender =
            entries.firstOrNull { it.name == raw } ?: DM
    }
}

@Entity(tableName = "characters")
data class CharacterSheet(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val race: String = "Human",
    val charClass: String = "Fighter",
    val subclass: String = "",
    val level: Int = 1,
    val background: String = "Adventurer",
    val alignment: String = "Neutral Good",
    val fightingStyles: List<String> = emptyList(),
    val strength: Int = 15,
    val dexterity: Int = 14,
    val constitution: Int = 13,
    val intelligence: Int = 10,
    val wisdom: Int = 12,
    val charisma: Int = 8,
    val maxHp: Int = 12,
    val currentHp: Int = 12,
    val tempHp: Int = 0,
    val armorClass: Int = 16,
    val speed: Int = 30,
    val proficiencyBonus: Int = 2,
    val inspired: Boolean = false,
    val deathSaveSuccesses: Int = 0,
    val deathSaveFailures: Int = 0,
    val skillProficiencies: List<String> = emptyList(),
    val savingThrowProficiencies: List<String> = emptyList(),
    val cantrips: List<String> = emptyList(),
    val preparedSpells: List<String> = emptyList(),
    val spellSlotsMax: Int = 0,
    val spellSlotsUsed: Int = 0,
    val wildShapesMax: Int = 0,
    val wildShapesUsed: Int = 0,
    val goldPieces: Int = 15,
    val equipment: List<String> = emptyList(),
    val features: List<String> = emptyList(),
    val notes: String = "",
    val portraitFileName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
) {
    fun abilityScore(ability: String): Int = when (ability.uppercase()) {
        "STR", "STRENGTH" -> strength
        "DEX", "DEXTERITY" -> dexterity
        "CON", "CONSTITUTION" -> constitution
        "INT", "INTELLIGENCE" -> intelligence
        "WIS", "WISDOM" -> wisdom
        "CHA", "CHARISMA" -> charisma
        else -> 10
    }

    fun abilityModifier(score: Int): Int = kotlin.math.floor((score - 10) / 2.0).toInt()

    fun modifierFor(ability: String): Int = abilityModifier(abilityScore(ability))

    fun formatMod(mod: Int): String = if (mod >= 0) "+$mod" else "$mod"
}

@Entity(tableName = "homebrew")
data class HomebrewEntry(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val entryType: String = HomebrewType.ITEM.name,
    val name: String = "",
    val category: String = "",
    val rarityOrLevel: String = "Uncommon",
    val attunementRequired: Boolean = false,
    val tags: List<String> = emptyList(),
    val summary: String = "",
    val mechanics: String = "",
    val damageOrBonus: String = "",
    val artFileName: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "campaigns")
data class Campaign(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val title: String = "",
    val mode: String = CampaignMode.SOLO.name,
    val setting: String = "",
    val characterId: String = "",
    val characterName: String = "",
    val summary: String = "",
    val turnCount: Int = 0,
    val questStatus: String = QuestStatus.ACTIVE.name,
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "campaign_messages",
    foreignKeys = [
        ForeignKey(
            entity = Campaign::class,
            parentColumns = ["id"],
            childColumns = ["campaignId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("campaignId")]
)
data class CampaignMessage(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val campaignId: String = "",
    val sender: String = MessageSender.DM.name,
    val content: String = "",
    val suggestedCheck: String = "",
    val rollSummary: String = "",
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)

data class Combatant(
    val name: String = "",
    val initiative: Int = 10,
    val hp: Int = 10,
    val maxHp: Int = 10,
    val ac: Int = 12,
    val playerControlled: Boolean = false,
    val condition: String = "None"
)

@Entity(tableName = "encounters")
data class Encounter(
    @PrimaryKey val id: String = UUID.randomUUID().toString(),
    val name: String = "",
    val round: Int = 1,
    val activeIndex: Int = 0,
    val combatants: List<Combatant> = emptyList(),
    val createdAt: Long = System.currentTimeMillis(),
    val updatedAt: Long = System.currentTimeMillis()
)
