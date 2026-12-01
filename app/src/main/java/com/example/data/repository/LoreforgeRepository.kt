package com.example.data.repository

import android.content.Context
import com.example.R
import com.example.data.firebase.OperationType
import com.example.data.firebase.handleFirestoreError
import com.example.data.model.Campaign
import com.example.data.model.CampaignMessage
import com.example.data.model.CharacterSheet
import com.example.data.model.Combatant
import com.example.data.model.Encounter
import com.example.data.model.HomebrewEntry
import com.example.data.model.MessageSender
import com.example.data.model.QuestStatus
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.Query
import com.google.firebase.firestore.snapshots
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.emitAll
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await

class LoreforgeRepository(
    private val db: FirebaseFirestore,
    private val auth: FirebaseAuth = com.google.firebase.Firebase.auth
) {
    constructor(context: Context) : this(
        FirebaseFirestore.getInstance(
            context.applicationContext.getString(R.string.firestore_database_id)
        )
    )

    private fun requireUserId(expectedUserId: String): String {
        val uid = auth.currentUser?.uid
            ?: throw IllegalStateException("User must be signed in with Google before accessing Firestore.")
        check(uid == expectedUserId) { "Signed-in user changed; refusing cross-user access." }
        return uid
    }

    // --- CHARACTERS ---

    fun observeCharacters(userId: String): Flow<List<CharacterSheet>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/characters"
        emitAll(
            db.collection("users").document(uid).collection("characters")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CharacterSheet::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createCharacter(userId: String, sheet: CharacterSheet): Result<String> {
        var docPath = "users/$userId/characters"
        return try {
            val uid = requireUserId(userId)
            require(sheet.name.isNotBlank()) { "Character name cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("characters").document()
            docPath = docRef.path
            docRef.set(sheet.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateCharacterFields(
        userId: String,
        characterId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID must not be blank." }
            val payload = updates.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).collection("characters")
                .document(characterId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCharacter(userId: String, characterId: String): Result<Unit> {
        val docPath = "users/$userId/characters/$characterId"
        return try {
            val uid = requireUserId(userId)
            require(characterId.isNotBlank()) { "Character ID must not be blank." }
            db.collection("users").document(uid).collection("characters")
                .document(characterId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- HOMEBREW FORGE ---

    fun observeHomebrew(userId: String): Flow<List<HomebrewEntry>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/homebrew"
        emitAll(
            db.collection("users").document(uid).collection("homebrew")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        HomebrewEntry::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createHomebrew(userId: String, entry: HomebrewEntry): Result<String> {
        var docPath = "users/$userId/homebrew"
        return try {
            val uid = requireUserId(userId)
            require(entry.name.isNotBlank()) { "Homebrew name cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("homebrew").document()
            docPath = docRef.path
            docRef.set(entry.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateHomebrewFields(
        userId: String,
        entryId: String,
        updates: Map<String, Any>
    ): Result<Unit> {
        val docPath = "users/$userId/homebrew/$entryId"
        return try {
            val uid = requireUserId(userId)
            require(entryId.isNotBlank()) { "Homebrew ID must not be blank." }
            val payload = updates.toMutableMap().apply {
                remove("id")
                remove("userId")
                remove("createdAt")
                put("updatedAt", FieldValue.serverTimestamp())
            }
            db.collection("users").document(uid).collection("homebrew")
                .document(entryId)
                .update(payload)
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteHomebrew(userId: String, entryId: String): Result<Unit> {
        val docPath = "users/$userId/homebrew/$entryId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("homebrew")
                .document(entryId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- SOLO & DM CAMPAIGNS ---

    fun observeCampaigns(userId: String): Flow<List<Campaign>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/campaigns"
        emitAll(
            db.collection("users").document(uid).collection("campaigns")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        Campaign::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    fun observeCampaignMessages(userId: String, campaignId: String): Flow<List<CampaignMessage>> = flow {
        val uid = requireUserId(userId)
        require(campaignId.isNotBlank()) { "Campaign ID must not be blank." }
        val path = "users/$uid/campaigns/$campaignId/messages"
        emitAll(
            db.collection("users").document(uid).collection("campaigns")
                .document(campaignId).collection("messages")
                .orderBy("createdAt", Query.Direction.ASCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.toObjects(
                        CampaignMessage::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
                    )
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createCampaignWithOpening(
        userId: String,
        campaign: Campaign,
        openingMessage: CampaignMessage
    ): Result<String> {
        var docPath = "users/$userId/campaigns"
        return try {
            val uid = requireUserId(userId)
            require(campaign.title.isNotBlank()) { "Campaign title cannot be empty." }
            val campRef = db.collection("users").document(uid).collection("campaigns").document()
            docPath = campRef.path
            val msgRef = campRef.collection("messages").document()
            val batch = db.batch()
            batch.set(campRef, campaign.copy(turnCount = 1, questStatus = QuestStatus.ACTIVE.name).toCreateMap(uid))
            batch.set(
                msgRef,
                openingMessage.copy(campaignId = campRef.id, sender = MessageSender.DM.name).toCreateMap(uid)
            )
            batch.commit().await()
            Result.success(campRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun appendCampaignTurn(
        userId: String,
        campaignId: String,
        message: CampaignMessage,
        newTurnCount: Int? = null,
        updatedSummary: String? = null
    ): Result<Unit> {
        val docPath = "users/$userId/campaigns/$campaignId/messages"
        return try {
            val uid = requireUserId(userId)
            require(campaignId.isNotBlank()) { "Campaign ID must not be blank." }
            val campRef = db.collection("users").document(uid).collection("campaigns").document(campaignId)
            val msgRef = campRef.collection("messages").document()
            val batch = db.batch()
            batch.set(msgRef, message.copy(campaignId = campaignId).toCreateMap(uid))
            if (newTurnCount != null || updatedSummary != null) {
                val campUpdates = mutableMapOf<String, Any>("updatedAt" to FieldValue.serverTimestamp())
                if (newTurnCount != null) campUpdates["turnCount"] = newTurnCount.coerceIn(0, 10000)
                if (updatedSummary != null) campUpdates["summary"] = updatedSummary.take(1000)
                batch.update(campRef, campUpdates)
            }
            batch.commit().await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.WRITE, docPath)
            Result.failure(e)
        }
    }

    suspend fun completeCampaign(userId: String, campaignId: String, finalSummary: String): Result<Unit> {
        val docPath = "users/$userId/campaigns/$campaignId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("campaigns")
                .document(campaignId)
                .update(
                    mapOf(
                        "questStatus" to QuestStatus.COMPLETED.name,
                        "summary" to finalSummary.take(1000),
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteCampaign(userId: String, campaignId: String): Result<Unit> {
        val docPath = "users/$userId/campaigns/$campaignId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("campaigns")
                .document(campaignId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    // --- DM ENCOUNTERS ---

    fun observeEncounters(userId: String): Flow<List<Encounter>> = flow {
        val uid = requireUserId(userId)
        val path = "users/$uid/encounters"
        emitAll(
            db.collection("users").document(uid).collection("encounters")
                .orderBy("updatedAt", Query.Direction.DESCENDING)
                .snapshots()
                .map { snapshot ->
                    snapshot.documents.map { doc ->
                        val rawCombatants = (doc.get("combatants") as? List<*>)
                            ?.mapNotNull { item ->
                                @Suppress("UNCHECKED_CAST")
                                (item as? Map<String, Any?>)?.let { Combatant.fromRawMap(it) }
                            } ?: emptyList()
                        Encounter(
                            id = doc.id,
                            userId = doc.getString("userId") ?: "",
                            name = doc.getString("name") ?: "Encounter",
                            round = (doc.getLong("round") ?: 1L).toInt(),
                            activeIndex = (doc.getLong("activeIndex") ?: 0L).toInt(),
                            combatants = rawCombatants,
                            createdAt = doc.getTimestamp("createdAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE),
                            updatedAt = doc.getTimestamp("updatedAt", DocumentSnapshot.ServerTimestampBehavior.ESTIMATE)
                        )
                    }
                }
                .catch { error ->
                    logStreamErrorIfActive(error, OperationType.LIST, path, uid)
                    throw error
                }
        )
    }

    suspend fun createEncounter(userId: String, encounter: Encounter): Result<String> {
        var docPath = "users/$userId/encounters"
        return try {
            val uid = requireUserId(userId)
            require(encounter.name.isNotBlank()) { "Encounter name cannot be empty." }
            val docRef = db.collection("users").document(uid).collection("encounters").document()
            docPath = docRef.path
            docRef.set(encounter.toCreateMap(uid)).await()
            Result.success(docRef.id)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.CREATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun updateEncounter(userId: String, encounter: Encounter): Result<Unit> {
        val docPath = "users/$userId/encounters/${encounter.id}"
        return try {
            val uid = requireUserId(userId)
            require(encounter.id.isNotBlank()) { "Encounter ID must not be blank." }
            db.collection("users").document(uid).collection("encounters")
                .document(encounter.id)
                .update(
                    mapOf(
                        "name" to encounter.name.trim().take(80),
                        "round" to encounter.round.coerceIn(1, 999),
                        "activeIndex" to encounter.activeIndex.coerceIn(0, 49),
                        "combatants" to encounter.combatants.take(30).map { it.toMap() },
                        "updatedAt" to FieldValue.serverTimestamp()
                    )
                )
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.UPDATE, docPath)
            Result.failure(e)
        }
    }

    suspend fun deleteEncounter(userId: String, encounterId: String): Result<Unit> {
        val docPath = "users/$userId/encounters/$encounterId"
        return try {
            val uid = requireUserId(userId)
            db.collection("users").document(uid).collection("encounters")
                .document(encounterId)
                .delete()
                .await()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            handleFirestoreError(e, OperationType.DELETE, docPath)
            Result.failure(e)
        }
    }

    private fun logStreamErrorIfActive(
        error: Throwable,
        operationType: OperationType,
        path: String,
        uid: String
    ) {
        val firestoreError = generateSequence(error) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
        if (firestoreError == null && error is CancellationException) throw error
        val exceptionToLog = firestoreError ?: (error as? Exception)
        if (exceptionToLog != null && auth.currentUser?.uid == uid) {
            handleFirestoreError(exceptionToLog, operationType, path)
        }
    }
}
