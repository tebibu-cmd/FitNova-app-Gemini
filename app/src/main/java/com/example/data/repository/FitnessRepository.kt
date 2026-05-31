package com.example.data.repository

import com.example.data.dao.FitnessDao
import com.example.data.entity.*
import kotlinx.coroutines.flow.Flow

class FitnessRepository(private val dao: FitnessDao) {

    // Profile details
    fun getUserProfileFlow(): Flow<UserProfileEntity?> = dao.getUserProfileFlow()

    suspend fun getUserProfile(): UserProfileEntity? = dao.getUserProfile()

    suspend fun saveUserProfile(profile: UserProfileEntity) {
        dao.insertOrUpdateUserProfile(profile)
    }

    // Calorie Tracking
    fun getCalorieLogsForDateFlow(dateStr: String): Flow<List<CalorieLogEntity>> =
        dao.getCalorieLogsForDateFlow(dateStr)

    suspend fun addCalorieLog(log: CalorieLogEntity) {
        dao.insertCalorieLog(log)
    }

    suspend fun removeCalorieLog(id: Int) {
        dao.deleteCalorieLogById(id)
    }

    // Water Tracking
    fun getWaterLogsForDateFlow(dateStr: String): Flow<List<WaterLogEntity>> =
        dao.getWaterLogsForDateFlow(dateStr)

    suspend fun addWaterLog(log: WaterLogEntity) {
        dao.insertWaterLog(log)
    }

    suspend fun removeWaterLog(id: Int) {
        dao.deleteWaterLogById(id)
    }

    // Workout Tracking
    fun getAllWorkoutLogsFlow(): Flow<List<WorkoutLogEntity>> = dao.getAllWorkoutLogsFlow()

    fun getWorkoutLogsForDateFlow(dateStr: String): Flow<List<WorkoutLogEntity>> =
        dao.getWorkoutLogsForDateFlow(dateStr)

    suspend fun addWorkoutLog(log: WorkoutLogEntity) {
        dao.insertWorkoutLog(log)
    }

    suspend fun removeWorkoutLog(id: Int) {
        dao.deleteWorkoutLogById(id)
    }

    // AI Cache Management
    fun getAiCacheFlow(key: String): Flow<AiCacheEntity?> = dao.getAiCacheFlow(key)

    suspend fun getAiCache(key: String): AiCacheEntity? = dao.getAiCache(key)

    suspend fun saveAiCache(key: String, content: String) {
        dao.insertOrUpdateAiCache(AiCacheEntity(key, content, System.currentTimeMillis()))
    }
}
