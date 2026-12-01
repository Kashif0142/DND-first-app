package com.example.data.repository

import android.content.Context
import com.example.data.local.LoreforgeDao
import com.example.data.local.LoreforgeDatabase
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CharacterSheet
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry
import com.example.data.model.MessageSender
import com.example.data.model.QuestStatus
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import java.util.UUID

class LoreforgeRepository(
    private val dao: LoreforgeDao
) {
    constructor(context: Context) : this(
        LoreforgeDatabase.getInstance(context).loreforgeDao()
    )

    // --- CHARACTERS ---

    fun observeCharacters(): Flow<List<CharacterSheet>> = dao.observeCharacters()

    suspend fun createCharacter(sheet: CharacterSheet): Result<String> {
        return try {
            require(sheet.name.isNotBlank()) { "Character name cannot be empty." }
            val now = System.currentTimeMillis()
            val id = sheet.id.ifBlank { UUID.randomUUID().toString() }
            val normalized = sheet.copy(
                id = id,
                name = sheet.name.trim().take(80),
                race = sheet.race.trim().take(50),
                charClass = sheet.charClass.trim().take(50),
                subclass = sheet.subclass.trim().take(80),
                level = sheet.level.coerceIn(1, 20),
                proficiencyBonus = ((sheet.level.coerceIn(1, 20) - 1) / 4 + 2),
                maxHp = sheet.maxHp.coerceIn(1, 999),
                currentHp = sheet.currentHp.coerceIn(0, 999),
                tempHp = sheet.tempHp.coerceIn(0, 999),
                armorClass = sheet.armorClass.coerceIn(1, 40),
                createdAt = now,
                updatedAt = now
            )
            dao.upsertCharacter(normalized)
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateCharacterFields(
        characterId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        return try {
            require(characterId.isNotBlank()) { "Character ID must not be blank." }
            val current = dao.getCharacterById(characterId)
                ?: return Result.failure(IllegalStateException("Character not found."))
            val updated = applyCharacterUpdates(current, updates)
            dao.upsertCharacter(updated)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCharacter(characterId: String): Result<Unit> {
        return try {
            require(characterId.isNotBlank()) { "Character ID must not be blank." }
            dao.deleteCharacterById(characterId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    @Suppress("UNCHECKED_CAST")
    private fun applyCharacterUpdates(
        sheet: CharacterSheet,
        updates: Map<String, Any>
    ): CharacterSheet {
        var next = sheet
        updates.forEach { (key, value) ->
            next = when (key) {
                "name" -> next.copy(name = (value as? String)?.trim()?.take(80) ?: next.name)
                "race" -> next.copy(race = (value as? String)?.trim()?.take(50) ?: next.race)
                "charClass" -> next.copy(charClass = (value as? String)?.trim()?.take(50) ?: next.charClass)
                "subclass" -> next.copy(subclass = (value as? String)?.trim()?.take(80) ?: next.subclass)
                "level" -> next.copy(level = (value as? Number)?.toInt()?.coerceIn(1, 20) ?: next.level)
                "background" -> next.copy(background = (value as? String)?.trim()?.take(60) ?: next.background)
                "alignment" -> next.copy(alignment = (value as? String)?.trim()?.take(40) ?: next.alignment)
                "fightingStyles" -> next.copy(fightingStyles = (value as? List<String>)?.take(10) ?: next.fightingStyles)
                "strength" -> next.copy(strength = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.strength)
                "dexterity" -> next.copy(dexterity = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.dexterity)
                "constitution" -> next.copy(constitution = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.constitution)
                "intelligence" -> next.copy(intelligence = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.intelligence)
                "wisdom" -> next.copy(wisdom = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.wisdom)
                "charisma" -> next.copy(charisma = (value as? Number)?.toInt()?.coerceIn(1, 30) ?: next.charisma)
                "maxHp" -> next.copy(maxHp = (value as? Number)?.toInt()?.coerceIn(1, 999) ?: next.maxHp)
                "currentHp" -> next.copy(currentHp = (value as? Number)?.toInt()?.coerceIn(0, 999) ?: next.currentHp)
                "tempHp" -> next.copy(tempHp = (value as? Number)?.toInt()?.coerceIn(0, 999) ?: next.tempHp)
                "armorClass" -> next.copy(armorClass = (value as? Number)?.toInt()?.coerceIn(1, 40) ?: next.armorClass)
                "speed" -> next.copy(speed = (value as? Number)?.toInt()?.coerceIn(0, 120) ?: next.speed)
                "proficiencyBonus" -> next.copy(proficiencyBonus = (value as? Number)?.toInt()?.coerceIn(2, 6) ?: next.proficiencyBonus)
                "inspired" -> next.copy(inspired = (value as? Boolean) ?: next.inspired)
                "deathSaveSuccesses" -> next.copy(deathSaveSuccesses = (value as? Number)?.toInt()?.coerceIn(0, 3) ?: next.deathSaveSuccesses)
                "deathSaveFailures" -> next.copy(deathSaveFailures = (value as? Number)?.toInt()?.coerceIn(0, 3) ?: next.deathSaveFailures)
                "skillProficiencies" -> next.copy(skillProficiencies = (value as? List<String>)?.take(20) ?: next.skillProficiencies)
                "savingThrowProficiencies" -> next.copy(savingThrowProficiencies = (value as? List<String>)?.take(6) ?: next.savingThrowProficiencies)
                "cantrips" -> next.copy(cantrips = (value as? List<String>)?.take(15) ?: next.cantrips)
                "preparedSpells" -> next.copy(preparedSpells = (value as? List<String>)?.take(40) ?: next.preparedSpells)
                "spellSlotsMax" -> next.copy(spellSlotsMax = (value as? Number)?.toInt()?.coerceIn(0, 30) ?: next.spellSlotsMax)
                "spellSlotsUsed" -> next.copy(spellSlotsUsed = (value as? Number)?.toInt()?.coerceIn(0, 30) ?: next.spellSlotsUsed)
                "wildShapesMax" -> next.copy(wildShapesMax = (value as? Number)?.toInt()?.coerceIn(0, 10) ?: next.wildShapesMax)
                "wildShapesUsed" -> next.copy(wildShapesUsed = (value as? Number)?.toInt()?.coerceIn(0, 10) ?: next.wildShapesUsed)
                "goldPieces" -> next.copy(goldPieces = (value as? Number)?.toInt()?.coerceIn(0, 9999999) ?: next.goldPieces)
                "equipment" -> next.copy(equipment = (value as? List<String>)?.take(60) ?: next.equipment)
                "features" -> next.copy(features = (value as? List<String>)?.take(50) ?: next.features)
                "notes" -> next.copy(notes = (value as? String)?.take(4000) ?: next.notes)
                "portraitFileName" -> next.copy(portraitFileName = (value as? String)?.take(200) ?: next.portraitFileName)
                else -> next
            }
        }
        return next.copy(updatedAt = System.currentTimeMillis())
    }

    // --- HOMEBREW FORGE ---

    fun observeHomebrew(): Flow<List<HomebrewEntry>> = dao.observeHomebrew()

    suspend fun createHomebrew(entry: HomebrewEntry): Result<String> {
        return try {
            require(entry.name.isNotBlank()) { "Homebrew name cannot be empty." }
            val now = System.currentTimeMillis()
            val id = entry.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertHomebrew(
                entry.copy(
                    id = id,
                    name = entry.name.trim().take(80),
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHomebrew(entryId: String): Result<Unit> {
        return try {
            dao.deleteHomebrewById(entryId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- OFFLINE QUEST JOURNAL ---

    fun observeCampaigns(): Flow<List<Campaign>> = dao.observeCampaigns()

    fun observeCampaignMessages(campaignId: String): Flow<List<CampaignMessage>> =
        dao.observeCampaignMessages(campaignId)

    suspend fun createCampaignWithOpening(
        campaign: Campaign,
        openingMessage: CampaignMessage
    ): Result<String> {
        return try {
            require(campaign.title.isNotBlank()) { "Campaign title cannot be empty." }
            val now = System.currentTimeMillis()
            val campId = campaign.id.ifBlank { UUID.randomUUID().toString() }
            val msgId = openingMessage.id.ifBlank { UUID.randomUUID().toString() }
            dao.createCampaignWithOpening(
                campaign = campaign.copy(
                    id = campId,
                    turnCount = 1,
                    questStatus = QuestStatus.ACTIVE.name,
                    createdAt = now,
                    updatedAt = now
                ),
                openingMessage = openingMessage.copy(
                    id = msgId,
                    campaignId = campId,
                    sender = MessageSender.DM.name,
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(campId)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun appendCampaignTurn(
        campaignId: String,
        message: CampaignMessage,
        newTurnCount: Int? = null,
        updatedSummary: String? = null
    ): Result<Unit> {
        return try {
            require(campaignId.isNotBlank()) { "Campaign ID must not be blank." }
            val now = System.currentTimeMillis()
            val msgId = message.id.ifBlank { UUID.randomUUID().toString() }
            dao.appendCampaignTurn(
                message = message.copy(
                    id = msgId,
                    campaignId = campaignId,
                    createdAt = now,
                    updatedAt = now
                ),
                campaignId = campaignId,
                newTurnCount = newTurnCount,
                updatedSummary = updatedSummary
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun completeCampaign(campaignId: String, finalSummary: String): Result<Unit> {
        return try {
            val current = dao.getCampaignById(campaignId)
                ?: return Result.failure(IllegalStateException("Campaign not found."))
            dao.upsertCampaign(
                current.copy(
                    questStatus = QuestStatus.COMPLETED.name,
                    summary = finalSummary.take(1000),
                    updatedAt = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCampaign(campaignId: String): Result<Unit> {
        return try {
            dao.deleteCampaignById(campaignId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- DM ENCOUNTERS ---

    fun observeEncounters(): Flow<List<Encounter>> = dao.observeEncounters()

    suspend fun createEncounter(encounter: Encounter): Result<String> {
        return try {
            require(encounter.name.isNotBlank()) { "Encounter name cannot be empty." }
            val now = System.currentTimeMillis()
            val id = encounter.id.ifBlank { UUID.randomUUID().toString() }
            dao.upsertEncounter(
                encounter.copy(
                    id = id,
                    name = encounter.name.trim().take(80),
                    createdAt = now,
                    updatedAt = now
                )
            )
            Result.success(id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateEncounter(encounter: Encounter): Result<Unit> {
        return try {
            require(encounter.id.isNotBlank()) { "Encounter ID must not be blank." }
            dao.upsertEncounter(encounter.copy(updatedAt = System.currentTimeMillis()))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteEncounter(encounterId: String): Result<Unit> {
        return try {
            dao.deleteEncounterById(encounterId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
