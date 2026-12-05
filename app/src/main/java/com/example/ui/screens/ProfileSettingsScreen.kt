package com.example.ui.screens

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.WifiOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberTimePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.R
import com.example.domain.model.FitnessLevel
import com.example.domain.model.ReminderSettings
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation
import java.util.Locale
import kotlinx.coroutines.launch

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileSettingsScreen(
  profile: UserProfile,
  reminderSettings: ReminderSettings,
  onSaveProfile: (UserProfile) -> Unit,
  onUpdateReminder: (Boolean, Int, Int) -> Unit,
  onSendTestNotification: () -> Unit,
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  val snackbarHostState = remember { SnackbarHostState() }

  var heightText by remember(profile.heightCm) { mutableStateOf(profile.heightCm.toString()) }
  var weightText by remember(profile.weightKg) { mutableStateOf(profile.weightKg.toString()) }
  var ageText by remember(profile.ageYears) { mutableStateOf(profile.ageYears.toString()) }
  var location by remember(profile.location) { mutableStateOf(profile.location) }
  var hasPullUpBar by remember(profile.hasPullUpBar) { mutableStateOf(profile.hasPullUpBar) }
  var level by remember(profile.level) { mutableStateOf(profile.level) }
  var weeklyTarget by remember(profile.weeklyTargetDays) { mutableStateOf(profile.weeklyTargetDays) }
  var restSeconds by remember(profile.restTimerSeconds) { mutableStateOf(profile.restTimerSeconds) }

  var showTimePicker by remember { mutableStateOf(false) }

  val notificationPermissionLauncher =
    rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
      if (granted) {
        onUpdateReminder(true, reminderSettings.hour, reminderSettings.minute)
        scope.launch { snackbarHostState.showSnackbar("Pengingat latihan harian diaktifkan!") }
      } else {
        onUpdateReminder(false, reminderSettings.hour, reminderSettings.minute)
        scope.launch {
          snackbarHostState.showSnackbar("Izin notifikasi ditolak. Aktifkan di Pengaturan HP.")
        }
      }
    }

  if (showTimePicker) {
    val timePickerState =
      rememberTimePickerState(
        initialHour = reminderSettings.hour,
        initialMinute = reminderSettings.minute,
        is24Hour = true,
      )
    AlertDialog(
      onDismissRequest = { showTimePicker = false },
      title = { Text("Atur Jam Pengingat Harian") },
      text = { TimePicker(state = timePickerState) },
      confirmButton = {
        Button(
          onClick = {
            showTimePicker = false
            onUpdateReminder(true, timePickerState.hour, timePickerState.minute)
            scope.launch {
              snackbarHostState.showSnackbar(
                String.format(
                  Locale.getDefault(),
                  "Pengingat dijadwalkan pukul %02d:%02d",
                  timePickerState.hour,
                  timePickerState.minute,
                )
              )
            }
          }
        ) {
          Text("Simpan Jam")
        }
      },
      dismissButton = {
        TextButton(onClick = { showTimePicker = false }) { Text("Batal") }
      },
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
        verticalArrangement = Arrangement.spacedBy(14.dp),
      ) {
        item {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Profil & Pengaturan",
              style = MaterialTheme.typography.headlineSmall,
              fontWeight = FontWeight.Bold,
            )
            Surface(
              color = MaterialTheme.colorScheme.primaryContainer,
              shape = RoundedCornerShape(12.dp),
            ) {
              Row(
                modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Icon(
                  Icons.Rounded.WifiOff,
                  contentDescription = null,
                  modifier = Modifier.padding(end = 4.dp),
                  tint = MaterialTheme.colorScheme.onPrimaryContainer,
                )
                Text(
                  text = "Offline",
                  style = MaterialTheme.typography.labelMedium,
                  color = MaterialTheme.colorScheme.onPrimaryContainer,
                )
              }
            }
          }
        }

        // Daily Reminder Alarm & Notification Card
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
                Row(
                  modifier = Modifier.weight(1f),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Icon(
                    Icons.Rounded.NotificationsActive,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                  )
                  Spacer(Modifier.width(10.dp))
                  Column {
                    Text(
                      text = "Pengingat Latihan Harian",
                      style = MaterialTheme.typography.titleMedium,
                      fontWeight = FontWeight.Bold,
                    )
                    Text(
                      text = "Notifikasi tetap muncul saat aplikasi ditutup",
                      style = MaterialTheme.typography.bodySmall,
                      color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                  }
                }
                Switch(
                  checked = reminderSettings.enabled,
                  onCheckedChange = { wantEnabled ->
                    if (!wantEnabled) {
                      onUpdateReminder(false, reminderSettings.hour, reminderSettings.minute)
                      scope.launch {
                        snackbarHostState.showSnackbar("Pengingat harian dimatikan.")
                      }
                    } else {
                      if (
                        Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                          ContextCompat.checkSelfPermission(
                            context,
                            Manifest.permission.POST_NOTIFICATIONS,
                          ) != PackageManager.PERMISSION_GRANTED
                      ) {
                        notificationPermissionLauncher.launch(
                          Manifest.permission.POST_NOTIFICATIONS
                        )
                      } else {
                        onUpdateReminder(true, reminderSettings.hour, reminderSettings.minute)
                        scope.launch {
                          snackbarHostState.showSnackbar("Pengingat latihan harian diaktifkan!")
                        }
                      }
                    }
                  },
                  modifier = Modifier.testTag("reminder_toggle_switch"),
                )
              }

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
              ) {
                OutlinedButton(
                  onClick = { showTimePicker = true },
                  modifier = Modifier.weight(1f).height(48.dp).testTag("reminder_time_btn"),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Icon(Icons.Rounded.Alarm, contentDescription = null)
                  Spacer(Modifier.width(6.dp))
                  Text(
                    text =
                      String.format(
                        Locale.getDefault(),
                        "Jam %02d:%02d",
                        reminderSettings.hour,
                        reminderSettings.minute,
                      )
                  )
                }

                OutlinedButton(
                  onClick = {
                    if (
                      Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        ContextCompat.checkSelfPermission(
                          context,
                          Manifest.permission.POST_NOTIFICATIONS,
                        ) != PackageManager.PERMISSION_GRANTED
                    ) {
                      notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                      onSendTestNotification()
                    }
                  },
                  modifier = Modifier.height(48.dp).testTag("reminder_test_btn"),
                  shape = RoundedCornerShape(12.dp),
                ) {
                  Text("Tes Notif")
                }
              }
            }
          }
        }

        // Body Measurements & Training Preferences
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
              Text(
                text = "Kondisi Tubuh & Preferensi",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )

              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                  value = heightText,
                  onValueChange = { if (it.length <= 3) heightText = it.filter(Char::isDigit) },
                  label = { Text("Tinggi (cm)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = weightText,
                  onValueChange = { if (it.length <= 3) weightText = it.filter(Char::isDigit) },
                  label = { Text("Berat (kg)") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
                OutlinedTextField(
                  value = ageText,
                  onValueChange = { if (it.length <= 2) ageText = it.filter(Char::isDigit) },
                  label = { Text("Umur") },
                  keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                  singleLine = true,
                  modifier = Modifier.weight(1f),
                )
              }

              Text("Lokasi Latihan", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                WorkoutLocation.entries.forEach { loc ->
                  FilterChip(
                    selected = location == loc,
                    onClick = { location = loc },
                    label = { Text(loc.label) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              if (location == WorkoutLocation.RUMAH) {
                Row(
                  modifier = Modifier.fillMaxWidth(),
                  horizontalArrangement = Arrangement.SpaceBetween,
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  Text("Memiliki palang pull-up", style = MaterialTheme.typography.bodyMedium)
                  Switch(checked = hasPullUpBar, onCheckedChange = { hasPullUpBar = it })
                }
              }

              Text("Level Latihan", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FitnessLevel.entries.forEach { lvl ->
                  FilterChip(
                    selected = level == lvl,
                    onClick = { level = lvl },
                    label = { Text(lvl.label) },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              Text("Target Mingguan (3x / 4x dengan jeda istirahat)", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(2, 3, 4).forEach { target ->
                  FilterChip(
                    selected = weeklyTarget == target,
                    onClick = { weeklyTarget = target },
                    label = { Text("${target}x / minggu") },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              Text("Timer Istirahat Antar Set", style = MaterialTheme.typography.labelLarge)
              Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(60, 75, 90).forEach { sec ->
                  FilterChip(
                    selected = restSeconds == sec,
                    onClick = { restSeconds = sec },
                    label = { Text("$sec dtk") },
                    modifier = Modifier.weight(1f),
                  )
                }
              }

              Button(
                onClick = {
                  onSaveProfile(
                    profile.copy(
                      heightCm = (heightText.toIntOrNull() ?: profile.heightCm).coerceIn(100, 230),
                      weightKg = (weightText.toIntOrNull() ?: profile.weightKg).coerceIn(25, 220),
                      ageYears = (ageText.toIntOrNull() ?: profile.ageYears).coerceIn(10, 90),
                      location = location,
                      hasPullUpBar = hasPullUpBar,
                      level = level,
                      weeklyTargetDays = weeklyTarget,
                      restTimerSeconds = restSeconds,
                      isOnboarded = true,
                    )
                  )
                  scope.launch {
                    snackbarHostState.showSnackbar("Profil & rekomendasi latihan diperbarui!")
                  }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("save_profile_button"),
                shape = RoundedCornerShape(14.dp),
              ) {
                Icon(Icons.Rounded.CheckCircle, contentDescription = null)
                Spacer(Modifier.width(6.dp))
                Text("Simpan Perubahan Profil", fontWeight = FontWeight.Bold)
              }
            }
          }
        }

        // Offline Visual Reference Cards
        item {
          Card(
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
          ) {
            Column(
              modifier = Modifier.fillMaxWidth().padding(16.dp),
              verticalArrangement = Arrangement.spacedBy(10.dp),
            ) {
              Text(
                text = "Referensi Postur Offline",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Image(
                painter = painterResource(id = R.drawable.img_guide_home),
                contentDescription = "Ilustrasi postur push-up, squat, dan plank di rumah",
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
              )
              Text(
                text =
                  "Rumah: Jaga punggung netral saat push-up, squat, dan plank agar sendi tetap aman.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
              Image(
                painter = painterResource(id = R.drawable.img_guide_gym),
                contentDescription = "Ilustrasi latihan mesin gym dengan pendamping pelatih",
                modifier = Modifier.fillMaxWidth().height(150.dp).clip(RoundedCornerShape(14.dp)),
                contentScale = ContentScale.Crop,
              )
              Text(
                text =
                  "Gym: Mulai dari mesin terpandu dan selalu minta pendampingan pelatih saat memakai barbel.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
              )
            }
          }
        }

        item { Spacer(Modifier.height(12.dp)) }
      }
    }
  }
}
