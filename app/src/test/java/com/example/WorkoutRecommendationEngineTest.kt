package com.example

import com.example.domain.engine.WorkoutRecommendationEngine
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class WorkoutRecommendationEngineTest {

  @Test
  fun under17_getsLightRepetitionsAndSafeBasicExercises() {
    val profile =
      UserProfile(
        heightCm = 160,
        weightKg = 52,
        ageYears = 15,
        location = WorkoutLocation.RUMAH,
        targetMuscle = MuscleTarget.KAKI,
        level = FitnessLevel.LANJUT,
      )
    val recs = WorkoutRecommendationEngine.recommendExercises(profile)
    assertTrue(profile.needsLightSafetyPlan)
    assertTrue(recs.isNotEmpty())
    recs.forEach { rec ->
      assertTrue(rec.repsOrSeconds in 8..12 || rec.guide.isIsometricSeconds)
      assertTrue(rec.repRangeLabel.contains("8–12"))
    }
  }

  @Test
  fun under45Kg_triggersNutritionAndLightPlan() {
    val profile =
      UserProfile(
        heightCm = 155,
        weightKg = 42,
        ageYears = 21,
        location = WorkoutLocation.RUMAH,
        targetMuscle = MuscleTarget.PERUT,
        level = FitnessLevel.PEMULA,
      )
    assertTrue(profile.isUnder45Kg)
    assertTrue(profile.needsLightSafetyPlan)
    val recs = WorkoutRecommendationEngine.recommendExercises(profile)
    assertTrue(recs.any { it.guide.id == "plank" })
    assertTrue(recs.any { it.guide.id == "sit_up" })
  }

  @Test
  fun homeMode_respectsPullUpBarToggle() {
    val withBar =
      UserProfile(
        location = WorkoutLocation.RUMAH,
        hasPullUpBar = true,
        targetMuscle = MuscleTarget.PUNGGUNG,
      )
    val withoutBar = withBar.copy(hasPullUpBar = false)

    assertTrue(
      WorkoutRecommendationEngine.recommendExercises(withBar).any { it.guide.id == "pull_up" }
    )
    assertFalse(
      WorkoutRecommendationEngine.recommendExercises(withoutBar).any { it.guide.id == "pull_up" }
    )
  }

  @Test
  fun gymMode_barbellAlwaysIncludesCoachWarning() {
    val gymLegProfile =
      UserProfile(
        ageYears = 24,
        weightKg = 68,
        location = WorkoutLocation.GYM,
        targetMuscle = MuscleTarget.KAKI,
      )
    val recs = WorkoutRecommendationEngine.recommendExercises(gymLegProfile)
    val barbells = recs.filter { it.guide.isBarbell }
    assertTrue(barbells.isNotEmpty())
    barbells.forEach { rec ->
      assertTrue(rec.badgeNote?.contains("pelatih", ignoreCase = true) == true)
    }
  }

  @Test
  fun warmupAndCooldownAreFiveMinutesEach() {
    val warmupTotal = WorkoutRecommendationEngine.generateWarmup().sumOf { it.durationSeconds }
    val cooldownTotal = WorkoutRecommendationEngine.generateCooldown().sumOf { it.durationSeconds }
    assertEquals(300, warmupTotal)
    assertEquals(300, cooldownTotal)
  }

  @Test
  fun bodyAnalysisDetectsBulkingIdealAndDiet() {
    val thinProfile = UserProfile(heightCm = 170, weightKg = 46, ageYears = 20)
    val idealProfile = UserProfile(heightCm = 170, weightKg = 63, ageYears = 20)
    val heavyProfile = UserProfile(heightCm = 170, weightKg = 82, ageYears = 20)

    val thinAnalysis = WorkoutRecommendationEngine.analyzeBodyCondition(thinProfile)
    val idealAnalysis = WorkoutRecommendationEngine.analyzeBodyCondition(idealProfile)
    val heavyAnalysis = WorkoutRecommendationEngine.analyzeBodyCondition(heavyProfile)

    assertEquals(com.example.domain.model.NutritionGoal.BULKING, thinAnalysis.nutritionGoal)
    assertEquals(com.example.domain.model.NutritionGoal.MAINTENANCE, idealAnalysis.nutritionGoal)
    assertTrue(idealAnalysis.isIdeal)
    assertEquals(com.example.domain.model.NutritionGoal.DIET_SEHAT, heavyAnalysis.nutritionGoal)
  }

  @Test
  fun weeklyScheduleSupportsThreeAndFourWorkoutsWithRestDays() {
    val profile3x =
      UserProfile(
        heightCm = 168,
        weightKg = 60,
        ageYears = 21,
        location = WorkoutLocation.RUMAH,
        weeklyTargetDays = 3,
      )
    val schedule3x = WorkoutRecommendationEngine.generateWeeklySchedule(profile3x)
    assertEquals(7, schedule3x.days.size)
    assertEquals(3, schedule3x.days.count { !it.isRestDay })
    assertEquals(4, schedule3x.days.count { it.isRestDay })

    val profile4xGym = profile3x.copy(weeklyTargetDays = 4, location = WorkoutLocation.GYM)
    val schedule4x = WorkoutRecommendationEngine.generateWeeklySchedule(profile4xGym)
    assertEquals(7, schedule4x.days.size)
    assertEquals(4, schedule4x.days.count { !it.isRestDay })
    assertEquals(3, schedule4x.days.count { it.isRestDay })

    val exportedText =
      com.example.domain.export.ScheduleExporter.formatScheduleAsText(profile4xGym, schedule4x)
    assertTrue(exportedText.contains("4x/Minggu"))
    assertTrue(exportedText.contains("Di Gym"))
    assertTrue(exportedText.contains("ISTIRAHAT"))
  }
}
