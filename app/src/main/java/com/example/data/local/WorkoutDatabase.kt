package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
  @PrimaryKey(autoGenerate = true) val id: Long = 0,
  val timestampMillis: Long,
  val dateKey: String,
  val location: String,
  val targetMuscle: String,
  val level: String,
  val totalExercises: Int,
  val completedSets: Int,
  val totalReps: Int,
  val durationMinutes: Int,
  val warmupDone: Boolean,
  val cooldownDone: Boolean,
  val stoppedDueToPain: Boolean,
  val painNotes: String = "",
  val summaryText: String,
)

@Dao
interface WorkoutDao {
  @Query("SELECT * FROM workout_logs ORDER BY timestampMillis DESC")
  fun observeAllLogs(): Flow<List<WorkoutLogEntity>>

  @Query("SELECT * FROM workout_logs WHERE timestampMillis >= :sinceMillis ORDER BY timestampMillis DESC")
  fun observeLogsSince(sinceMillis: Long): Flow<List<WorkoutLogEntity>>

  @Insert(onConflict = OnConflictStrategy.REPLACE)
  suspend fun insertLog(log: WorkoutLogEntity): Long

  @Query("DELETE FROM workout_logs WHERE id = :id")
  suspend fun deleteLogById(id: Long)
}

@Database(entities = [WorkoutLogEntity::class], version = 1, exportSchema = false)
abstract class AppDatabase : RoomDatabase() {
  abstract fun workoutDao(): WorkoutDao

  companion object {
    @Volatile
    private var INSTANCE: AppDatabase? = null

    fun getInstance(context: Context): AppDatabase {
      return INSTANCE
        ?: synchronized(this) {
          INSTANCE
            ?: Room.databaseBuilder(
                context.applicationContext,
                AppDatabase::class.java,
                "home_gym_offline.db",
              )
              .build()
              .also { INSTANCE = it }
        }
    }
  }
}
