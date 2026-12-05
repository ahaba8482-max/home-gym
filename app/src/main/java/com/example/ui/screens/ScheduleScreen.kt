package com.example.ui.screens

import android.graphics.Bitmap
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentCopy
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MonitorWeight
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.domain.export.ScheduleExporter
import com.example.domain.model.FitnessLevel
import com.example.domain.model.NutritionGoal
import com.example.domain.model.RecommendedExercise
import com.example.domain.model.ScheduledDayPlan
import com.example.domain.model.UserProfile
import com.example.domain.model.WeeklyWorkoutSchedule
import com.example.domain.model.WorkoutLocation
import com.example.ui.components.ExerciseGuideDialog
import kotlinx.coroutines.launch

@Composable
fun ScheduleScreen(
  profile: UserProfile,
  schedule: WeeklyWorkoutSchedule,
  onSelectDaysPerWeek: (Int) -> Unit,
  onSelectLocation: (WorkoutLocation) -> Unit,
  onSelectLevel: (FitnessLevel) -> Unit,
  onSelectRestSeconds: (Int) -> Unit,
  onStartDayWorkout: (ScheduledDayPlan) -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val clipboardManager = LocalClipboardManager.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var selectedGuide by remember { mutableStateOf<RecommendedExercise?>(null) }
  var previewBitmap by remember { mutableStateOf<Bitmap?>(null) }

  selectedGuide?.let { guide ->
    ExerciseGuideDialog(exercise = guide, onDismiss = { selectedGuide = null })
  }

  previewBitmap?.let { bmp ->
    SchedulePhotoPreviewDialog(
      bitmap = bmp,
      onDismiss = { previewBitmap = null },
      onSaveGallery = {
        val saved = ScheduleExporter.saveScheduleImageToGallery(context, bmp)
        scope.launch {
          snackbarHostState.showSnackbar(
            if (saved) "Foto jadwal disimpan ke Galeri (Pictures/HomeGym)"
            else "Gagal menyimpan foto jadwal"
          )
        }
      },
      onShare = { ScheduleExporter.shareScheduleImage(context, bmp) },
    )
  }

  Scaffold(
    modifier = modifier.fillMaxSize(),
    contentWindowInsets = WindowInsets(0, 0, 0, 0),
    snackbarHost = { SnackbarHost(snackbarHostState) },
  ) { innerPadding ->
    Box(
      modifier = Modifier.fillMaxSize().padding(innerPadding),
      contentAlignment = Alignment.TopCenter,
    ) {
      LazyColumn(
        modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        item {
          Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(
              text = "Jadwal Workout Mingguan",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text =
                "Deteksi ideal tubuh otomatis + jadwal ${schedule.daysPerWeek}x/minggu beserta istirahat dan ekspor teks/foto.",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
          }
        }

        // Body Analysis & Bulking/Diet Recommendation Card
        item {
          val analysis = schedule.bodyAnalysis
          val containerColor =
            when (analysis.nutritionGoal) {
              NutritionGoal.BULKING -> MaterialTheme.colorScheme.tertiaryContainer
              NutritionGoal.MAINTENANCE -> MaterialTheme.colorScheme.primaryContainer
              NutritionGoal.DIET_SEHAT -> MaterialTheme.colorScheme.secondaryContainer
            }
          val contentColor =
            when (analysis.nutritionGoal) {
              NutritionGoal.BULKING -> MaterialTheme.colorScheme.onTertiaryContainer
              NutritionGoal.MAINTENANCE -> MaterialTheme.colorScheme.onPrimaryContainer
              NutritionGoal.DIET_SEHAT -> MaterialTheme.colorScheme.onSecondaryContainer
            }

          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = containerColor),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  Icons.Rounded.MonitorWeight,
                  contentDescription = null,
                  tint = contentColor,
                )
                Text(
                  text = analysis.summaryTitle,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                  color = contentColor,
                )
              }
              Text(
                text = analysis.statusExplanation,
                style = MaterialTheme.typography.bodySmall,
                color = contentColor,
              )
              Surface(
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.78f),
                shape = RoundedCornerShape(12.dp),
              ) {
                Text(
                  text = analysis.nutritionAdvice,
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                  modifier = Modifier.padding(10.dp),
                )
              }
            }
          }
        }

        // Schedule Configuration Card (3x vs 4x, Location, Level, Rest)
        item {
          Card(
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Atur Jadwal & Lokasi Latihan",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                listOf(3, 4).forEach { days ->
                  FilterChip(
                    selected = schedule.daysPerWeek == days,
                    onClick = { onSelectDaysPerWeek(days) },
                    label = { Text("$days× / Minggu") },
                    modifier =
                      Modifier.weight(1f).testTag("schedule_freq_${days}x"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                WorkoutLocation.entries.forEach { loc ->
                  FilterChip(
                    selected = profile.location == loc,
                    onClick = { onSelectLocation(loc) },
                    label = { Text(loc.label) },
                    leadingIcon = {
                      Icon(
                        if (loc == WorkoutLocation.RUMAH) Icons.Rounded.Home
                        else Icons.Rounded.FitnessCenter,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                      )
                    },
                    modifier = Modifier.weight(1f).testTag("schedule_loc_${loc.name}"),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                FitnessLevel.entries.forEach { lvl ->
                  FilterChip(
                    selected = profile.level == lvl,
                    onClick = { onSelectLevel(lvl) },
                    label = { Text(lvl.label) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Rounded.Timer,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text = "Istirahat:",
                  style = MaterialTheme.typography.labelMedium,
                )
                listOf(60, 75, 90).forEach { sec ->
                  FilterChip(
                    selected = profile.restTimerSeconds == sec,
                    onClick = { onSelectRestSeconds(sec) },
                    label = { Text("${sec}d") },
                  )
                }
              }
            }
          }
        }

        // Export Text / Photo Actions
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            OutlinedButton(
              onClick = {
                val txt = ScheduleExporter.formatScheduleAsText(profile, schedule)
                clipboardManager.setText(AnnotatedString(txt))
                scope.launch {
                  snackbarHostState.showSnackbar("Teks jadwal disalin ke clipboard!")
                }
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("copy_schedule_text_btn"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Rounded.ContentCopy, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text("Salin Teks")
            }

            OutlinedButton(
              onClick = {
                val txt = ScheduleExporter.formatScheduleAsText(profile, schedule)
                ScheduleExporter.shareScheduleText(context, txt)
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("share_schedule_text_btn"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text("Kirim Teks")
            }

            Button(
              onClick = {
                previewBitmap = ScheduleExporter.renderScheduleBitmap(profile, schedule)
              },
              modifier = Modifier.weight(1.1f).height(48.dp).testTag("export_schedule_photo_btn"),
              shape = RoundedCornerShape(12.dp),
            ) {
              Icon(Icons.Rounded.Image, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(4.dp))
              Text("Foto Jadwal")
            }
          }
        }

        // 7-Day Schedule Cards
        items(schedule.days, key = { it.dayNumber }) { day ->
          ScheduledDayCard(
            day = day,
            onOpenExerciseGuide = { selectedGuide = it },
            onStartDay = { onStartDayWorkout(day) },
          )
        }

        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }
}

@Composable
private fun ScheduledDayCard(
  day: ScheduledDayPlan,
  onOpenExerciseGuide: (RecommendedExercise) -> Unit,
  onStartDay: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors =
      CardDefaults.cardColors(
        containerColor =
          if (day.isRestDay) MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f)
          else MaterialTheme.colorScheme.surface
      ),
    modifier = Modifier.fillMaxWidth().testTag("schedule_day_card_${day.dayNumber}"),
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().padding(15.dp),
      verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Column(modifier = Modifier.weight(1f)) {
          Text(
            text = day.dayName,
            style = MaterialTheme.typography.labelLarge,
            color =
              if (day.isRestDay) MaterialTheme.colorScheme.secondary
              else MaterialTheme.colorScheme.primary,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = day.focusTitle,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
        }

        Surface(
          color =
            if (day.isRestDay) MaterialTheme.colorScheme.secondaryContainer
            else MaterialTheme.colorScheme.primaryContainer,
          shape = RoundedCornerShape(10.dp),
        ) {
          Row(
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Icon(
              imageVector =
                if (day.isRestDay) Icons.Rounded.Bedtime else Icons.Rounded.Timer,
              contentDescription = null,
              modifier = Modifier.size(15.dp),
              tint =
                if (day.isRestDay) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Spacer(Modifier.width(4.dp))
            Text(
              text =
                if (day.isRestDay) "Istirahat"
                else "~${day.estimatedMinutes} mnt",
              style = MaterialTheme.typography.labelSmall,
              fontWeight = FontWeight.Bold,
              color =
                if (day.isRestDay) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }

      Text(
        text = day.focusDescription,
        style = MaterialTheme.typography.bodySmall,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
      )

      if (!day.isRestDay) {
        Surface(
          color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f),
          shape = RoundedCornerShape(10.dp),
        ) {
          Text(
            text =
              "Pemanasan 5 mnt • Istirahat antar set ${day.restBetweenSetsSeconds} dtk • Pendinginan 5 mnt",
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.fillMaxWidth().padding(horizontal = 10.dp, vertical = 6.dp),
          )
        }

        day.exercises.forEach { ex ->
          Surface(
            color = MaterialTheme.colorScheme.background,
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier.fillMaxWidth().clickable { onOpenExerciseGuide(ex) },
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(10.dp),
              verticalArrangement = Arrangement.spacedBy(2.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Text(
                  text = ex.guide.name,
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.SemiBold,
                )
                Text(
                  text = "${ex.sets} × ${ex.repRangeLabel}",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.primary,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text = ex.guide.shortDescription,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              if (ex.guide.isBarbell) {
                Text(
                  text = "Catatan: Wajib didampingi pelatih saat menggunakan barbel.",
                  style = MaterialTheme.typography.labelSmall,
                  color = MaterialTheme.colorScheme.secondary,
                  fontWeight = FontWeight.SemiBold,
                )
              }
            }
          }
        }

        Button(
          onClick = onStartDay,
          modifier =
            Modifier.fillMaxWidth()
              .height(48.dp)
              .testTag("start_scheduled_day_${day.dayNumber}"),
          shape = RoundedCornerShape(12.dp),
        ) {
          Icon(Icons.Rounded.PlayArrow, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Mulai Latihan ${day.dayName}")
        }
      }
    }
  }
}

@Composable
private fun SchedulePhotoPreviewDialog(
  bitmap: Bitmap,
  onDismiss: () -> Unit,
  onSaveGallery: () -> Unit,
  onShare: () -> Unit,
) {
  Dialog(
    onDismissRequest = onDismiss,
    properties = DialogProperties(usePlatformDefaultWidth = false),
  ) {
    Surface(
      modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 20.dp),
      shape = RoundedCornerShape(22.dp),
      color = MaterialTheme.colorScheme.surface,
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Pratinjau Foto Jadwal",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          IconButton(onClick = onDismiss) {
            Icon(Icons.Rounded.Close, contentDescription = "Tutup")
          }
        }

        Box(
          modifier =
            Modifier.fillMaxWidth().weight(1f, fill = false).height(420.dp).verticalScroll(
              rememberScrollState()
            )
        ) {
          Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = "Foto jadwal latihan mingguan Home Gym",
            modifier = Modifier.fillMaxWidth(),
            contentScale = ContentScale.FillWidth,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedButton(
            onClick = onSaveGallery,
            modifier = Modifier.weight(1f).height(48.dp).testTag("save_schedule_gallery_btn"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.Download, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Simpan Foto")
          }
          Button(
            onClick = onShare,
            modifier = Modifier.weight(1f).height(48.dp).testTag("share_schedule_image_btn"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.Share, contentDescription = null)
            Spacer(Modifier.width(6.dp))
            Text("Bagikan Foto")
          }
        }
      }
    }
  }
}
