package com.example.ui.viewmodel

import android.app.Application
import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WorkoutLogEntity
import com.example.data.repository.WorkoutRepository
import com.example.domain.engine.WorkoutRecommendationEngine
import com.example.domain.model.BodyAnalysis
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.RecommendedExercise
import com.example.domain.model.ReminderSettings
import com.example.domain.model.ScheduledDayPlan
import com.example.domain.model.UserProfile
import com.example.domain.model.WarmupCooldownStep
import com.example.domain.model.WeeklyWorkoutSchedule
import com.example.domain.model.WorkoutLocation
import com.example.notification.ReminderScheduler
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class WorkoutPhase {
  IDLE,
  WARMUP,
  EXERCISES,
  COOLDOWN,
  COMPLETED,
  PAIN_STOPPED,
}

data class DailyChartPoint(
  val dayLabel: String,
  val dateKey: String,
  val totalSets: Int,
  val sessionsCount: Int,
)

data class WeeklyProgressSummary(
  val sessionsThisWeek: Int,
  val weeklyTarget: Int,
  val totalSetsAllTime: Int,
  val totalRepsAllTime: Int,
  val trainedToday: Boolean,
  val trainedYesterday: Boolean,
  val shouldRestToday: Boolean,
  val last7DaysChart: List<DailyChartPoint>,
)

data class ActiveWorkoutState(
  val phase: WorkoutPhase = WorkoutPhase.IDLE,
  val warmupSteps: List<WarmupCooldownStep> = WorkoutRecommendationEngine.generateWarmup(),
  val cooldownSteps: List<WarmupCooldownStep> = WorkoutRecommendationEngine.generateCooldown(),
  val warmupSecondsRemaining: Int = 300,
  val warmupRunning: Boolean = false,
  val warmupDone: Boolean = false,
  val cooldownSecondsRemaining: Int = 300,
  val cooldownRunning: Boolean = false,
  val cooldownDone: Boolean = false,
  val completedSetsByExerciseId: Map<String, Int> = emptyMap(),
  val restSecondsRemaining: Int = 0,
  val restTotalSeconds: Int = 75,
  val restRunning: Boolean = false,
  val sessionStartedAtMillis: Long = 0L,
  val lastPainNote: String = "",
) {
  val currentWarmupStepIndex: Int
    get() {
      val elapsed = (300 - warmupSecondsRemaining).coerceIn(0, 299)
      return (elapsed / 60).coerceIn(0, (warmupSteps.size - 1).coerceAtLeast(0))
    }

  val currentCooldownStepIndex: Int
    get() {
      val elapsed = (300 - cooldownSecondsRemaining).coerceIn(0, 299)
      return (elapsed / 60).coerceIn(0, (cooldownSteps.size - 1).coerceAtLeast(0))
    }
}

class HomeGymViewModel(application: Application) : AndroidViewModel(application) {

  private val repository: WorkoutRepository

  init {
    val db = AppDatabase.getInstance(application)
    val prefs = UserPreferencesRepository(application)
    repository = WorkoutRepository(db.workoutDao(), prefs)
  }

  val userProfile: StateFlow<UserProfile?> =
    repository.userProfile.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = null,
    )

  val reminderSettings: StateFlow<ReminderSettings> =
    repository.reminderSettings.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = ReminderSettings(),
    )

  val workoutLogs: StateFlow<List<WorkoutLogEntity>> =
    repository.allWorkoutLogs.stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5000),
      initialValue = emptyList(),
    )

  val recommendedExercises: StateFlow<List<RecommendedExercise>> =
    combine(userProfile) { (profile) ->
        WorkoutRecommendationEngine.recommendExercises(profile ?: UserProfile())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutRecommendationEngine.recommendExercises(UserProfile()),
      )

  val bodyAnalysis: StateFlow<BodyAnalysis> =
    combine(userProfile) { (profile) ->
        WorkoutRecommendationEngine.analyzeBodyCondition(profile ?: UserProfile())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutRecommendationEngine.analyzeBodyCondition(UserProfile()),
      )

  val weeklySchedule: StateFlow<WeeklyWorkoutSchedule> =
    combine(userProfile) { (profile) ->
        WorkoutRecommendationEngine.generateWeeklySchedule(profile ?: UserProfile())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutRecommendationEngine.generateWeeklySchedule(UserProfile()),
      )

  private val _scheduledDayExercises = MutableStateFlow<List<RecommendedExercise>?>(null)
  private val _scheduledDayLabel = MutableStateFlow<String?>(null)

  val activeWorkoutExercises: StateFlow<List<RecommendedExercise>> =
    combine(_scheduledDayExercises, recommendedExercises) { scheduled, defaultRecs ->
        scheduled ?: defaultRecs
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = WorkoutRecommendationEngine.recommendExercises(UserProfile()),
      )

  val activeWorkoutLabel: StateFlow<String?> = _scheduledDayLabel.asStateFlow()

  val weeklyProgress: StateFlow<WeeklyProgressSummary> =
    combine(workoutLogs, userProfile) { logs, profile ->
        computeWeeklyProgress(logs, profile ?: UserProfile())
      }
      .stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue =
          WeeklyProgressSummary(
            sessionsThisWeek = 0,
            weeklyTarget = 3,
            totalSetsAllTime = 0,
            totalRepsAllTime = 0,
            trainedToday = false,
            trainedYesterday = false,
            shouldRestToday = false,
            last7DaysChart = emptyList(),
          ),
      )

  private val _workoutState = MutableStateFlow(ActiveWorkoutState())
  val workoutState: StateFlow<ActiveWorkoutState> = _workoutState.asStateFlow()

  private var phaseTimerJob: Job? = null
  private var restTimerJob: Job? = null

  fun saveUserProfile(profile: UserProfile) {
    viewModelScope.launch { repository.saveUserProfile(profile) }
  }

  fun updateLocation(location: WorkoutLocation) {
    viewModelScope.launch { repository.updateLocation(location) }
  }

  fun updateTargetMuscle(muscle: MuscleTarget) {
    viewModelScope.launch { repository.updateTargetMuscle(muscle) }
  }

  fun updateLevel(level: FitnessLevel) {
    viewModelScope.launch { repository.updateLevel(level) }
  }

  fun updateWeeklyTargetDays(days: Int) {
    viewModelScope.launch { repository.updateWeeklyTargetDays(days) }
  }

  fun updateRestTimerSeconds(seconds: Int) {
    viewModelScope.launch {
      repository.updateRestTimerSeconds(seconds)
      _workoutState.update { state ->
        if (!state.restRunning) state.copy(restTotalSeconds = seconds.coerceIn(60, 90)) else state
      }
    }
  }

  fun updateReminder(enabled: Boolean, hour: Int, minute: Int) {
    viewModelScope.launch {
      val settings = ReminderSettings(enabled = enabled, hour = hour, minute = minute)
      repository.saveReminderSettings(settings)
      val appCtx = getApplication<Application>()
      if (enabled) {
        ReminderScheduler.scheduleDailyReminder(appCtx, hour, minute)
      } else {
        ReminderScheduler.cancelReminder(appCtx)
      }
    }
  }

  fun sendTestNotification() {
    ReminderScheduler.showWorkoutNotification(getApplication(), isTest = true)
  }

  fun startWorkoutSession() {
    _scheduledDayExercises.value = null
    _scheduledDayLabel.value = null
    launchSessionState()
  }

  fun startScheduledDayWorkout(dayPlan: ScheduledDayPlan) {
    if (dayPlan.isRestDay || dayPlan.exercises.isEmpty()) return
    _scheduledDayExercises.value = dayPlan.exercises
    _scheduledDayLabel.value = "${dayPlan.dayName}: ${dayPlan.focusTitle}"
    launchSessionState()
  }

  private fun launchSessionState() {
    phaseTimerJob?.cancel()
    restTimerJob?.cancel()
    val profile = userProfile.value ?: UserProfile()
    _workoutState.value =
      ActiveWorkoutState(
        phase = WorkoutPhase.WARMUP,
        warmupSecondsRemaining = 300,
        warmupRunning = true,
        warmupDone = false,
        cooldownSecondsRemaining = 300,
        cooldownRunning = false,
        cooldownDone = false,
        completedSetsByExerciseId = emptyMap(),
        restSecondsRemaining = 0,
        restTotalSeconds = profile.restTimerSeconds.coerceIn(60, 90),
        restRunning = false,
        sessionStartedAtMillis = System.currentTimeMillis(),
      )
    startPhaseCountdown()
  }

  fun togglePhaseTimer() {
    val current = _workoutState.value
    when (current.phase) {
      WorkoutPhase.WARMUP -> {
        val nextRunning = !current.warmupRunning
        _workoutState.update { it.copy(warmupRunning = nextRunning) }
        if (nextRunning) startPhaseCountdown() else phaseTimerJob?.cancel()
      }
      WorkoutPhase.COOLDOWN -> {
        val nextRunning = !current.cooldownRunning
        _workoutState.update { it.copy(cooldownRunning = nextRunning) }
        if (nextRunning) startPhaseCountdown() else phaseTimerJob?.cancel()
      }
      else -> Unit
    }
  }

  fun skipWarmupToExercises() {
    phaseTimerJob?.cancel()
    _workoutState.update {
      it.copy(phase = WorkoutPhase.EXERCISES, warmupRunning = false, warmupDone = false)
    }
  }

  fun completeWarmupToExercises() {
    phaseTimerJob?.cancel()
    _workoutState.update {
      it.copy(
        phase = WorkoutPhase.EXERCISES,
        warmupSecondsRemaining = 0,
        warmupRunning = false,
        warmupDone = true,
      )
    }
  }

  fun completeOneSet(exercise: RecommendedExercise) {
    val current = _workoutState.value
    val done = current.completedSetsByExerciseId[exercise.guide.id] ?: 0
    if (done >= exercise.sets) return
    val nextDone = done + 1
    _workoutState.update {
      it.copy(
        completedSetsByExerciseId = it.completedSetsByExerciseId + (exercise.guide.id to nextDone)
      )
    }
    startRestTimer((userProfile.value ?: UserProfile()).restTimerSeconds.coerceIn(60, 90))
  }

  fun decrementSet(exerciseId: String) {
    val done = _workoutState.value.completedSetsByExerciseId[exerciseId] ?: 0
    if (done <= 0) return
    _workoutState.update {
      it.copy(completedSetsByExerciseId = it.completedSetsByExerciseId + (exerciseId to (done - 1)))
    }
  }

  fun startRestTimer(seconds: Int = (userProfile.value ?: UserProfile()).restTimerSeconds.coerceIn(60, 90)) {
    restTimerJob?.cancel()
    val clamped = seconds.coerceIn(60, 90)
    _workoutState.update {
      it.copy(restSecondsRemaining = clamped, restTotalSeconds = clamped, restRunning = true)
    }
    restTimerJob =
      viewModelScope.launch {
        while (_workoutState.value.restSecondsRemaining > 0 && _workoutState.value.restRunning) {
          delay(1000L)
          _workoutState.update { state ->
            val next = (state.restSecondsRemaining - 1).coerceAtLeast(0)
            state.copy(restSecondsRemaining = next, restRunning = next > 0)
          }
        }
        if (_workoutState.value.restSecondsRemaining == 0) {
          vibrateBriefly()
        }
      }
  }

  fun adjustRestTimer(deltaSeconds: Int) {
    _workoutState.update { state ->
      val next = (state.restSecondsRemaining + deltaSeconds).coerceIn(0, 180)
      val nextTotal = maxOf(state.restTotalSeconds, next)
      state.copy(restSecondsRemaining = next, restTotalSeconds = nextTotal, restRunning = next > 0)
    }
  }

  fun skipRestTimer() {
    restTimerJob?.cancel()
    _workoutState.update { it.copy(restSecondsRemaining = 0, restRunning = false) }
  }

  fun proceedToCooldown() {
    restTimerJob?.cancel()
    phaseTimerJob?.cancel()
    _workoutState.update {
      it.copy(
        phase = WorkoutPhase.COOLDOWN,
        cooldownSecondsRemaining = 300,
        cooldownRunning = true,
        restRunning = false,
        restSecondsRemaining = 0,
      )
    }
    startPhaseCountdown()
  }

  fun finishWorkoutAfterCooldown(cooldownCompleted: Boolean) {
    phaseTimerJob?.cancel()
    restTimerJob?.cancel()
    _workoutState.update {
      it.copy(
        cooldownRunning = false,
        cooldownDone = cooldownCompleted,
        phase = WorkoutPhase.COMPLETED,
      )
    }
    saveActiveSessionLog(stoppedDueToPain = false, painNotes = "", cooldownDone = cooldownCompleted)
  }

  fun stopWorkoutDueToPain(painNotes: String) {
    phaseTimerJob?.cancel()
    restTimerJob?.cancel()
    val cleanedNote = painNotes.trim().ifEmpty { "Rasa nyeri atau tidak nyaman saat latihan" }
    _workoutState.update {
      it.copy(
        phase = WorkoutPhase.PAIN_STOPPED,
        warmupRunning = false,
        cooldownRunning = false,
        restRunning = false,
        lastPainNote = cleanedNote,
      )
    }
    saveActiveSessionLog(
      stoppedDueToPain = true,
      painNotes = cleanedNote,
      cooldownDone = false,
    )
  }

  fun resetWorkoutToIdle() {
    phaseTimerJob?.cancel()
    restTimerJob?.cancel()
    _scheduledDayExercises.value = null
    _scheduledDayLabel.value = null
    _workoutState.value =
      ActiveWorkoutState(
        restTotalSeconds = (userProfile.value ?: UserProfile()).restTimerSeconds.coerceIn(60, 90)
      )
  }

  fun saveManualWorkoutLog(
    exerciseSummary: String,
    sets: Int,
    repsPerSet: Int,
    durationMinutes: Int,
    stoppedDueToPain: Boolean,
    painNotes: String,
  ) {
    val profile = userProfile.value ?: UserProfile()
    val now = System.currentTimeMillis()
    val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))
    val totalSets = sets.coerceAtLeast(1)
    val totalReps = totalSets * repsPerSet.coerceAtLeast(1)
    viewModelScope.launch {
      repository.insertWorkoutLog(
        WorkoutLogEntity(
          timestampMillis = now,
          dateKey = dateKey,
          location = profile.location.label,
          targetMuscle = profile.targetMuscle.label,
          level = profile.level.label,
          totalExercises = 1,
          completedSets = totalSets,
          totalReps = totalReps,
          durationMinutes = durationMinutes.coerceAtLeast(1),
          warmupDone = false,
          cooldownDone = false,
          stoppedDueToPain = stoppedDueToPain,
          painNotes = painNotes.trim(),
          summaryText = "$exerciseSummary (${totalSets}x$repsPerSet)",
        )
      )
    }
  }

  fun deleteWorkoutLog(id: Long) {
    viewModelScope.launch { repository.deleteWorkoutLog(id) }
  }

  private fun saveActiveSessionLog(
    stoppedDueToPain: Boolean,
    painNotes: String,
    cooldownDone: Boolean,
  ) {
    val state = _workoutState.value
    val profile = userProfile.value ?: UserProfile()
    val exercises = activeWorkoutExercises.value

    var completedSets = 0
    var totalReps = 0
    val summaryParts = mutableListOf<String>()

    exercises.forEach { rec ->
      val setsDone = state.completedSetsByExerciseId[rec.guide.id] ?: 0
      if (setsDone > 0) {
        completedSets += setsDone
        totalReps += if (rec.guide.isIsometricSeconds) setsDone else (setsDone * rec.repsOrSeconds)
        val unit = if (rec.guide.isIsometricSeconds) "${rec.repsOrSeconds}dtk" else "${rec.repsOrSeconds}"
        summaryParts += "${rec.guide.name} (${setsDone}x$unit)"
      }
    }

    val now = System.currentTimeMillis()
    val start = if (state.sessionStartedAtMillis > 0L) state.sessionStartedAtMillis else now
    val durationMinutes = (((now - start) / 60000L).toInt()).coerceAtLeast(1)
    val dateKey = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date(now))
    val summary =
      if (summaryParts.isNotEmpty()) {
        summaryParts.joinToString(", ")
      } else if (stoppedDueToPain) {
        "Dihentikan sebelum set selesai"
      } else {
        "Pemanasan & Pendinginan (${profile.targetMuscle.label})"
      }

    viewModelScope.launch {
      repository.insertWorkoutLog(
        WorkoutLogEntity(
          timestampMillis = now,
          dateKey = dateKey,
          location = profile.location.label,
          targetMuscle = profile.targetMuscle.label,
          level = profile.level.label,
          totalExercises = summaryParts.size.coerceAtLeast(if (stoppedDueToPain) 0 else 1),
          completedSets = completedSets,
          totalReps = totalReps,
          durationMinutes = durationMinutes,
          warmupDone = state.warmupDone,
          cooldownDone = cooldownDone,
          stoppedDueToPain = stoppedDueToPain,
          painNotes = painNotes,
          summaryText = summary,
        )
      )
    }
  }

  private fun startPhaseCountdown() {
    phaseTimerJob?.cancel()
    phaseTimerJob =
      viewModelScope.launch {
        while (true) {
          val state = _workoutState.value
          when (state.phase) {
            WorkoutPhase.WARMUP -> {
              if (!state.warmupRunning) break
              if (state.warmupSecondsRemaining <= 0) {
                vibrateBriefly()
                completeWarmupToExercises()
                break
              }
              delay(1000L)
              _workoutState.update {
                it.copy(warmupSecondsRemaining = (it.warmupSecondsRemaining - 1).coerceAtLeast(0))
              }
            }
            WorkoutPhase.COOLDOWN -> {
              if (!state.cooldownRunning) break
              if (state.cooldownSecondsRemaining <= 0) {
                vibrateBriefly()
                finishWorkoutAfterCooldown(cooldownCompleted = true)
                break
              }
              delay(1000L)
              _workoutState.update {
                it.copy(
                  cooldownSecondsRemaining = (it.cooldownSecondsRemaining - 1).coerceAtLeast(0)
                )
              }
            }
            else -> break
          }
        }
      }
  }

  private fun vibrateBriefly() {
    val context = getApplication<Application>()
    runCatching {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val manager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
        manager.defaultVibrator.vibrate(
          VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE)
        )
      } else {
        @Suppress("DEPRECATION")
        val vibrator = context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator.vibrate(VibrationEffect.createOneShot(250L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION")
          vibrator.vibrate(250L)
        }
      }
    }
  }

  private fun computeWeeklyProgress(
    logs: List<WorkoutLogEntity>,
    profile: UserProfile,
  ): WeeklyProgressSummary {
    val dateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val dayFmt = SimpleDateFormat("EEE", Locale("id", "ID"))

    val todayCal = Calendar.getInstance()
    val todayKey = dateFmt.format(todayCal.time)

    val yesterdayCal = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -1) }
    val yesterdayKey = dateFmt.format(yesterdayCal.time)

    val weekStartCal =
      Calendar.getInstance().apply {
        firstDayOfWeek = Calendar.MONDAY
        set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
      }
    val weekStartMillis = weekStartCal.timeInMillis

    val logsThisWeek = logs.filter { it.timestampMillis >= weekStartMillis && !it.stoppedDueToPain }
    val uniqueDaysThisWeek = logsThisWeek.map { it.dateKey }.distinct().size

    val trainedToday = logs.any { it.dateKey == todayKey && !it.stoppedDueToPain }
    val trainedYesterday = logs.any { it.dateKey == yesterdayKey && !it.stoppedDueToPain }
    val shouldRestToday = trainedToday || trainedYesterday

    val chartPoints =
      (6 downTo 0).map { offset ->
        val c = Calendar.getInstance().apply { add(Calendar.DAY_OF_YEAR, -offset) }
        val key = dateFmt.format(c.time)
        val label = dayFmt.format(c.time).take(3)
        val dayLogs = logs.filter { it.dateKey == key }
        DailyChartPoint(
          dayLabel = label,
          dateKey = key,
          totalSets = dayLogs.sumOf { it.completedSets },
          sessionsCount = dayLogs.size,
        )
      }

    return WeeklyProgressSummary(
      sessionsThisWeek = uniqueDaysThisWeek,
      weeklyTarget = profile.weeklyTargetDays,
      totalSetsAllTime = logs.sumOf { it.completedSets },
      totalRepsAllTime = logs.sumOf { it.totalReps },
      trainedToday = trainedToday,
      trainedYesterday = trainedYesterday,
      shouldRestToday = shouldRestToday,
      last7DaysChart = chartPoints,
    )
  }

  override fun onCleared() {
    phaseTimerJob?.cancel()
    restTimerJob?.cancel()
    super.onCleared()
  }
}
