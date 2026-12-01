package com.example.data.model

import android.graphics.Bitmap
import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentId
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties
import com.google.firebase.firestore.ServerTimestamp

sealed interface UiState<out T> {
    data object Loading : UiState<Nothing>
    data class Success<T>(val data: T) : UiState<T>
    data class Error(val message: String) : UiState<Nothing>
}

sealed interface ImageGenUiState {
    data object Idle : ImageGenUiState
    data object Loading : ImageGenUiState
    data class Success(val bitmap: Bitmap, val savedFileName: String, val promptUsed: String) : ImageGenUiState
    data class Error(val message: String) : ImageGenUiState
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
    SOLO("Solo AI Adventure"),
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

@Keep
@IgnoreExtraProperties
data class CharacterSheet(
    @DocumentId val id: String = "",
    val userId: String = "",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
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

    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "name" to name.trim().take(80),
        "race" to race.trim().take(50),
        "charClass" to charClass.trim().take(50),
        "subclass" to subclass.trim().take(80),
        "level" to level.coerceIn(1, 20),
        "background" to background.trim().take(60),
        "alignment" to alignment.trim().take(40),
        "fightingStyles" to fightingStyles.take(10),
        "strength" to strength.coerceIn(1, 30),
        "dexterity" to dexterity.coerceIn(1, 30),
        "constitution" to constitution.coerceIn(1, 30),
        "intelligence" to intelligence.coerceIn(1, 30),
        "wisdom" to wisdom.coerceIn(1, 30),
        "charisma" to charisma.coerceIn(1, 30),
        "maxHp" to maxHp.coerceIn(1, 999),
        "currentHp" to currentHp.coerceIn(0, 999),
        "tempHp" to tempHp.coerceIn(0, 999),
        "armorClass" to armorClass.coerceIn(1, 40),
        "speed" to speed.coerceIn(0, 120),
        "proficiencyBonus" to ((level.coerceIn(1, 20) - 1) / 4 + 2),
        "inspired" to inspired,
        "deathSaveSuccesses" to deathSaveSuccesses.coerceIn(0, 3),
        "deathSaveFailures" to deathSaveFailures.coerceIn(0, 3),
        "skillProficiencies" to skillProficiencies.take(20),
        "savingThrowProficiencies" to savingThrowProficiencies.take(6),
        "cantrips" to cantrips.take(15),
        "preparedSpells" to preparedSpells.take(40),
        "spellSlotsMax" to spellSlotsMax.coerceIn(0, 30),
        "spellSlotsUsed" to spellSlotsUsed.coerceIn(0, 30),
        "wildShapesMax" to wildShapesMax.coerceIn(0, 10),
        "wildShapesUsed" to wildShapesUsed.coerceIn(0, 10),
        "goldPieces" to goldPieces.coerceIn(0, 9999999),
        "equipment" to equipment.take(60),
        "features" to features.take(50),
        "notes" to notes.take(4000),
        "portraitFileName" to portraitFileName.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class HomebrewEntry(
    @DocumentId val id: String = "",
    val userId: String = "",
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
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "entryType" to HomebrewType.fromRaw(entryType).name,
        "name" to name.trim().take(80),
        "category" to category.trim().take(60),
        "rarityOrLevel" to rarityOrLevel.trim().take(40),
        "attunementRequired" to attunementRequired,
        "tags" to tags.take(12),
        "summary" to summary.trim().take(500),
        "mechanics" to mechanics.trim().take(4000),
        "damageOrBonus" to damageOrBonus.trim().take(120),
        "artFileName" to artFileName.take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Campaign(
    @DocumentId val id: String = "",
    val userId: String = "",
    val title: String = "",
    val mode: String = CampaignMode.SOLO.name,
    val setting: String = "",
    val characterId: String = "",
    val characterName: String = "",
    val summary: String = "",
    val turnCount: Int = 0,
    val questStatus: String = QuestStatus.ACTIVE.name,
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "title" to title.trim().take(100),
        "mode" to CampaignMode.fromRaw(mode).name,
        "setting" to setting.trim().take(200),
        "characterId" to characterId.take(128),
        "characterName" to characterName.trim().take(80),
        "summary" to summary.trim().take(1000),
        "turnCount" to turnCount.coerceIn(0, 10000),
        "questStatus" to QuestStatus.fromRaw(questStatus).name,
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class CampaignMessage(
    @DocumentId val id: String = "",
    val userId: String = "",
    val campaignId: String = "",
    val sender: String = MessageSender.DM.name,
    val content: String = "",
    val suggestedCheck: String = "",
    val rollSummary: String = "",
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "campaignId" to campaignId,
        "sender" to MessageSender.fromRaw(sender).name,
        "content" to content.trim().take(8000),
        "suggestedCheck" to suggestedCheck.trim().take(120),
        "rollSummary" to rollSummary.trim().take(200),
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}

@Keep
@IgnoreExtraProperties
data class Combatant(
    val name: String = "",
    val initiative: Int = 10,
    val hp: Int = 10,
    val maxHp: Int = 10,
    val ac: Int = 12,
    val playerControlled: Boolean = false,
    val condition: String = "None"
) {
    fun toMap(): Map<String, Any> = mapOf(
        "name" to name.trim().take(50),
        "initiative" to initiative.coerceIn(-10, 50),
        "hp" to hp.coerceIn(0, 999),
        "maxHp" to maxHp.coerceIn(1, 999),
        "ac" to ac.coerceIn(1, 40),
        "playerControlled" to playerControlled,
        "condition" to condition.take(40)
    )

    companion object {
        fun fromRawMap(data: Map<String, Any?>): Combatant = Combatant(
            name = data["name"] as? String ?: "Combatant",
            initiative = (data["initiative"] as? Number)?.toInt() ?: 10,
            hp = (data["hp"] as? Number)?.toInt() ?: 10,
            maxHp = (data["maxHp"] as? Number)?.toInt() ?: 10,
            ac = (data["ac"] as? Number)?.toInt() ?: 12,
            playerControlled = data["playerControlled"] as? Boolean ?: false,
            condition = data["condition"] as? String ?: "None"
        )
    }
}

@Keep
@IgnoreExtraProperties
data class Encounter(
    @DocumentId val id: String = "",
    val userId: String = "",
    val name: String = "",
    val round: Int = 1,
    val activeIndex: Int = 0,
    val combatants: List<Combatant> = emptyList(),
    @ServerTimestamp val createdAt: Timestamp? = null,
    @ServerTimestamp val updatedAt: Timestamp? = null
) {
    fun toCreateMap(uid: String): Map<String, Any> = mapOf(
        "userId" to uid,
        "name" to name.trim().take(80),
        "round" to round.coerceIn(1, 999),
        "activeIndex" to activeIndex.coerceIn(0, 49),
        "combatants" to combatants.take(30).map { it.toMap() },
        "createdAt" to FieldValue.serverTimestamp(),
        "updatedAt" to FieldValue.serverTimestamp()
    )
}
