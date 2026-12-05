package com.example.domain.model

enum class WorkoutLocation(val label: String, val shortLabel: String) {
  RUMAH("Di Rumah", "Rumah"),
  GYM("Di Gym", "Gym"),
}

enum class MuscleTarget(val label: String) {
  KAKI("Kaki"),
  PERUT("Perut"),
  LENGAN("Lengan"),
  DADA("Dada"),
  PUNGGUNG("Punggung"),
  BAHU("Bahu"),
  SELURUH_TUBUH("Seluruh Tubuh"),
}

enum class FitnessLevel(val label: String, val description: String) {
  PEMULA("Pemula", "Fokus teknik & gerakan dasar yang aman"),
  MENENGAH("Menengah", "Volume sedang untuk kekuatan stabil"),
  LANJUT("Lanjut", "Repetisi lebih tinggi untuk daya tahan"),
}

enum class BodyWeightStatus(val label: String) {
  KURANG("Berat Badan Kurang"),
  IDEAL("Ideal / Proporsional"),
  BERLEBIH("Berat Badan Berlebih"),
  OBESITAS("Perlu Penurunan Berat Badan"),
}

enum class NutritionGoal(val label: String) {
  BULKING("Perlu Bulking Sehat"),
  MAINTENANCE("Pertahankan (Ideal)"),
  DIET_SEHAT("Perlu Diet Sehat / Defisit Ringan"),
}

data class BodyAnalysis(
  val bmi: Float,
  val idealWeightMinKg: Int,
  val idealWeightMaxKg: Int,
  val status: BodyWeightStatus,
  val isIdeal: Boolean,
  val nutritionGoal: NutritionGoal,
  val summaryTitle: String,
  val statusExplanation: String,
  val nutritionAdvice: String,
)

enum class ExercisePoseType {
  PUSH_UP,
  SQUAT,
  PLANK,
  LUNGES,
  SIT_UP,
  PULL_UP,
  PIKE_PUSH_UP,
  TRICEP_DIP,
  SUPERMAN_HOLD,
  LEG_PRESS,
  CHEST_PRESS_MACHINE,
  LAT_PULLDOWN,
  SEATED_ROW,
  SHOULDER_PRESS_MACHINE,
  CABLE_CRUNCH,
  DUMBBELL_CURL,
  BARBELL_SQUAT,
  BARBELL_BENCH,
  BARBELL_ROW,
}

data class UserProfile(
  val heightCm: Int = 165,
  val weightKg: Int = 55,
  val ageYears: Int = 20,
  val location: WorkoutLocation = WorkoutLocation.RUMAH,
  val hasPullUpBar: Boolean = true,
  val targetMuscle: MuscleTarget = MuscleTarget.SELURUH_TUBUH,
  val level: FitnessLevel = FitnessLevel.PEMULA,
  val weeklyTargetDays: Int = 3,
  val restTimerSeconds: Int = 75,
  val isOnboarded: Boolean = false,
) {
  val isUnder17: Boolean
    get() = ageYears < 17

  val isUnder45Kg: Boolean
    get() = weightKg < 45

  val needsLightSafetyPlan: Boolean
    get() = isUnder17 || isUnder45Kg

  val bmi: Float
    get() {
      val hMeters = (heightCm.coerceAtLeast(100)) / 100f
      return weightKg / (hMeters * hMeters)
    }
}

data class ReminderSettings(
  val enabled: Boolean = false,
  val hour: Int = 7,
  val minute: Int = 0,
)

data class ExerciseGuide(
  val id: String,
  val name: String,
  val muscleTargets: List<MuscleTarget>,
  val supportedLocations: Set<WorkoutLocation>,
  val isBarbell: Boolean = false,
  val requiresPullUpBar: Boolean = false,
  val isIsometricSeconds: Boolean = false,
  val poseType: ExercisePoseType,
  val shortDescription: String,
  val steps: List<String>,
  val breathingTip: String,
  val safetyNote: String? = null,
)

data class RecommendedExercise(
  val guide: ExerciseGuide,
  val sets: Int,
  val repsOrSeconds: Int,
  val repRangeLabel: String,
  val restSeconds: Int,
  val badgeNote: String? = null,
)

data class WarmupCooldownStep(
  val title: String,
  val durationSeconds: Int,
  val instruction: String,
)

data class ScheduledDayPlan(
  val dayNumber: Int,
  val dayName: String,
  val isRestDay: Boolean,
  val focusTitle: String,
  val focusDescription: String,
  val estimatedMinutes: Int,
  val restBetweenSetsSeconds: Int,
  val exercises: List<RecommendedExercise>,
)

data class WeeklyWorkoutSchedule(
  val daysPerWeek: Int,
  val location: WorkoutLocation,
  val level: FitnessLevel,
  val bodyAnalysis: BodyAnalysis,
  val days: List<ScheduledDayPlan>,
)
