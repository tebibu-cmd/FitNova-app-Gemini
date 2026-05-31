package com.example.data.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "user_profile")
data class UserProfileEntity(
    @PrimaryKey val id: Int = 1,
    val name: String = "Alex Rivera",
    val age: Int = 26,
    val gender: String = "Male",
    val weightKg: Float = 78.5f,
    val heightCm: Float = 180f,
    val fitnessGoal: String = "Build Muscle",
    val activityLevel: String = "Moderately Active",
    val targetDailyCalories: Int = 2650,
    val targetDailyWaterMl: Int = 2800
)

@Entity(tableName = "calorie_logs")
data class CalorieLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val foodName: String,
    val calories: Int,
    val mealType: String, // Breakfast, Lunch, Dinner, Snack
    val dateStr: String,  // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "water_logs")
data class WaterLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val amountMl: Int,
    val dateStr: String,  // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "workout_logs")
data class WorkoutLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val workoutName: String,
    val category: String, // e.g. Strength, Cardio, HIIT, Yoga
    val durationMinutes: Int,
    val caloriesBurned: Int,
    val dateStr: String,  // YYYY-MM-DD
    val timestamp: Long = System.currentTimeMillis()
)

@Entity(tableName = "ai_cache")
data class AiCacheEntity(
    @PrimaryKey val cacheKey: String, // e.g. "workout_plan", "diet_suggestions"
    val content: String,
    val timestamp: Long = System.currentTimeMillis()
)
