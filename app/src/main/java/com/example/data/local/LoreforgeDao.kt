package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CharacterSheet
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry
import kotlinx.coroutines.flow.Flow

@Dao
interface LoreforgeDao {

    // --- Characters ---

    @Query("SELECT * FROM characters ORDER BY updatedAt DESC")
    fun observeCharacters(): Flow<List<CharacterSheet>>

    @Query("SELECT * FROM characters WHERE id = :id LIMIT 1")
    suspend fun getCharacterById(id: String): CharacterSheet?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCharacter(sheet: CharacterSheet)

    @Query("DELETE FROM characters WHERE id = :id")
    suspend fun deleteCharacterById(id: String)

    // --- Homebrew ---

    @Query("SELECT * FROM homebrew ORDER BY updatedAt DESC")
    fun observeHomebrew(): Flow<List<HomebrewEntry>>

    @Query("SELECT * FROM homebrew WHERE id = :id LIMIT 1")
    suspend fun getHomebrewById(id: String): HomebrewEntry?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertHomebrew(entry: HomebrewEntry)

    @Query("DELETE FROM homebrew WHERE id = :id")
    suspend fun deleteHomebrewById(id: String)

    // --- Campaigns & Messages ---

    @Query("SELECT * FROM campaigns ORDER BY updatedAt DESC")
    fun observeCampaigns(): Flow<List<Campaign>>

    @Query("SELECT * FROM campaigns WHERE id = :id LIMIT 1")
    suspend fun getCampaignById(id: String): Campaign?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCampaign(campaign: Campaign)

    @Query("DELETE FROM campaigns WHERE id = :id")
    suspend fun deleteCampaignById(id: String)

    @Query("SELECT * FROM campaign_messages WHERE campaignId = :campaignId ORDER BY createdAt ASC")
    fun observeCampaignMessages(campaignId: String): Flow<List<CampaignMessage>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCampaignMessage(message: CampaignMessage)

    @Transaction
    suspend fun createCampaignWithOpening(campaign: Campaign, openingMessage: CampaignMessage) {
        upsertCampaign(campaign)
        insertCampaignMessage(openingMessage)
    }

    @Transaction
    suspend fun appendCampaignTurn(
        message: CampaignMessage,
        campaignId: String,
        newTurnCount: Int?,
        updatedSummary: String?
    ) {
        insertCampaignMessage(message)
        val existing = getCampaignById(campaignId) ?: return
        upsertCampaign(
            existing.copy(
                turnCount = newTurnCount ?: existing.turnCount,
                summary = updatedSummary ?: existing.summary,
                updatedAt = System.currentTimeMillis()
            )
        )
    }

    // --- Encounters ---

    @Query("SELECT * FROM encounters ORDER BY updatedAt DESC")
    fun observeEncounters(): Flow<List<Encounter>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertEncounter(encounter: Encounter)

    @Query("DELETE FROM encounters WHERE id = :id")
    suspend fun deleteEncounterById(id: String)
}
