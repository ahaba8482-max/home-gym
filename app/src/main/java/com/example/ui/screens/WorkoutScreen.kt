package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.EditNote
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.ReportProblem
import androidx.compose.material.icons.rounded.SelfImprovement
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.Timer
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.domain.model.RecommendedExercise
import com.example.domain.model.UserProfile
import com.example.domain.model.WarmupCooldownStep
import com.example.ui.components.ExerciseGuideDialog
import com.example.ui.components.ExercisePoseIllustration
import com.example.ui.viewmodel.ActiveWorkoutState
import com.example.ui.viewmodel.WorkoutPhase
import java.util.Locale

@Composable
fun WorkoutScreen(
  profile: UserProfile,
  exercises: List<RecommendedExercise>,
  state: ActiveWorkoutState,
  onStartWorkout: () -> Unit,
  onTogglePhaseTimer: () -> Unit,
  onSkipWarmup: () -> Unit,
  onCompleteWarmup: () -> Unit,
  onCompleteOneSet: (RecommendedExercise) -> Unit,
  onDecrementSet: (String) -> Unit,
  onStartRestTimer: (Int) -> Unit,
  onAdjustRestTimer: (Int) -> Unit,
  onSkipRestTimer: () -> Unit,
  onSelectRestDuration: (Int) -> Unit,
  onProceedToCooldown: () -> Unit,
  onFinishWorkout: (Boolean) -> Unit,
  onStopDueToPain: (String) -> Unit,
  onResetToIdle: () -> Unit,
  onSaveManualLog: (String, Int, Int, Int, Boolean, String) -> Unit,
  modifier: Modifier = Modifier,
) {
  var selectedGuide by remember { mutableStateOf<RecommendedExercise?>(null) }
  var showPainDialog by remember { mutableStateOf(false) }
  var painNoteInput by remember { mutableStateOf("") }
  var showManualLogDialog by remember { mutableStateOf(false) }

  selectedGuide?.let { guide ->
    ExerciseGuideDialog(exercise = guide, onDismiss = { selectedGuide = null })
  }

  if (showPainDialog) {
    AlertDialog(
      onDismissRequest = { showPainDialog = false },
      icon = {
        Icon(
          Icons.Rounded.ReportProblem,
          contentDescription = null,
          tint = MaterialTheme.colorScheme.error,
        )
      },
      title = { Text("Ada Rasa Nyeri / Tidak Nyaman?") },
      text = {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
          Text(
            "Keselamatan adalah prioritas utama. Jika merasakan nyeri tajam, pusing, atau tidak nyaman, segera hentikan latihan dan istirahat.",
            style = MaterialTheme.typography.bodyMedium,
          )
          OutlinedTextField(
            value = painNoteInput,
            onValueChange = { painNoteInput = it },
            label = { Text("Catatan bagian yang nyeri (opsional)") },
            placeholder = { Text("Contoh: Lutut kanan terasa nyeri") },
            modifier = Modifier.fillMaxWidth().testTag("pain_note_input"),
          )
        }
      },
      confirmButton = {
        Button(
          onClick = {
            showPainDialog = false
            onStopDueToPain(painNoteInput)
            painNoteInput = ""
          },
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.error,
              contentColor = MaterialTheme.colorScheme.onError,
            ),
          modifier = Modifier.testTag("confirm_stop_pain_button"),
        ) {
          Text("Hentikan & Istirahat")
        }
      },
      dismissButton = {
        TextButton(onClick = { showPainDialog = false }) { Text("Batal") }
      },
    )
  }

  if (showManualLogDialog) {
    ManualWorkoutLogDialog(
      defaultExercise = exercises.firstOrNull()?.guide?.name ?: "Push-Up",
      onDismiss = { showManualLogDialog = false },
      onSave = { name, sets, reps, mins, hasPain, painNote ->
        showManualLogDialog = false
        onSaveManualLog(name, sets, reps, mins, hasPain, painNote)
      },
    )
  }

  Box(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.TopCenter) {
    Column(
      modifier = Modifier.widthIn(max = 640.dp).fillMaxSize().padding(horizontal = 16.dp),
    ) {
      when (state.phase) {
        WorkoutPhase.IDLE ->
          IdleWorkoutView(
            profile = profile,
            exercises = exercises,
            onStartWorkout = onStartWorkout,
            onOpenManualLog = { showManualLogDialog = true },
            onOpenGuide = { selectedGuide = it },
          )

        WorkoutPhase.WARMUP ->
          GuidedTimerPhaseView(
            phaseTitle = "Pemanasan 5 Menit",
            subtitle = "Siapkan sendi dan aliran darah sebelum latihan inti",
            secondsRemaining = state.warmupSecondsRemaining,
            totalSeconds = 300,
            isRunning = state.warmupRunning,
            steps = state.warmupSteps,
            currentStepIndex = state.currentWarmupStepIndex,
            onTogglePlay = onTogglePhaseTimer,
            onFinishPhase = onCompleteWarmup,
            onSkipPhase = onSkipWarmup,
            onReportPain = { showPainDialog = true },
          )

        WorkoutPhase.EXERCISES ->
          ActiveExercisesView(
            profile = profile,
            exercises = exercises,
            state = state,
            onCompleteOneSet = onCompleteOneSet,
            onDecrementSet = onDecrementSet,
            onStartRestTimer = onStartRestTimer,
            onAdjustRestTimer = onAdjustRestTimer,
            onSkipRestTimer = onSkipRestTimer,
            onSelectRestDuration = onSelectRestDuration,
            onOpenGuide = { selectedGuide = it },
            onProceedToCooldown = onProceedToCooldown,
            onReportPain = { showPainDialog = true },
          )

        WorkoutPhase.COOLDOWN ->
          GuidedTimerPhaseView(
            phaseTitle = "Pendinginan 5 Menit",
            subtitle = "Turunkan detak jantung dan lemaskan otot setelah latihan",
            secondsRemaining = state.cooldownSecondsRemaining,
            totalSeconds = 300,
            isRunning = state.cooldownRunning,
            steps = state.cooldownSteps,
            currentStepIndex = state.currentCooldownStepIndex,
            onTogglePlay = onTogglePhaseTimer,
            onFinishPhase = { onFinishWorkout(true) },
            onSkipPhase = { onFinishWorkout(false) },
            onReportPain = { showPainDialog = true },
          )

        WorkoutPhase.COMPLETED ->
          SessionResultView(
            isPainStop = false,
            painNote = "",
            onDone = onResetToIdle,
          )

        WorkoutPhase.PAIN_STOPPED ->
          SessionResultView(
            isPainStop = true,
            painNote = state.lastPainNote,
            onDone = onResetToIdle,
          )
      }
    }
  }
}

@Composable
private fun IdleWorkoutView(
  profile: UserProfile,
  exercises: List<RecommendedExercise>,
  onStartWorkout: () -> Unit,
  onOpenManualLog: () -> Unit,
  onOpenGuide: (RecommendedExercise) -> Unit,
) {
  LazyColumn(
    contentPadding = PaddingValues(vertical = 14.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    item {
      Card(
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(18.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Text(
            text = "Sesi Latihan Terpandu",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text =
              "${profile.location.label} • Target ${profile.targetMuscle.label} • Level ${profile.level.label}",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Text(
            text =
              "Alur aman: Pemanasan 5 menit → ${exercises.size} gerakan (${profile.restTimerSeconds} dtk istirahat antar set) → Pendinginan 5 menit.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onPrimaryContainer,
          )
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
          ) {
            Button(
              onClick = onStartWorkout,
              modifier = Modifier.weight(1f).height(50.dp).testTag("workout_start_session_btn"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.PlayArrow, contentDescription = null)
              Spacer(Modifier.width(6.dp))
              Text("Mulai Latihan", fontWeight = FontWeight.Bold)
            }
            OutlinedButton(
              onClick = onOpenManualLog,
              modifier = Modifier.height(50.dp).testTag("workout_manual_log_btn"),
              shape = RoundedCornerShape(14.dp),
            ) {
              Icon(Icons.Rounded.EditNote, contentDescription = "Catat manual")
              Spacer(Modifier.width(4.dp))
              Text("Catat")
            }
          }
        }
      }
    }

    item {
      Text(
        text = "Daftar Gerakan Hari Ini",
        style = MaterialTheme.typography.titleMedium,
        fontWeight = FontWeight.Bold,
      )
    }

    items(exercises, key = { it.guide.id }) { item ->
      Card(
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        onClick = { onOpenGuide(item) },
      ) {
        Row(
          modifier = Modifier.fillMaxWidth().padding(12.dp),
          horizontalArrangement = Arrangement.spacedBy(12.dp),
          verticalAlignment = Alignment.CenterVertically,
        ) {
          ExercisePoseIllustration(
            poseType = item.guide.poseType,
            modifier = Modifier.size(64.dp),
          )
          Column(modifier = Modifier.weight(1f)) {
            Text(
              text = item.guide.name,
              style = MaterialTheme.typography.titleSmall,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "${item.sets} Set × ${item.repRangeLabel}",
              style = MaterialTheme.typography.bodySmall,
              color = MaterialTheme.colorScheme.primary,
            )
            item.badgeNote?.let {
              Text(
                text = it,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.secondary,
              )
            }
          }
          Icon(
            Icons.Rounded.Info,
            contentDescription = "Panduan ${item.guide.name}",
            tint = MaterialTheme.colorScheme.onSurfaceVariant,
          )
        }
      }
    }
  }
}

@Composable
private fun GuidedTimerPhaseView(
  phaseTitle: String,
  subtitle: String,
  secondsRemaining: Int,
  totalSeconds: Int,
  isRunning: Boolean,
  steps: List<WarmupCooldownStep>,
  currentStepIndex: Int,
  onTogglePlay: () -> Unit,
  onFinishPhase: () -> Unit,
  onSkipPhase: () -> Unit,
  onReportPain: () -> Unit,
) {
  val currentStep = steps.getOrNull(currentStepIndex)
  val progress = 1f - (secondsRemaining.toFloat() / totalSeconds.coerceAtLeast(1))

  LazyColumn(
    contentPadding = PaddingValues(vertical = 16.dp),
    verticalArrangement = Arrangement.spacedBy(14.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    item {
      Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
      ) {
        Text(
          text = phaseTitle,
          style = MaterialTheme.typography.headlineMedium,
          fontWeight = FontWeight.Bold,
        )
        Text(
          text = subtitle,
          style = MaterialTheme.typography.bodyMedium,
          color = MaterialTheme.colorScheme.onSurfaceVariant,
          textAlign = TextAlign.Center,
        )
      }
    }

    item {
      Box(contentAlignment = Alignment.Center, modifier = Modifier.size(210.dp)) {
        CircularProgressIndicator(
          progress = { progress.coerceIn(0f, 1f) },
          modifier = Modifier.fillMaxSize(),
          strokeWidth = 12.dp,
          trackColor = MaterialTheme.colorScheme.surfaceVariant,
        )
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
          Text(
            text = formatSeconds(secondsRemaining),
            style = MaterialTheme.typography.displayLarge,
            fontWeight = FontWeight.Bold,
          )
          Text(
            text = "Langkah ${currentStepIndex + 1} / ${steps.size}",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.primary,
          )
        }
      }
    }

    if (currentStep != null) {
      item {
        Card(
          shape = RoundedCornerShape(20.dp),
          colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
        ) {
          Column(
            modifier = Modifier.fillMaxWidth().padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp),
          ) {
            Text(
              text = currentStep.title,
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
            Text(
              text = currentStep.instruction,
              style = MaterialTheme.typography.bodyMedium,
              color = MaterialTheme.colorScheme.onPrimaryContainer,
            )
          }
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
      ) {
        Button(
          onClick = onTogglePlay,
          modifier = Modifier.weight(1f).height(52.dp).testTag("phase_toggle_timer_btn"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(
            imageVector = if (isRunning) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
            contentDescription = null,
          )
          Spacer(Modifier.width(6.dp))
          Text(if (isRunning) "Jeda" else "Lanjut")
        }

        Button(
          onClick = onFinishPhase,
          colors =
            ButtonDefaults.buttonColors(
              containerColor = MaterialTheme.colorScheme.secondary,
              contentColor = MaterialTheme.colorScheme.onSecondary,
            ),
          modifier = Modifier.weight(1f).height(52.dp).testTag("phase_finish_btn"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Icon(Icons.Rounded.SkipNext, contentDescription = null)
          Spacer(Modifier.width(6.dp))
          Text("Selesai Tahap")
        }
      }
    }

    item {
      Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
      ) {
        TextButton(onClick = onSkipPhase) { Text("Lewati Tahap Ini") }
        TextButton(
          onClick = onReportPain,
          colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error),
        ) {
          Icon(Icons.Rounded.ReportProblem, contentDescription = null, modifier = Modifier.size(18.dp))
          Spacer(Modifier.width(4.dp))
          Text("Ada Rasa Nyeri")
        }
      }
    }
  }
}

@Composable
private fun ActiveExercisesView(
  profile: UserProfile,
  exercises: List<RecommendedExercise>,
  state: ActiveWorkoutState,
  onCompleteOneSet: (RecommendedExercise) -> Unit,
  onDecrementSet: (String) -> Unit,
  onStartRestTimer: (Int) -> Unit,
  onAdjustRestTimer: (Int) -> Unit,
  onSkipRestTimer: () -> Unit,
  onSelectRestDuration: (Int) -> Unit,
  onOpenGuide: (RecommendedExercise) -> Unit,
  onProceedToCooldown: () -> Unit,
  onReportPain: () -> Unit,
) {
  val totalPlannedSets = exercises.sumOf { it.sets }.coerceAtLeast(1)
  val totalCompletedSets =
    exercises.sumOf { (state.completedSetsByExerciseId[it.guide.id] ?: 0).coerceAtMost(it.sets) }

  LazyColumn(
    contentPadding = PaddingValues(vertical = 12.dp),
    verticalArrangement = Arrangement.spacedBy(12.dp),
  ) {
    // Session Progress + Pain Stop Button
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Text(
              text = "Latihan Inti (${profile.targetMuscle.label})",
              style = MaterialTheme.typography.titleMedium,
              fontWeight = FontWeight.Bold,
            )
            Text(
              text = "$totalCompletedSets / $totalPlannedSets Set",
              style = MaterialTheme.typography.titleSmall,
              color = MaterialTheme.colorScheme.primary,
              fontWeight = FontWeight.Bold,
            )
          }

          LinearProgressIndicator(
            progress = { (totalCompletedSets.toFloat() / totalPlannedSets).coerceIn(0f, 1f) },
            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp)),
          )

          OutlinedButton(
            onClick = onReportPain,
            colors =
              ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(48.dp).testTag("pain_stop_button"),
            shape = RoundedCornerShape(12.dp),
          ) {
            Icon(Icons.Rounded.ReportProblem, contentDescription = null)
            Spacer(Modifier.width(8.dp))
            Text("Ada Rasa Nyeri / Tidak Nyaman? Hentikan", fontWeight = FontWeight.SemiBold)
          }
        }
      }
    }

    // Rest Timer Card (60 - 90 seconds)
    item {
      Card(
        shape = RoundedCornerShape(18.dp),
        colors =
          CardDefaults.cardColors(
            containerColor =
              if (state.restRunning) MaterialTheme.colorScheme.secondaryContainer
              else MaterialTheme.colorScheme.surfaceVariant
          ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              Icon(
                Icons.Rounded.Timer,
                contentDescription = "Timer istirahat",
                tint = MaterialTheme.colorScheme.secondary,
              )
              Spacer(Modifier.width(8.dp))
              Column {
                Text(
                  text = "Timer Istirahat Antar Set",
                  style = MaterialTheme.typography.titleSmall,
                  fontWeight = FontWeight.Bold,
                )
                Text(
                  text = "Rekomendasi jeda: 60–90 detik",
                  style = MaterialTheme.typography.bodySmall,
                  color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
              }
            }
            Text(
              text =
                if (state.restRunning) formatSeconds(state.restSecondsRemaining)
                else "${profile.restTimerSeconds} dtk",
              style = MaterialTheme.typography.headlineMedium,
              fontWeight = FontWeight.Bold,
              color = MaterialTheme.colorScheme.secondary,
            )
          }

          AnimatedVisibility(visible = state.restRunning) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
            ) {
              OutlinedButton(
                onClick = { onAdjustRestTimer(15) },
                modifier = Modifier.weight(1f).height(44.dp),
              ) {
                Text("+15 dtk")
              }
              Button(
                onClick = onSkipRestTimer,
                colors =
                  ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                  ),
                modifier = Modifier.weight(1f).height(44.dp).testTag("skip_rest_timer_btn"),
              ) {
                Text("Lewati Istirahat")
              }
            }
          }

          AnimatedVisibility(visible = !state.restRunning) {
            Row(
              modifier = Modifier.fillMaxWidth(),
              horizontalArrangement = Arrangement.spacedBy(8.dp),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              listOf(60, 75, 90).forEach { sec ->
                FilterChip(
                  selected = profile.restTimerSeconds == sec,
                  onClick = { onSelectRestDuration(sec) },
                  label = { Text("${sec}d") },
                )
              }
              Spacer(Modifier.weight(1f))
              Button(
                onClick = { onStartRestTimer(profile.restTimerSeconds) },
                modifier = Modifier.height(44.dp).testTag("start_rest_timer_btn"),
              ) {
                Text("Mulai Istirahat")
              }
            }
          }
        }
      }
    }

    // Exercise Cards
    items(exercises, key = { it.guide.id }) { item ->
      val doneSets = state.completedSetsByExerciseId[item.guide.id] ?: 0
      val allDone = doneSets >= item.sets

      Card(
        shape = RoundedCornerShape(18.dp),
        colors =
          CardDefaults.cardColors(
            containerColor =
              if (allDone) MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
              else MaterialTheme.colorScheme.surface
          ),
      ) {
        Column(
          modifier = Modifier.fillMaxWidth().padding(14.dp),
          verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically,
          ) {
            ExercisePoseIllustration(
              poseType = item.guide.poseType,
              modifier = Modifier.size(68.dp),
            )
            Column(modifier = Modifier.weight(1f)) {
              Text(
                text = item.guide.name,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
              )
              Text(
                text = "Target: ${item.sets} Set × ${item.repRangeLabel}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.primary,
                fontWeight = FontWeight.SemiBold,
              )
              if (item.guide.isBarbell) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  modifier = Modifier.padding(top = 2.dp),
                ) {
                  Icon(
                    Icons.Rounded.WarningAmber,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.secondary,
                    modifier = Modifier.size(16.dp),
                  )
                  Spacer(Modifier.width(4.dp))
                  Text(
                    text = "Wajib didampingi pelatih",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.secondary,
                    fontWeight = FontWeight.Bold,
                  )
                }
              }
            }
            IconButton(
              onClick = { onOpenGuide(item) },
              modifier = Modifier.testTag("workout_guide_btn_${item.guide.id}"),
            ) {
              Icon(
                Icons.Rounded.Info,
                contentDescription = "Panduan gerakan ${item.guide.name}",
                tint = MaterialTheme.colorScheme.primary,
              )
            }
          }

          Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically,
          ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
              IconButton(
                onClick = { onDecrementSet(item.guide.id) },
                enabled = doneSets > 0,
              ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Kurangi set")
              }
              Text(
                text = "$doneSets / ${item.sets} Set",
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold,
              )
            }

            Button(
              onClick = { onCompleteOneSet(item) },
              enabled = !allDone,
              shape = RoundedCornerShape(12.dp),
              modifier = Modifier.height(48.dp).testTag("complete_set_btn_${item.guide.id}"),
            ) {
              Icon(
                imageVector = if (allDone) Icons.Rounded.CheckCircle else Icons.Rounded.Add,
                contentDescription = null,
              )
              Spacer(Modifier.width(6.dp))
              Text(if (allDone) "Selesai" else "Selesai 1 Set")
            }
          }
        }
      }
    }

    item {
      Button(
        onClick = onProceedToCooldown,
        colors =
          ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.secondary,
            contentColor = MaterialTheme.colorScheme.onSecondary,
          ),
        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("proceed_cooldown_btn"),
        shape = RoundedCornerShape(16.dp),
      ) {
        Icon(Icons.Rounded.SelfImprovement, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text("Lanjut ke Pendinginan 5 Menit", fontWeight = FontWeight.Bold)
      }
    }
  }
}

@Composable
private fun SessionResultView(
  isPainStop: Boolean,
  painNote: String,
  onDone: () -> Unit,
) {
  Column(
    modifier = Modifier.fillMaxSize().padding(vertical = 24.dp),
    verticalArrangement = Arrangement.Center,
    horizontalAlignment = Alignment.CenterHorizontally,
  ) {
    Card(
      shape = RoundedCornerShape(24.dp),
      colors =
        CardDefaults.cardColors(
          containerColor =
            if (isPainStop) MaterialTheme.colorScheme.errorContainer
            else MaterialTheme.colorScheme.primaryContainer
        ),
    ) {
      Column(
        modifier = Modifier.fillMaxWidth().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp),
      ) {
        Icon(
          imageVector =
            if (isPainStop) Icons.Rounded.FavoriteBorder else Icons.Rounded.CheckCircle,
          contentDescription = null,
          modifier = Modifier.size(56.dp),
          tint =
            if (isPainStop) MaterialTheme.colorScheme.error
            else MaterialTheme.colorScheme.primary,
        )
        Text(
          text =
            if (isPainStop) "Latihan Dihentikan untuk Keselamatan"
            else "Latihan Selesai! Hebat!",
          style = MaterialTheme.typography.headlineSmall,
          fontWeight = FontWeight.Bold,
          textAlign = TextAlign.Center,
        )
        Text(
          text =
            if (isPainStop) {
              "Catatan: \"$painNote\".\n\nSaran istirahat: Hentikan aktivitas berat, minum air putih, kompres area yang nyeri bila perlu, dan istirahat penuh 1–2 hari. Konsultasikan ke tenaga medis jika nyeri berlanjut."
            } else {
              "Catatan latihan telah disimpan ke Riwayat Latihan. Minum air yang cukup dan berikan jeda 1 hari sebelum sesi berat berikutnya."
            },
          style = MaterialTheme.typography.bodyMedium,
          textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(4.dp))
        Button(
          onClick = onDone,
          modifier = Modifier.fillMaxWidth().height(50.dp).testTag("session_done_btn"),
          shape = RoundedCornerShape(14.dp),
        ) {
          Text("Kembali ke Menu Latihan", fontWeight = FontWeight.Bold)
        }
      }
    }
  }
}

@Composable
private fun ManualWorkoutLogDialog(
  defaultExercise: String,
  onDismiss: () -> Unit,
  onSave: (String, Int, Int, Int, Boolean, String) -> Unit,
) {
  var name by remember { mutableStateOf(defaultExercise) }
  var setsText by remember { mutableStateOf("3") }
  var repsText by remember { mutableStateOf("10") }
  var durationText by remember { mutableStateOf("20") }
  var hasPain by remember { mutableStateOf(false) }
  var painNote by remember { mutableStateOf("") }

  AlertDialog(
    onDismissRequest = onDismiss,
    title = { Text("Catat Latihan Harian") },
    text = {
      Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        OutlinedTextField(
          value = name,
          onValueChange = { name = it },
          label = { Text("Nama Latihan") },
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
          OutlinedTextField(
            value = setsText,
            onValueChange = { setsText = it.filter(Char::isDigit) },
            label = { Text("Jumlah Set") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
          OutlinedTextField(
            value = repsText,
            onValueChange = { repsText = it.filter(Char::isDigit) },
            label = { Text("Repetisi/Set") },
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            singleLine = true,
            modifier = Modifier.weight(1f),
          )
        }
        OutlinedTextField(
          value = durationText,
          onValueChange = { durationText = it.filter(Char::isDigit) },
          label = { Text("Durasi (menit)") },
          keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
          singleLine = true,
          modifier = Modifier.fillMaxWidth(),
        )
        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.SpaceBetween,
          verticalAlignment = Alignment.CenterVertically,
        ) {
          Text("Ada rasa nyeri?", style = MaterialTheme.typography.bodyMedium)
          Switch(checked = hasPain, onCheckedChange = { hasPain = it })
        }
        if (hasPain) {
          OutlinedTextField(
            value = painNote,
            onValueChange = { painNote = it },
            label = { Text("Catatan rasa nyeri") },
            modifier = Modifier.fillMaxWidth(),
          )
        }
      }
    },
    confirmButton = {
      Button(
        onClick = {
          onSave(
            name.ifBlank { "Latihan Harian" },
            setsText.toIntOrNull() ?: 3,
            repsText.toIntOrNull() ?: 10,
            durationText.toIntOrNull() ?: 20,
            hasPain,
            painNote,
          )
        }
      ) {
        Text("Simpan Catatan")
      }
    },
    dismissButton = {
      TextButton(onClick = onDismiss) { Text("Batal") }
    },
  )
}

private fun formatSeconds(totalSeconds: Int): String {
  val safe = totalSeconds.coerceAtLeast(0)
  val mins = safe / 60
  val secs = safe % 60
  return String.format(Locale.getDefault(), "%02d:%02d", mins, secs)
}
