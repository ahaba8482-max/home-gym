package com.example.data.repository

import com.example.data.local.UserPreferencesRepository
import com.example.data.local.WorkoutDao
import com.example.data.local.WorkoutLogEntity
import com.example.domain.model.FitnessLevel
import com.example.domain.model.MuscleTarget
import com.example.domain.model.ReminderSettings
import com.example.domain.model.UserProfile
import com.example.domain.model.WorkoutLocation
import kotlinx.coroutines.flow.Flow

class WorkoutRepository(
  private val workoutDao: WorkoutDao,
  private val prefsRepo: UserPreferencesRepository,
) {
  val allWorkoutLogs: Flow<List<WorkoutLogEntity>> = workoutDao.observeAllLogs()
  val userProfile: Flow<UserProfile> = prefsRepo.userProfileFlow
  val reminderSettings: Flow<ReminderSettings> = prefsRepo.reminderSettingsFlow

  suspend fun insertWorkoutLog(log: WorkoutLogEntity): Long = workoutDao.insertLog(log)

  suspend fun deleteWorkoutLog(id: Long) = workoutDao.deleteLogById(id)

  suspend fun saveUserProfile(profile: UserProfile) = prefsRepo.saveUserProfile(profile)

  suspend fun updateLocation(location: WorkoutLocation) = prefsRepo.updateLocation(location)

  suspend fun updateTargetMuscle(muscle: MuscleTarget) = prefsRepo.updateTargetMuscle(muscle)

  suspend fun updateLevel(level: FitnessLevel) = prefsRepo.updateLevel(level)

  suspend fun updateWeeklyTargetDays(days: Int) = prefsRepo.updateWeeklyTargetDays(days)

  suspend fun updateRestTimerSeconds(seconds: Int) = prefsRepo.updateRestTimerSeconds(seconds)

  suspend fun saveReminderSettings(settings: ReminderSettings) =
    prefsRepo.saveReminderSettings(settings)
}
