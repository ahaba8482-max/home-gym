package com.example.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.ReminderSettings
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.homeGymDataStore: DataStore<Preferences> by
  preferencesDataStore(name = "home_gym_prefs")

class UserPreferencesRepository(private val context: Context) {

  private object Keys {
    val HEIGHT_CM = intPreferencesKey("height_cm")
    val WEIGHT_KG = intPreferencesKey("weight_kg")
    val AGE_YEARS = intPreferencesKey("age_years")
    val LOCATION = stringPreferencesKey("location")
    val HAS_PULL_UP_BAR = booleanPreferencesKey("has_pull_up_bar")
    val TARGET_MUSCLE = stringPreferencesKey("target_muscle")
    val LEVEL = stringPreferencesKey("level")
    val WEEKLY_TARGET_DAYS = intPreferencesKey("weekly_target_days")
    val REST_TIMER_SECONDS = intPreferencesKey("rest_timer_seconds")
    val IS_ONBOARDED = booleanPreferencesKey("is_onboarded")
    val REMINDER_ENABLED = booleanPreferencesKey("reminder_enabled")
    val REMINDER_HOUR = intPreferencesKey("reminder_hour")
    val REMINDER_MINUTE = intPreferencesKey("reminder_minute")
  }

  val userProfileFlow: Flow<UserProfile> =
    context.homeGymDataStore.data.map { prefs ->
      UserProfile(
        heightCm = prefs[Keys.HEIGHT_CM] ?: 165,
        weightKg = prefs[Keys.WEIGHT_KG] ?: 55,
        ageYears = prefs[Keys.AGE_YEARS] ?: 20,
        location =
          prefs[Keys.LOCATION]?.let { runCatching { WorkoutLocation.valueOf(it) }.getOrNull() }
            ?: WorkoutLocation.RUMAH,
        hasPullUpBar = prefs[Keys.HAS_PULL_UP_BAR] ?: true,
        targetMuscle =
          prefs[Keys.TARGET_MUSCLE]?.let { runCatching { MuscleTarget.valueOf(it) }.getOrNull() }
            ?: MuscleTarget.SELURUH_TUBUH,
        level =
          prefs[Keys.LEVEL]?.let { runCatching { FitnessLevel.valueOf(it) }.getOrNull() }
            ?: FitnessLevel.PEMULA,
        weeklyTargetDays = (prefs[Keys.WEEKLY_TARGET_DAYS] ?: 3).coerceIn(2, 4),
        restTimerSeconds = (prefs[Keys.REST_TIMER_SECONDS] ?: 75).coerceIn(60, 90),
        isOnboarded = prefs[Keys.IS_ONBOARDED] ?: false,
      )
    }

  val reminderSettingsFlow: Flow<ReminderSettings> =
    context.homeGymDataStore.data.map { prefs ->
      ReminderSettings(
        enabled = prefs[Keys.REMINDER_ENABLED] ?: false,
        hour = (prefs[Keys.REMINDER_HOUR] ?: 7).coerceIn(0, 23),
        minute = (prefs[Keys.REMINDER_MINUTE] ?: 0).coerceIn(0, 59),
      )
    }

  suspend fun saveUserProfile(profile: UserProfile) {
    context.homeGymDataStore.edit { prefs ->
      prefs[Keys.HEIGHT_CM] = profile.heightCm.coerceIn(100, 230)
      prefs[Keys.WEIGHT_KG] = profile.weightKg.coerceIn(25, 220)
      prefs[Keys.AGE_YEARS] = profile.ageYears.coerceIn(10, 90)
      prefs[Keys.LOCATION] = profile.location.name
      prefs[Keys.HAS_PULL_UP_BAR] = profile.hasPullUpBar
      prefs[Keys.TARGET_MUSCLE] = profile.targetMuscle.name
      prefs[Keys.LEVEL] = profile.level.name
      prefs[Keys.WEEKLY_TARGET_DAYS] = profile.weeklyTargetDays.coerceIn(2, 4)
      prefs[Keys.REST_TIMER_SECONDS] = profile.restTimerSeconds.coerceIn(60, 90)
      prefs[Keys.IS_ONBOARDED] = profile.isOnboarded
    }
  }

  suspend fun updateWeeklyTargetDays(days: Int) {
    context.homeGymDataStore.edit { prefs ->
      prefs[Keys.WEEKLY_TARGET_DAYS] = days.coerceIn(2, 4)
    }
  }

  suspend fun updateLocation(location: WorkoutLocation) {
    context.homeGymDataStore.edit { prefs -> prefs[Keys.LOCATION] = location.name }
  }

  suspend fun updateTargetMuscle(muscle: MuscleTarget) {
    context.homeGymDataStore.edit { prefs -> prefs[Keys.TARGET_MUSCLE] = muscle.name }
  }

  suspend fun updateLevel(level: FitnessLevel) {
    context.homeGymDataStore.edit { prefs -> prefs[Keys.LEVEL] = level.name }
  }

  suspend fun updateRestTimerSeconds(seconds: Int) {
    context.homeGymDataStore.edit { prefs ->
      prefs[Keys.REST_TIMER_SECONDS] = seconds.coerceIn(60, 90)
    }
  }

  suspend fun saveReminderSettings(settings: ReminderSettings) {
    context.homeGymDataStore.edit { prefs ->
      prefs[Keys.REMINDER_ENABLED] = settings.enabled
      prefs[Keys.REMINDER_HOUR] = settings.hour.coerceIn(0, 23)
      prefs[Keys.REMINDER_MINUTE] = settings.minute.coerceIn(0, 59)
    }
  }
}
