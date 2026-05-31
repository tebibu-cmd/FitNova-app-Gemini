package com.example.data.dao

import androidx.room.*
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

@Dao
interface FitnessDao {

    // User Profile
    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    fun getUserProfileFlow(): Flow<UserProfileEntity?>

    @Query("SELECT * FROM user_profile WHERE id = 1 LIMIT 1")
    suspend fun getUserProfile(): UserProfileEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateUserProfile(profile: UserProfileEntity)

    // Calorie Logs
    @Query("SELECT * FROM calorie_logs WHERE dateStr = :dateStr ORDER BY timestamp DESC")
    fun getCalorieLogsForDateFlow(dateStr: String): Flow<List<CalorieLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCalorieLog(log: CalorieLogEntity)

    @Query("DELETE FROM calorie_logs WHERE id = :id")
    suspend fun deleteCalorieLogById(id: Int)

    // Water Logs
    @Query("SELECT * FROM water_logs WHERE dateStr = :dateStr ORDER BY timestamp DESC")
    fun getWaterLogsForDateFlow(dateStr: String): Flow<List<WaterLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWaterLog(log: WaterLogEntity)

    @Query("DELETE FROM water_logs WHERE id = :id")
    suspend fun deleteWaterLogById(id: Int)

    // Workout Logs
    @Query("SELECT * FROM workout_logs ORDER BY timestamp DESC")
    fun getAllWorkoutLogsFlow(): Flow<List<WorkoutLogEntity>>

    @Query("SELECT * FROM workout_logs WHERE dateStr = :dateStr ORDER BY timestamp DESC")
    fun getWorkoutLogsForDateFlow(dateStr: String): Flow<List<WorkoutLogEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertWorkoutLog(log: WorkoutLogEntity)

    @Query("DELETE FROM workout_logs WHERE id = :id")
    suspend fun deleteWorkoutLogById(id: Int)

    // AI Cache
    @Query("SELECT * FROM ai_cache WHERE cacheKey = :key LIMIT 1")
    fun getAiCacheFlow(key: String): Flow<AiCacheEntity?>

    @Query("SELECT * FROM ai_cache WHERE cacheKey = :key LIMIT 1")
    suspend fun getAiCache(key: String): AiCacheEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOrUpdateAiCache(cache: AiCacheEntity)
}
