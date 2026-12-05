package com.example.domain.export

import android.content.ContentValues
import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.FileProvider
import com.example.domain.model.NutritionGoal
import com.example.domain.model.UserProfile
import com.example.domain.model.WeeklyWorkoutSchedule
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

object ScheduleExporter {

  fun formatScheduleAsText(profile: UserProfile, schedule: WeeklyWorkoutSchedule): String {
    val analysis = schedule.bodyAnalysis
    return buildString {
      appendLine("======================================")
      appendLine("JADWAL LATIHAN HOME GYM (${schedule.daysPerWeek}x/Minggu)")
      appendLine("======================================")
      appendLine(
        "Profil: TB ${profile.heightCm} cm | BB ${profile.weightKg} kg | Umur ${profile.ageYears} thn"
      )
      appendLine("Level: ${schedule.level.label} | Lokasi: ${schedule.location.label}")
      appendLine("Status TB/BB: ${analysis.status.label} (Ideal: ${analysis.idealWeightMinKg}–${analysis.idealWeightMaxKg} kg)")
      appendLine("Rekomendasi Nutrisi: ${analysis.summaryTitle}")
      appendLine(analysis.nutritionAdvice)
      appendLine()
      appendLine("Aturan Sesi:")
      appendLine("• Pemanasan: 5 menit sebelum latihan")
      appendLine("• Istirahat antar set: ${profile.restTimerSeconds} detik")
      appendLine("• Pendinginan: 5 menit sesudah latihan")
      appendLine("• Jika terasa nyeri/tidak nyaman: hentikan latihan & istirahat")
      appendLine()
      appendLine("--- JADWAL MINGGUAN (SENIN - MINGGU) ---")
      schedule.days.forEach { day ->
        appendLine()
        if (day.isRestDay) {
          appendLine("${day.dayName.uppercase(Locale.getDefault())}: ISTIRAHAT")
          appendLine("  -> ${day.focusDescription}")
        } else {
          appendLine(
            "${day.dayName.uppercase(Locale.getDefault())}: ${day.focusTitle} (~${day.estimatedMinutes} mnt)"
          )
          appendLine("  Penjelasan: ${day.focusDescription}")
          appendLine("  Istirahat antar set: ${day.restBetweenSetsSeconds} detik")
          day.exercises.forEachIndexed { idx, ex ->
            val note = if (ex.guide.isBarbell) " [Wajib didampingi pelatih]" else ""
            appendLine("  ${idx + 1}. ${ex.guide.name}: ${ex.sets} set x ${ex.repRangeLabel}$note")
            appendLine("     Info: ${ex.guide.shortDescription}")
          }
        }
      }
    }
  }

  fun renderScheduleBitmap(profile: UserProfile, schedule: WeeklyWorkoutSchedule): Bitmap {
    val width = 1080
    val margin = 48f
    val contentWidth = (width - margin * 2).toInt()

    val titlePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 44f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val subWhitePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D8F5EC")
        textSize = 27f
      }
    val sectionTitlePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#0B7A5F")
        textSize = 31f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val cardTitlePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#151C19")
        textSize = 29f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }
    val bodyPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#2F3C37")
        textSize = 24f
      }
    val mutedPaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#54635D")
        textSize = 22f
      }
    val badgePaint =
      TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D95D2B")
        textSize = 23f
        typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
      }

    // Measure total height dynamically
    var y = 0f
    y += 220f // header
    y += 28f

    val analysis = schedule.bodyAnalysis
    val statusLayout = makeLayout(analysis.statusExplanation, bodyPaint, contentWidth - 56)
    val nutritionLayout = makeLayout(analysis.nutritionAdvice, bodyPaint, contentWidth - 56)
    y += 140f + statusLayout.height + nutritionLayout.height + 28f

    val dayHeights =
      schedule.days.map { day ->
        if (day.isRestDay) {
          val descLayout = makeLayout(day.focusDescription, mutedPaint, contentWidth - 56)
          84f + descLayout.height + 24f
        } else {
          val descLayout = makeLayout(day.focusDescription, mutedPaint, contentWidth - 56)
          var h = 110f + descLayout.height
          day.exercises.forEach { ex ->
            val note = if (ex.guide.isBarbell) " • Wajib didampingi pelatih" else ""
            val line = "• ${ex.guide.name} — ${ex.sets} set × ${ex.repRangeLabel}$note"
            val exLayout = makeLayout(line, bodyPaint, contentWidth - 68)
            h += exLayout.height + 10f
          }
          h + 30f
        }
      }

    y += dayHeights.sum() + (schedule.days.size * 18f) + 90f
    val totalHeight = y.toInt().coerceAtLeast(1200)

    val bitmap = Bitmap.createBitmap(width, totalHeight, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(bitmap)
    canvas.drawColor(Color.parseColor("#F6F7F3"))

    // Header
    val headerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.parseColor("#0B7A5F") }
    canvas.drawRect(0f, 0f, width.toFloat(), 220f, headerPaint)
    canvas.drawText("HOME GYM • JADWAL MINGGUAN", margin, 78f, titlePaint)
    canvas.drawText(
      "${schedule.daysPerWeek}x/Minggu • ${schedule.location.label} • Level ${schedule.level.label}",
      margin,
      128f,
      subWhitePaint,
    )
    canvas.drawText(
      "TB ${profile.heightCm} cm | BB ${profile.weightKg} kg | Umur ${profile.ageYears} thn | Istirahat ${profile.restTimerSeconds} dtk",
      margin,
      174f,
      subWhitePaint,
    )

    var curY = 248f

    // Body Analysis Card
    val analysisCardHeight = 140f + statusLayout.height + nutritionLayout.height
    val cardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
    val borderPaint =
      Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.parseColor("#D6E0DC")
        style = Paint.Style.STROKE
        strokeWidth = 2f
      }
    val analysisRect = RectF(margin, curY, width - margin, curY + analysisCardHeight)
    canvas.drawRoundRect(analysisRect, 24f, 24f, cardPaint)
    canvas.drawRoundRect(analysisRect, 24f, 24f, borderPaint)

    val goalColor =
      when (analysis.nutritionGoal) {
        NutritionGoal.BULKING -> Color.parseColor("#B36B00")
        NutritionGoal.MAINTENANCE -> Color.parseColor("#0B7A5F")
        NutritionGoal.DIET_SEHAT -> Color.parseColor("#D95D2B")
      }
    badgePaint.color = goalColor
    canvas.drawText(analysis.summaryTitle, margin + 28f, curY + 52f, badgePaint)
    drawLayout(canvas, statusLayout, margin + 28f, curY + 74f)
    drawLayout(canvas, nutritionLayout, margin + 28f, curY + 90f + statusLayout.height)

    curY += analysisCardHeight + 28f

    // Day Cards
    schedule.days.forEachIndexed { idx, day ->
      val h = dayHeights[idx]
      val rect = RectF(margin, curY, width - margin, curY + h)
      val bgPaint =
        Paint(Paint.ANTI_ALIAS_FLAG).apply {
          color = if (day.isRestDay) Color.parseColor("#FFF4EA") else Color.WHITE
        }
      canvas.drawRoundRect(rect, 22f, 22f, bgPaint)
      canvas.drawRoundRect(rect, 22f, 22f, borderPaint)

      if (day.isRestDay) {
        canvas.drawText("${day.dayName} — ${day.focusTitle}", margin + 28f, curY + 48f, cardTitlePaint)
        val descLayout = makeLayout(day.focusDescription, mutedPaint, contentWidth - 56)
        drawLayout(canvas, descLayout, margin + 28f, curY + 72f)
      } else {
        canvas.drawText("${day.dayName} — ${day.focusTitle}", margin + 28f, curY + 46f, sectionTitlePaint)
        canvas.drawText(
          "~${day.estimatedMinutes} mnt • Pemanasan 5m • Istirahat ${day.restBetweenSetsSeconds} dtk/set • Pendinginan 5m",
          margin + 28f,
          curY + 80f,
          mutedPaint,
        )
        val descLayout = makeLayout(day.focusDescription, mutedPaint, contentWidth - 56)
        var innerY = curY + 94f
        drawLayout(canvas, descLayout, margin + 28f, innerY)
        innerY += descLayout.height + 14f

        day.exercises.forEach { ex ->
          val note = if (ex.guide.isBarbell) " • Wajib didampingi pelatih" else ""
          val line = "• ${ex.guide.name} — ${ex.sets} set × ${ex.repRangeLabel}$note"
          val exLayout = makeLayout(line, bodyPaint, contentWidth - 68)
          drawLayout(canvas, exLayout, margin + 32f, innerY)
          innerY += exLayout.height + 10f
        }
      }
      curY += h + 18f
    }

    canvas.drawText(
      "Dibuat otomatis oleh aplikasi Home Gym (100% Offline)",
      margin,
      curY + 34f,
      mutedPaint,
    )

    return bitmap
  }

  fun shareScheduleText(context: Context, text: String) {
    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, "Jadwal Latihan Home Gym")
        putExtra(Intent.EXTRA_TEXT, text)
      }
    context.startActivity(Intent.createChooser(intent, "Bagikan Jadwal (Teks)"))
  }

  fun shareScheduleImage(context: Context, bitmap: Bitmap) {
    val dir = File(context.cacheDir, "schedules").apply { mkdirs() }
    val file = File(dir, "jadwal_home_gym.png")
    FileOutputStream(file).use { out -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, out) }

    val uri =
      FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)

    val intent =
      Intent(Intent.ACTION_SEND).apply {
        type = "image/png"
        putExtra(Intent.EXTRA_STREAM, uri)
        putExtra(Intent.EXTRA_TEXT, "Jadwal Latihan Mingguan Home Gym")
        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
      }
    context.startActivity(Intent.createChooser(intent, "Bagikan Foto Jadwal"))
  }

  fun saveScheduleImageToGallery(context: Context, bitmap: Bitmap): Boolean {
    return runCatching {
      val filename = "HomeGym_Jadwal_${System.currentTimeMillis()}.png"
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values =
          ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, filename)
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
            put(
              MediaStore.Images.Media.RELATIVE_PATH,
              "${Environment.DIRECTORY_PICTURES}/HomeGym",
            )
            put(MediaStore.Images.Media.IS_PENDING, 1)
          }
        val resolver = context.contentResolver
        val uri = resolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, values)
          ?: return false
        resolver.openOutputStream(uri)?.use { out ->
          bitmap.compress(Bitmap.CompressFormat.PNG, 100, out)
        }
        values.clear()
        values.put(MediaStore.Images.Media.IS_PENDING, 0)
        resolver.update(uri, values, null, null)
        true
      } else {
        // Fallback: share sheet / cache export on older API without broad storage permission
        shareScheduleImage(context, bitmap)
        true
      }
    }.getOrDefault(false)
  }

  private fun makeLayout(text: String, paint: TextPaint, width: Int): StaticLayout =
    StaticLayout.Builder.obtain(text, 0, text.length, paint, width.coerceAtLeast(100))
      .setAlignment(Layout.Alignment.ALIGN_NORMAL)
      .setLineSpacing(4f, 1.0f)
      .build()

  private fun drawLayout(canvas: Canvas, layout: StaticLayout, x: Float, y: Float) {
    canvas.save()
    canvas.translate(x, y)
    layout.draw(canvas)
    canvas.restore()
  }
}
