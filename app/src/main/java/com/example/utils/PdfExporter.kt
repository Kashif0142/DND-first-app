package com.example.utils

import android.content.Context
import android.content.Intent
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.data.model.CharacterSheet
import com.example.data.srd.SrdCatalog
import java.io.File
import java.io.FileOutputStream

object PdfExporter {

    fun exportCharacterSheetPdf(context: Context, sheet: CharacterSheet): Result<File> {
        return try {
            val doc = PdfDocument()
            val pageInfo = PdfDocument.PageInfo.Builder(612, 792, 1).create() // US Letter 72dpi
            val page = doc.startPage(pageInfo)
            val canvas: Canvas = page.canvas

            val bgPaint = Paint().apply { color = Color.rgb(252, 249, 242) }
            canvas.drawRect(0f, 0f, 612f, 792f, bgPaint)

            val borderPaint = Paint().apply {
                color = Color.rgb(72, 54, 96)
                style = Paint.Style.STROKE
                strokeWidth = 1.5f
            }
            val headerBgPaint = Paint().apply {
                color = Color.rgb(34, 28, 50)
                style = Paint.Style.FILL
            }
            val titlePaint = Paint().apply {
                color = Color.rgb(230, 186, 92)
                textSize = 20f
                typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            }
            val subtitlePaint = Paint().apply {
                color = Color.rgb(243, 237, 224)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val sectionPaint = Paint().apply {
                color = Color.rgb(72, 54, 96)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }
            val bodyPaint = Paint().apply {
                color = Color.rgb(30, 25, 38)
                textSize = 10f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.NORMAL)
            }
            val boldBodyPaint = Paint().apply {
                color = Color.rgb(30, 25, 38)
                textSize = 11f
                typeface = Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD)
            }

            // Header Banner
            canvas.drawRoundRect(RectF(24f, 24f, 588f, 88f), 8f, 8f, headerBgPaint)
            canvas.drawText(sheet.name.ifBlank { "Unnamed Hero" }, 38f, 52f, titlePaint)
            val sub = "Level ${sheet.level} ${sheet.race} ${sheet.charClass}" +
                (if (sheet.subclass.isNotBlank()) " (${sheet.subclass})" else "") +
                "  •  ${sheet.background}  •  ${sheet.alignment}"
            canvas.drawText(sub, 38f, 72f, subtitlePaint)

            // Left Column: Ability Scores
            val abilities = listOf(
                "STR" to sheet.strength,
                "DEX" to sheet.dexterity,
                "CON" to sheet.constitution,
                "INT" to sheet.intelligence,
                "WIS" to sheet.wisdom,
                "CHA" to sheet.charisma
            )
            var y = 106f
            abilities.forEach { (abbr, score) ->
                val mod = sheet.formatMod(sheet.abilityModifier(score))
                canvas.drawRoundRect(RectF(24f, y, 108f, y + 66f), 6f, 6f, borderPaint)
                canvas.drawText(abbr, 54f, y + 18f, sectionPaint)
                canvas.drawText(mod, 52f, y + 40f, titlePaint.apply { color = Color.rgb(30, 25, 38); textSize = 16f })
                canvas.drawText("Score: $score", 42f, y + 58f, bodyPaint)
                y += 74f
            }

            // Middle Column: Combat Vitals + Saving Throws & Skills
            canvas.drawRoundRect(RectF(122f, 106f, 360f, 196f), 6f, 6f, borderPaint)
            canvas.drawText("COMBAT VITALS", 132f, 122f, sectionPaint)
            canvas.drawText("AC: ${sheet.armorClass}    Init: ${sheet.formatMod(sheet.modifierFor("DEX"))}    Speed: ${sheet.speed} ft.", 132f, 142f, boldBodyPaint)
            canvas.drawText("HP: ${sheet.currentHp} / ${sheet.maxHp} (Temp: ${sheet.tempHp})   Prof: +${sheet.proficiencyBonus}", 132f, 160f, bodyPaint)
            canvas.drawText("Death Saves: [S: ${sheet.deathSaveSuccesses}/3]  [F: ${sheet.deathSaveFailures}/3]  Gold: ${sheet.goldPieces} gp", 132f, 178f, bodyPaint)

            // Skills Box (fillable checkboxes)
            canvas.drawRoundRect(RectF(122f, 208f, 360f, 548f), 6f, 6f, borderPaint)
            canvas.drawText("SAVING THROWS & SKILLS", 132f, 224f, sectionPaint)
            var skillY = 242f
            SrdCatalog.skills.forEach { (skill, abil) ->
                val prof = sheet.skillProficiencies.contains(skill)
                val total = sheet.modifierFor(abil) + if (prof) sheet.proficiencyBonus else 0
                val marker = if (prof) "[●]" else "[  ]"
                canvas.drawText("$marker ${sheet.formatMod(total)}  $skill ($abil)", 132f, skillY, bodyPaint)
                skillY += 16.5f
            }

            // Right Column: Fighting Styles, Features, Spells, Gear
            canvas.drawRoundRect(RectF(372f, 106f, 588f, 330f), 6f, 6f, borderPaint)
            canvas.drawText("FEATURES & FIGHTING STYLES", 382f, 122f, sectionPaint)
            var featY = 140f
            val combinedFeatures = (sheet.fightingStyles.map { "Style: $it" } + sheet.features).take(10)
            combinedFeatures.forEach { feat ->
                canvas.drawText("• ${feat.take(36)}", 382f, featY, bodyPaint)
                featY += 16f
            }

            canvas.drawRoundRect(RectF(372f, 342f, 588f, 548f), 6f, 6f, borderPaint)
            canvas.drawText("SPELLS & CANTRIPS (Slots: ${sheet.spellSlotsUsed}/${sheet.spellSlotsMax})", 382f, 358f, sectionPaint)
            var spY = 376f
            (sheet.cantrips.map { "0: $it" } + sheet.preparedSpells.map { "• $it" }).take(10).forEach { sp ->
                canvas.drawText(sp.take(36), 382f, spY, bodyPaint)
                spY += 16f
            }

            // Bottom Fillable Notes & Equipment Box
            canvas.drawRoundRect(RectF(24f, 560f, 588f, 764f), 6f, 6f, borderPaint)
            canvas.drawText("EQUIPMENT & SESSION NOTES (Fillable / Printable Table Space)", 34f, 578f, sectionPaint)
            canvas.drawText("Gear: ${sheet.equipment.joinToString(", ").take(88)}", 34f, 598f, bodyPaint)
            val noteLines = sheet.notes.chunked(92).take(5)
            var noteY = 620f
            noteLines.forEach { line ->
                canvas.drawText(line, 34f, noteY, bodyPaint)
                noteY += 16f
            }
            // Draw blank ruled lines for handwritten / fillable table notes
            val linePaint = Paint().apply { color = Color.rgb(205, 196, 180); strokeWidth = 0.8f }
            var ruleY = maxOf(noteY + 8f, 680f)
            while (ruleY < 754f) {
                canvas.drawLine(34f, ruleY, 578f, ruleY, linePaint)
                ruleY += 20f
            }

            doc.finishPage(page)

            val exportDir = File(context.filesDir, "exports").apply { mkdirs() }
            val safeName = sheet.name.replace(Regex("[^a-zA-Z0-9_-]"), "_").ifBlank { "character" }
            val outFile = File(exportDir, "${safeName}_sheet.pdf")
            FileOutputStream(outFile).use { stream ->
                doc.writeTo(stream)
            }
            doc.close()
            Result.success(outFile)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun sharePdfFile(context: Context, pdfFile: File) {
        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            pdfFile
        )
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, "Loreforge 5e Character Sheet")
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, "Export Character Sheet PDF")
        chooser.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        context.startActivity(chooser)
    }
}
