package com.example.data.ai

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.util.Log
import com.example.data.model.CharacterSheet
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.ImagePart
import com.google.firebase.ai.type.ResponseModality
import com.google.firebase.ai.type.Schema
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeout
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

private const val TAG = "LoreforgeAiRepo"

data class SoloDmTurnResponse(
    val narration: String,
    val suggestedCheck: String,
    val quickActions: List<String>,
    val summaryUpdate: String
)

class LoreforgeAiRepository(private val appContext: Context) {

    private val dmTurnSchema = Schema.obj(
        properties = mapOf(
            "narration" to Schema.string(description = "Atmospheric 2-4 sentence D&D 5e Dungeon Master scene narration."),
            "suggestedCheck" to Schema.string(description = "Optional skill check prompt like 'Perception DC 13' or 'Stealth DC 12', or empty string if none needed."),
            "quickActions" to Schema.array(
                items = Schema.string(),
                description = "2 to 3 concise tactical or roleplay actions the player can tap next."
            ),
            "summaryUpdate" to Schema.string(description = "One-sentence updated campaign summary.")
        )
    )

    private val dmModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            generationConfig = generationConfig {
                responseMimeType = "application/json"
                responseSchema = dmTurnSchema
            },
            systemInstruction = content {
                text(
                    "You are an expert, welcoming D&D 5e Dungeon Master running an interactive solo adventure. " +
                        "Respond directly to the player's action or dice roll with vivid sensory details, fair 5e rules, " +
                        "and clear next choices. Keep narration concise (2-4 sentences) and mobile-friendly."
                )
            }
        )
    }

    private val rulesOracleModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-3.8-flash",
            systemInstruction = content {
                text(
                    "You are a fast, accurate D&D 5e Rules & Homebrew Assistant. Give crisp, table-ready rulings " +
                        "and creative DM tips in 3-5 bullet points or short paragraphs."
                )
            }
        )
    }

    private val imageModel by lazy {
        Firebase.ai.generativeModel(
            modelName = "gemini-nano-banana-2.1",
            generationConfig = generationConfig {
                responseModalities = listOf(ResponseModality.IMAGE)
            }
        )
    }

    suspend fun runSoloDmTurn(
        questTitle: String,
        setting: String,
        hero: CharacterSheet?,
        recentHistory: List<String>,
        playerInput: String
    ): Result<SoloDmTurnResponse> {
        return try {
            val heroContext = if (hero != null) {
                "Hero: ${hero.name}, Level ${hero.level} ${hero.race} ${hero.charClass} (${hero.subclass.ifBlank { "Core" }}), " +
                    "HP ${hero.currentHp}/${hero.maxHp}, AC ${hero.armorClass}, " +
                    "STR ${hero.strength}, DEX ${hero.dexterity}, CON ${hero.constitution}, " +
                    "INT ${hero.intelligence}, WIS ${hero.wisdom}, CHA ${hero.charisma}, " +
                    "Skills: ${hero.skillProficiencies.joinToString(", ")}"
            } else {
                "Hero: Adventurer (Level 1)"
            }

            val prompt = buildString {
                appendLine("Campaign: $questTitle")
                appendLine("Setting: $setting")
                appendLine(heroContext)
                if (recentHistory.isNotEmpty()) {
                    appendLine("Recent Events:")
                    recentHistory.takeLast(6).forEach { appendLine("- $it") }
                }
                appendLine("Player Action / Roll: $playerInput")
            }

            val response = withTimeout(60_000L) {
                dmModel.generateContent(prompt)
            }
            val jsonText = response.text ?: throw IllegalStateException("DM returned an empty response.")
            val json = JSONObject(jsonText)
            val actionsArr = json.optJSONArray("quickActions")
            val actions = if (actionsArr != null) {
                (0 until actionsArr.length()).map { actionsArr.getString(it) }.filter { it.isNotBlank() }.take(3)
            } else {
                listOf("Inspect the surroundings", "Speak cautiously", "Prepare weapon")
            }

            Result.success(
                SoloDmTurnResponse(
                    narration = json.optString("narration", "The shadows shift ahead of you."),
                    suggestedCheck = json.optString("suggestedCheck", ""),
                    quickActions = actions,
                    summaryUpdate = json.optString("summaryUpdate", setting)
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Solo DM turn failed", e)
            Result.failure(e)
        }
    }

    suspend fun askRulesOracle(question: String): Result<String> {
        return try {
            val response = withTimeout(45_000L) {
                rulesOracleModel.generateContent(question)
            }
            val text = response.text
            if (text.isNullOrBlank()) {
                Result.failure(IllegalStateException("Oracle returned no text."))
            } else {
                Result.success(text)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Rules oracle failed", e)
            Result.failure(e)
        }
    }

    suspend fun generateArtImage(prompt: String, stylePreset: String): Result<Pair<Bitmap, String>> {
        return try {
            val fullPrompt = "Fantasy tabletop RPG artwork ($stylePreset): $prompt. Rich lighting, crisp detail, no text overlays."
            val response = withTimeout(60_000L) {
                imageModel.generateContent(fullPrompt)
            }
            val bitmap = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()?.image
                ?: throw IllegalStateException("No image was returned by gemini-nano-banana-2.1.")

            val fileName = saveBitmapToArtDir(bitmap)
            Result.success(bitmap to fileName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Image generation failed", e)
            Result.failure(e)
        }
    }

    suspend fun editArtImage(inputBitmap: Bitmap, editInstruction: String): Result<Pair<Bitmap, String>> {
        return try {
            val scaledBitmap = scaleBitmapForInlineLimit(inputBitmap)
            val response = withTimeout(60_000L) {
                imageModel.generateContent(
                    content {
                        image(scaledBitmap)
                        text(editInstruction)
                    }
                )
            }
            val bitmap = response.candidates.firstOrNull()
                ?.content?.parts?.filterIsInstance<ImagePart>()
                ?.firstOrNull()?.image
                ?: throw IllegalStateException("No edited image was returned by gemini-nano-banana-2.1.")

            val fileName = saveBitmapToArtDir(bitmap)
            Result.success(bitmap to fileName)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.e(TAG, "Image editing failed", e)
            Result.failure(e)
        }
    }

    private suspend fun saveBitmapToArtDir(bitmap: Bitmap): String = withContext(Dispatchers.IO) {
        val artDir = File(appContext.filesDir, "art").apply { mkdirs() }
        val fileName = "art_${System.currentTimeMillis()}.png"
        val outFile = File(artDir, fileName)
        FileOutputStream(outFile).use { stream ->
            bitmap.compress(Bitmap.CompressFormat.PNG, 95, stream)
        }
        fileName
    }

    fun loadArtFile(fileName: String): Bitmap? {
        if (fileName.isBlank()) return null
        val file = File(File(appContext.filesDir, "art"), fileName)
        if (!file.exists()) return null
        return BitmapFactory.decodeFile(file.absolutePath)
    }

    fun listSavedArtFiles(): List<String> {
        val artDir = File(appContext.filesDir, "art")
        if (!artDir.exists()) return emptyList()
        return artDir.listFiles()
            ?.filter { it.isFile && it.name.endsWith(".png") }
            ?.sortedByDescending { it.lastModified() }
            ?.map { it.name }
            ?: emptyList()
    }

    private fun scaleBitmapForInlineLimit(src: Bitmap): Bitmap {
        val maxDim = 1024
        if (src.width <= maxDim && src.height <= maxDim) return src
        val ratio = minOf(maxDim.toFloat() / src.width, maxDim.toFloat() / src.height)
        return Bitmap.createScaledBitmap(
            src,
            (src.width * ratio).toInt().coerceAtLeast(1),
            (src.height * ratio).toInt().coerceAtLeast(1),
            true
        )
    }
}
