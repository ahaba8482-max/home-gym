package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.BodyAnalysis
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.NutritionGoal
import com.example.domain.model.RecommendedExercise
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation
import com.example.ui.components.ExerciseGuideDialog
import com.example.ui.components.ExercisePoseIllustration
import com.example.ui.viewmodel.WeeklyProgressSummary
import java.util.Locale

@Composable
fun HomeScreen(
  profile: UserProfile,
  bodyAnalysis: BodyAnalysis,
  exercises: List<RecommendedExercise>,
  weeklyProgress: WeeklyProgressSummary,
  onSelectLocation: (WorkoutLocation) -> Unit,
  onSelectMuscle: (MuscleTarget) -> Unit,
  onSelectLevel: (FitnessLevel) -> Unit,
  onOpenSchedule: () -> Unit,
  onStartWorkout: () -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedGuide by remember { mutableStateOf<RecommendedExercise?>(null) }

  selectedGuide?.let { guide ->
    ExerciseGuideDialog(exercise = guide, onDismiss = { selectedGuide = null })
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    LazyColumn(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize(),
      contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
      verticalArrangement = Arrangement.spacedBy(14.dp),
    ) {
      // Hero Banner Card
      item {
        Card(
          shape = RoundedCornerShape(24.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          elevation = CardDefaults.cardElevation(defaultElevation = 2.dp),
        ) {
          Box(modifier = Modifier.fillMaxWidth().height(196.dp)) {
            Image(
              painter = painterResource(id = R.drawable.img_hero_home),
              contentDescription = "Ilustrasi ruang latihan Home Gym",
              modifier = Modifier.fillMaxSize(),
              contentScale = ContentScale.Crop,
            )
            Box(
              modifier =
                Modifier.fillMaxSize()
                  .background(
                    Brush.verticalGradient(
                      colors =
                        listOf(
                          Color.Black.copy(alpha = 0.15f),
                          Color.Black.copy(alpha = 0.72f),
                        )
                    )
                  )
            )
            Column(
              modifier = Modifier.fillMaxSize().padding(18.dp),
              verticalArrangement = Arrangement.SpaceBetween,
            ) {
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Surface(
                  color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.94f),
                  shape = RoundedCornerShape(20.dp),
                ) {
                  Text(
                    text = "Mode Offline • ${profile.location.label}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                  )
                }
                Surface(
                  color = Color.Black.copy(alpha = 0.45f),
                  shape = RoundedCornerShape(20.dp),
                ) {
                  Text(
                    text =
                      "${profile.heightCm} cm • ${profile.weightKg} kg • ${profile.ageYears} thn",
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                  )
                }
              }

              Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                  text = "Siap Latihan Aman Hari Ini?",
                  style = MaterialTheme.typography.headlineSmall,
                  color = Color.White,
                  fontWeight = FontWeight.Bold,
                )
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text(
                    text =
                      "Pemanasan 5m • ${exercises.size} Gerakan • Pendinginan 5m",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color.White.copy(alpha = 0.9f),
                  )
                  Button(
                    onClick = onStartWorkout,
                    shape = RoundedCornerShape(14.dp),
                    colors =
                      ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.secondary,
                        contentColor = MaterialTheme.colorScheme.onSecondary,
                      ),
                    modifier = Modifier.height(44.dp).testTag("home_start_workout_button"),
                  ) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Mulai", fontWeight = FontWeight.Bold)
                  }
                }
              }
            }
          }
        }
      }

      // Body Ideal Status + Bulking / Diet Detection + Schedule Shortcut
      item {
        val cardBg =
          when (bodyAnalysis.nutritionGoal) {
            NutritionGoal.BULKING -> MaterialTheme.colorScheme.tertiaryContainer
            NutritionGoal.MAINTENANCE -> MaterialTheme.colorScheme.primaryContainer
            NutritionGoal.DIET_SEHAT -> MaterialTheme.colorScheme.secondaryContainer
          }
        val cardFg =
          when (bodyAnalysis.nutritionGoal) {
            NutritionGoal.BULKING -> MaterialTheme.colorScheme.onTertiaryContainer
            NutritionGoal.MAINTENANCE -> MaterialTheme.colorScheme.onPrimaryContainer
            NutritionGoal.DIET_SEHAT -> MaterialTheme.colorScheme.onSecondaryContainer
          }

        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = cardBg),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            Text(
              text = bodyAnalysis.summaryTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
              color = cardFg,
            )
            Text(
              text = bodyAnalysis.statusExplanation,
              style = MaterialTheme.typography.bodySmall,
              color = cardFg,
            )
            Text(
              text = bodyAnalysis.nutritionAdvice,
              style = MaterialTheme.typography.bodySmall,
              color = cardFg.copy(alpha = 0.92f),
            )
            Button(
              onClick = onOpenSchedule,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.fillMaxWidth().height(44.dp).testTag("home_open_schedule_btn"),
            ) {
              Icon(Icons.Rounded.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
              Spacer(Modifier.width(6.dp))
              Text("Lihat Jadwal ${profile.weeklyTargetDays.coerceIn(3, 4)}×/Minggu & Ekspor")
            }
          }
        }
      }

      // Safety & Nutrition Reminder for Age < 17 or Weight < 45kg
      if (profile.needsLightSafetyPlan) {
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                Icon(
                  Icons.Rounded.Shield,
                  contentDescription = "Mode aman",
                  tint = MaterialTheme.colorScheme.tertiary,
                )
                Column(modifier = Modifier.weight(1f)) {
                  Text(
                    text = "Program Ringan & Aman (8–12 Repetisi)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                  )
                  Text(
                    text =
                      if (profile.isUnder17 && profile.isUnder45Kg) {
                        "Karena umur di bawah 17 tahun dan berat di bawah 45 kg, fokus pada gerakan dasar yang aman."
                      } else if (profile.isUnder17) {
                        "Untuk usia di bawah 17 tahun, fokus pada gerakan dasar dan teknik yang benar."
                      } else {
                        "Untuk berat di bawah 45 kg, gunakan intensitas ringan agar tubuh beradaptasi aman."
                      },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onTertiaryContainer,
                  )
                }
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Image(
                  painter = painterResource(id = R.drawable.img_nutrition_sleep),
                  contentDescription = "Ilustrasi makan sehat dan tidur cukup",
                  modifier =
                    Modifier.size(72.dp).clip(RoundedCornerShape(14.dp)),
                  contentScale = ContentScale.Crop,
                )
                Column(
                  modifier = Modifier.weight(1f),
                  verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Rounded.Bedtime,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                      tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Tidur cukup 8–9 jam setiap malam untuk pemulihan.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                  Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                      Icons.Rounded.Restaurant,
                      contentDescription = null,
                      modifier = Modifier.size(16.dp),
                      tint = MaterialTheme.colorScheme.tertiary,
                    )
                    Spacer(Modifier.width(6.dp))
                    Text(
                      text = "Makan bergizi seimbang (protein, karbohidrat, sayur) & minum air cukup.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onTertiaryContainer,
                    )
                  }
                }
              }

              if (profile.isUnder45Kg) {
                Surface(
                  color = MaterialTheme.colorScheme.surface.copy(alpha = 0.8f),
                  shape = RoundedCornerShape(14.dp),
                ) {
                  Column(
                    modifier = Modifier.fillMaxWidth().padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                  ) {
                    Text(
                      text = "Pengingat Tambah Berat Badan (< 45 kg)",
                      style = MaterialTheme.typography.labelLarge,
                      fontWeight = FontWeight.Bold,
                      color = MaterialTheme.colorScheme.secondary,
                    )
                    Text(
                      text =
                        "Disarankan makan 3 kali sehari (pagi, siang, malam) ditambah 2x camilan sehat seperti pisang, kacang-kacangan, roti, telur, atau susu.",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurface,
                    )
                  }
                }
              }
            }
          }
        }
      }

      // Weekly Target & 1-Day Rest Indicator
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                  Icons.Rounded.CalendarToday,
                  contentDescription = null,
                  tint = MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(20.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                  text = "Target Mingguan",
                  style = MaterialTheme.typography.titleMedium,
                  fontWeight = FontWeight.Bold,
                )
              }
              Text(
                text =
                  "${weeklyProgress.sessionsThisWeek} / ${weeklyProgress.weeklyTarget} sesi",
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.Bold,
              )
            }

            val ratio =
              (weeklyProgress.sessionsThisWeek.toFloat() /
                  weeklyProgress.weeklyTarget.coerceAtLeast(1))
                .coerceIn(0f, 1f)
            LinearProgressIndicator(
              progress = { ratio },
              modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
            )

            Surface(
              color =
                if (weeklyProgress.shouldRestToday) MaterialTheme.colorScheme.secondaryContainer
                else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
              shape = RoundedCornerShape(12.dp),
            ) {
              Row(
                modifier = Modifier.fillMaxWidth().padding(10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
              ) {
                Icon(
                  imageVector =
                    if (weeklyProgress.shouldRestToday) Icons.Rounded.Bedtime
                    else Icons.Rounded.CheckCircle,
                  contentDescription = null,
                  tint =
                    if (weeklyProgress.shouldRestToday) MaterialTheme.colorScheme.secondary
                    else MaterialTheme.colorScheme.primary,
                  modifier = Modifier.size(18.dp),
                )
                Text(
                  text =
                    when {
                      weeklyProgress.trainedToday ->
                        "Latihan hari ini selesai! Ambil jeda 1 hari besok agar otot pulih optimal."
                      weeklyProgress.trainedYesterday ->
                        "Kemarin sudah latihan. Disarankan jeda 1 hari (istirahat atau peregangan ringan) hari ini."
                      weeklyProgress.sessionsThisWeek >= weeklyProgress.weeklyTarget ->
                        "Target mingguan tercapai! Pertahankan pola latihan dengan jeda 1 hari."
                      else ->
                        "Tubuh siap berlatih! Rekomendasi ${weeklyProgress.weeklyTarget}x/minggu dengan jeda 1 hari."
                    },
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurface,
                )
              }
            }
          }
        }
      }

      // Location, Level, Muscle Filters
      item {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            text = "Pengaturan Cepat Latihan",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )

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
                    imageVector =
                      if (loc == WorkoutLocation.RUMAH) Icons.Rounded.Home
                      else Icons.Rounded.FitnessCenter,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp),
                  )
                },
                modifier = Modifier.weight(1f).height(48.dp).testTag("home_loc_${loc.name}"),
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
                modifier = Modifier.weight(1f).testTag("home_level_${lvl.name}"),
              )
            }
          }

          LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            items(MuscleTarget.entries) { muscle ->
              FilterChip(
                selected = profile.targetMuscle == muscle,
                onClick = { onSelectMuscle(muscle) },
                label = { Text(muscle.label) },
                modifier = Modifier.testTag("home_muscle_${muscle.name}"),
              )
            }
          }
        }
      }

      // Gym / Barbell Safety Info Banner when in Gym Mode
      if (profile.location == WorkoutLocation.GYM) {
        item {
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer),
            shape = RoundedCornerShape(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.WarningAmber,
                contentDescription = "Catatan barbel gym",
                tint = MaterialTheme.colorScheme.secondary,
              )
              Text(
                text =
                  "Mode Gym: Prioritaskan mesin terpandu & latihan dasar. Latihan barbel hanya boleh dilakukan dengan pendampingan pelatih.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer,
              )
            }
          }
        }
      }

      // Recommended Exercises Header
      item {
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text(
            text = "Rekomendasi: ${profile.targetMuscle.label}",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = String.format(Locale.getDefault(), "IMT %.1f", profile.bmi),
            style = MaterialTheme.typography.labelMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }

      // Exercise Preview Cards
      items(exercises, key = { it.guide.id }) { item ->
        RecommendedExercisePreviewCard(
          exercise = item,
          onOpenGuide = { selectedGuide = item },
        )
      }

      item { Spacer(Modifier.height(12.dp)) }
    }
  }
}

@Composable
private fun RecommendedExercisePreviewCard(
  exercise: RecommendedExercise,
  onOpenGuide: () -> Unit,
) {
  Card(
    shape = RoundedCornerShape(18.dp),
    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
    modifier =
      Modifier.fillMaxWidth()
        .clickable(onClick = onOpenGuide)
        .testTag("home_exercise_card_${exercise.guide.id}"),
  ) {
    Row(
      modifier = Modifier.fillMaxWidth().padding(12.dp),
      horizontalArrangement = Arrangement.spacedBy(12.dp),
      verticalAlignment = Alignment.CenterVertically,
    ) {
      ExercisePoseIllustration(
        poseType = exercise.guide.poseType,
        modifier = Modifier.size(76.dp),
      )

      Column(
        modifier = Modifier.weight(1f),
        verticalArrangement = Arrangement.spacedBy(4.dp),
      ) {
        Text(
          text = exercise.guide.name,
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = "${exercise.sets} Set × ${exercise.repRangeLabel} • Istirahat ${exercise.restSeconds} dtk",
          style = MaterialTheme.typography.bodySmall,
          color = MaterialTheme.colorScheme.primary,
          fontWeight = FontWeight.SemiBold,
        )
        exercise.badgeNote?.let { note ->
          Surface(
            color =
              if (exercise.guide.isBarbell) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
            shape = RoundedCornerShape(8.dp),
          ) {
            Text(
              text = note,
              style = MaterialTheme.typography.labelSmall,
              color =
                if (exercise.guide.isBarbell) MaterialTheme.colorScheme.onSecondaryContainer
                else MaterialTheme.colorScheme.onPrimaryContainer,
              modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            )
          }
        }
      }

      Surface(
        shape = CircleShape,
        color = MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier.size(40.dp),
      ) {
        Box(contentAlignment = Alignment.Center) {
          Icon(
            Icons.Rounded.Info,
            contentDescription = "Lihat panduan ${exercise.guide.name}",
            tint = MaterialTheme.colorScheme.primary,
            modifier = Modifier.size(20.dp),
          )
        }
      }
    }
  }
}
