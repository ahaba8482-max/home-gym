package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun OnboardingScreen(
  initialProfile: UserProfile,
  onComplete: (UserProfile) -> Unit,
) {
  var heightText by remember { mutableStateOf(initialProfile.heightCm.toString()) }
  var weightText by remember { mutableStateOf(initialProfile.weightKg.toString()) }
  var ageText by remember { mutableStateOf(initialProfile.ageYears.toString()) }
  var location by remember { mutableStateOf(initialProfile.location) }
  var hasPullUpBar by remember { mutableStateOf(initialProfile.hasPullUpBar) }
  var targetMuscle by remember { mutableStateOf(initialProfile.targetMuscle) }
  var level by remember { mutableStateOf(initialProfile.level) }
  var weeklyTargetDays by remember { mutableStateOf(if (initialProfile.weeklyTargetDays >= 4) 4 else 3) }

  val parsedHeight = (heightText.toIntOrNull() ?: 165).coerceIn(100, 230)
  val parsedWeight = (weightText.toIntOrNull() ?: 55).coerceIn(25, 220)
  val parsedAge = (ageText.toIntOrNull() ?: 20).coerceIn(10, 90)
  val needsSafetyMode = parsedAge < 17 || parsedWeight < 45
  val liveAnalysis =
    remember(parsedHeight, parsedWeight, parsedAge) {
      com.example.domain.engine.WorkoutRecommendationEngine.analyzeBodyCondition(
        UserProfile(heightCm = parsedHeight, weightKg = parsedWeight, ageYears = parsedAge)
      )
    }

  Scaffold { innerPadding ->
    Column(
      modifier =
        Modifier.fillMaxSize()
          .padding(innerPadding)
          .verticalScroll(rememberScrollState())
          .padding(horizontal = 20.dp, vertical = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Column(
        modifier = Modifier.widthIn(max = 600.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(16.dp),
      ) {
        Image(
          painter = painterResource(id = R.drawable.img_hero_home),
          contentDescription = "Ilustrasi Home Gym",
          modifier =
            Modifier.fillMaxWidth().height(160.dp).clip(RoundedCornerShape(22.dp)),
          contentScale = ContentScale.Crop,
        )

        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
          Text(
            text = "Selamat Datang di Home Gym",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text =
              "Isi TB, BB, umur, level, dan lokasi agar aplikasi otomatis mendeteksi kondisi ideal tubuh serta membuat jadwal workout mingguanmu.",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          OutlinedTextField(
            value = heightText,
            onValueChange = { if (it.length <= 3) heightText = it.filter(Char::isDigit) },
            label = { Text("Tinggi (cm)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("onboarding_height_input"),
          )
          OutlinedTextField(
            value = weightText,
            onValueChange = { if (it.length <= 3) weightText = it.filter(Char::isDigit) },
            label = { Text("Berat (kg)") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("onboarding_weight_input"),
          )
          OutlinedTextField(
            value = ageText,
            onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
            label = { Text("Umur") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f).testTag("onboarding_age_input"),
          )
        }

        // Live Body Ideal & Bulking/Diet Detection Card
        Card(
          colors =
            CardDefaults.cardColors(
              containerColor =
                when (liveAnalysis.nutritionGoal) {
                  com.example.domain.model.NutritionGoal.BULKING ->
                    MaterialTheme.colorScheme.tertiaryContainer
                  com.example.domain.model.NutritionGoal.MAINTENANCE ->
                    MaterialTheme.colorScheme.primaryContainer
                  com.example.domain.model.NutritionGoal.DIET_SEHAT ->
                    MaterialTheme.colorScheme.secondaryContainer
                }
            ),
          shape = RoundedCornerShape(16.dp),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp),
          ) {
            Text(
              text = liveAnalysis.summaryTitle,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = liveAnalysis.statusExplanation,
              style = MaterialTheme.typography.bodySmall,
            )
            Text(
              text = liveAnalysis.nutritionAdvice,
              style = MaterialTheme.typography.bodySmall,
            )
          }
        }

        if (needsSafetyMode) {
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer),
            shape = RoundedCornerShape(16.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(14.dp),
              horizontalArrangement = Arrangement.spacedBy(10.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(
                Icons.Rounded.Shield,
                contentDescription = "Mode aman",
                tint = MaterialTheme.colorScheme.tertiary,
              )
              Text(
                text =
                  buildString {
                    append("Mode Latihan Ringan & Aman aktif otomatis (8–12 repetisi). ")
                    if (parsedWeight < 45) {
                      append("Disertai pengingat makan 3x sehari + camilan & tidur cukup.")
                    } else {
                      append("Disertai pengingat makan bergizi & tidur cukup.")
                    }
                  },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onTertiaryContainer,
              )
            }
          }
        }

        Text(
          text = "Lokasi Latihan",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          WorkoutLocation.entries.forEach { loc ->
            FilterChip(
              selected = location == loc,
              onClick = { location = loc },
              label = { Text(loc.label) },
              leadingIcon = {
                Icon(
                  imageVector =
                    if (loc == WorkoutLocation.RUMAH) Icons.Rounded.Home
                    else Icons.Rounded.FitnessCenter,
                  contentDescription = loc.label,
                )
              },
              modifier = Modifier.weight(1f).height(48.dp).testTag("onboarding_loc_${loc.name}"),
            )
          }
        }

        if (location == WorkoutLocation.RUMAH) {
          Card(
            colors =
              CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant),
            shape = RoundedCornerShape(14.dp),
          ) {
            Row(
              modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp),
              horizontalArrangement = Arrangement.SpaceBetween,
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Column(modifier = Modifier.weight(1f)) {
                Text("Ada palang pull-up di rumah?", style = MaterialTheme.typography.titleSmall)
                Text(
                  "Aktifkan agar gerakan Pull-Up masuk daftar latihan.",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
              Switch(
                checked = hasPullUpBar,
                onCheckedChange = { hasPullUpBar = it },
                modifier = Modifier.testTag("onboarding_pullup_switch"),
              )
            }
          }
        }

        Text(
          text = "Target Otot Utama",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        FlowRow(
          horizontalArrangement = Arrangement.spacedBy(8.dp),
          verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          MuscleTarget.entries.forEach { muscle ->
            FilterChip(
              selected = targetMuscle == muscle,
              onClick = { targetMuscle = muscle },
              label = { Text(muscle.label) },
              modifier = Modifier.testTag("onboarding_muscle_${muscle.name}"),
            )
          }
        }

        Text(
          text = "Pilih Level & Jadwal Mingguan",
          style = MaterialTheme.typography.titleMedium,
          fontWeight = FontWeight.Bold,
        )

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          FitnessLevel.entries.forEach { lvl ->
            FilterChip(
              selected = level == lvl,
              onClick = { level = lvl },
              label = { Text(lvl.label) },
              modifier = Modifier.weight(1f).testTag("onboarding_level_${lvl.name}"),
            )
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
          listOf(3, 4).forEach { days ->
            FilterChip(
              selected = weeklyTargetDays == days,
              onClick = { weeklyTargetDays = days },
              label = { Text("Jadwal $days× / Minggu") },
              modifier = Modifier.weight(1f).testTag("onboarding_freq_${days}x"),
            )
          }
        }

        Spacer(Modifier.height(4.dp))

        Button(
          onClick = {
            onComplete(
              initialProfile.copy(
                heightCm = parsedHeight,
                weightKg = parsedWeight,
                ageYears = parsedAge,
                location = location,
                hasPullUpBar = hasPullUpBar,
                targetMuscle = targetMuscle,
                level = level,
                weeklyTargetDays = weeklyTargetDays,
                isOnboarded = true,
              )
            )
          },
          modifier = Modifier.fillMaxWidth().height(54.dp).testTag("onboarding_submit_button"),
          shape = RoundedCornerShape(16.dp),
        ) {
          Icon(Icons.Rounded.CheckCircle, contentDescription = null)
          Text(
            text = "  Buat Jadwal & Mulai",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
          )
        }
      }
    }
  }
}
