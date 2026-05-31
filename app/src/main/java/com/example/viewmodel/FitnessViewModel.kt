package com.example.viewmodel

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.AppDatabase
import com.example.data.entity.*
import com.example.data.repository.FitnessRepository
import com.example.data.service.GeminiAiService
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.*

sealed interface AiPlannerState {
    object Idle : AiPlannerState
    object Loading : AiPlannerState
    data class Success(
        val coachIntro: String,
        val dailyPlan: List<DailyWorkoutDay>,
        val successTips: List<String>
    ) : AiPlannerState
    data class Error(val message: String) : AiPlannerState
}

data class DailyWorkoutDay(
    val day: String,
    val duration: String,
    val intensity: String,
    val caloriesBurned: Int,
    val exercises: List<PlannedExercise>
)

data class PlannedExercise(
    val name: String,
    val sets: Int,
    val reps: String,
    val tip: String
)

enum class FitnessScreen {
    HOME,
    PLANNER,
    BMI,
    CALORIES,
    PROGRESS,
    PROFILE
}

class FitnessViewModel(
    application: Application,
    private val repository: FitnessRepository
) : AndroidViewModel(application) {

    // Active screen navigation
    private val _activeScreen = MutableStateFlow(FitnessScreen.HOME)
    val activeScreen: StateFlow<FitnessScreen> = _activeScreen.asStateFlow()

    // Current selected tracking date (YYYY-MM-DD)
    private val _selectedDateStr = MutableStateFlow(getTodayStr())
    val selectedDateStr: StateFlow<String> = _selectedDateStr.asStateFlow()

    // Reactive streams observing database updates
    val userProfile: StateFlow<UserProfileEntity> = repository.getUserProfileFlow()
        .map { it ?: UserProfileEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), UserProfileEntity())

    val calorieLogs: StateFlow<List<CalorieLogEntity>> = _selectedDateStr
        .flatMapLatest { date -> repository.getCalorieLogsForDateFlow(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val waterLogs: StateFlow<List<WaterLogEntity>> = _selectedDateStr
        .flatMapLatest { date -> repository.getWaterLogsForDateFlow(date) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allWorkoutLogs: StateFlow<List<WorkoutLogEntity>> = repository.getAllWorkoutLogsFlow()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // AI suggestion text
    private val _coachSuggestion = MutableStateFlow("Reviewing your metabolic performance and stats...")
    val coachSuggestion: StateFlow<String> = _coachSuggestion.asStateFlow()

    private val _isGeneratingSuggestion = MutableStateFlow(false)
    val isGeneratingSuggestion: StateFlow<Boolean> = _isGeneratingSuggestion.asStateFlow()

    // AI planner states
    private val _aiPlannerState = MutableStateFlow<AiPlannerState>(AiPlannerState.Idle)
    val aiPlannerState: StateFlow<AiPlannerState> = _aiPlannerState.asStateFlow()

    val cachedPlan: StateFlow<AiCacheEntity?> = repository.getAiCacheFlow("workout_plan")
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    init {
        checkAndSeedDatabase()
        observeProfileAndTriggerAi()
    }

    fun navigateTo(screen: FitnessScreen) {
        _activeScreen.value = screen
    }

    fun changeDateOffset(offset: Int) {
        val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        try {
            val date = sdf.parse(_selectedDateStr.value) ?: Date()
            val cal = Calendar.getInstance()
            cal.time = date
            cal.add(Calendar.DAY_OF_YEAR, offset)
            _selectedDateStr.value = sdf.format(cal.time)
        } catch (e: Exception) {
            _selectedDateStr.value = getTodayStr()
        }
    }

    fun setDate(dateStr: String) {
        _selectedDateStr.value = dateStr
    }

    private fun checkAndSeedDatabase() {
        viewModelScope.launch {
            val currentProfile = repository.getUserProfile()
            if (currentProfile == null) {
                Log.d("FitnessViewModel", "Database is empty! Seeding premium starter metrics.")
                // 1. Save default profile
                val defaultProfile = UserProfileEntity(
                    id = 1,
                    name = "Alex Rivera",
                    age = 26,
                    gender = "Male",
                    weightKg = 78.5f,
                    heightCm = 180f,
                    fitnessGoal = "Build Muscle",
                    activityLevel = "Moderately Active",
                    targetDailyCalories = 2650,
                    targetDailyWaterMl = 2800
                )
                repository.saveUserProfile(defaultProfile)

                // 2. Add realistic past calorie logs for yesterday
                val yesterday = getDateStringOffset(-1)
                repository.addCalorieLog(CalorieLogEntity(foodName = "Quick Whey Protein Shake", calories = 280, mealType = "Breakfast", dateStr = yesterday))
                repository.addCalorieLog(CalorieLogEntity(foodName = "Sweet Potato & Beef Bowl", calories = 740, mealType = "Lunch", dateStr = yesterday))
                repository.addCalorieLog(CalorieLogEntity(foodName = "Greek Yogurt with Berries", calories = 210, mealType = "Snack", dateStr = yesterday))
                repository.addCalorieLog(CalorieLogEntity(foodName = "Baked Salmon, Quinoa & Asparagus", calories = 850, mealType = "Dinner", dateStr = yesterday))

                // Yesterday's Water
                repository.addWaterLog(WaterLogEntity(amountMl = 500, dateStr = yesterday))
                repository.addWaterLog(WaterLogEntity(amountMl = 500, dateStr = yesterday))
                repository.addWaterLog(WaterLogEntity(amountMl = 800, dateStr = yesterday))
                repository.addWaterLog(WaterLogEntity(amountMl = 500, dateStr = yesterday))

                // 3. Add workout logs over the past week for streaks & charting
                val twoDaysAgo = getDateStringOffset(-2)
                val threeDaysAgo = getDateStringOffset(-3)
                val fourDaysAgo = getDateStringOffset(-4)
                val fiveDaysAgo = getDateStringOffset(-5)

                repository.addWorkoutLog(WorkoutLogEntity(workoutName = "Heavy Flat Bench & Arm Hypertrophy", category = "Strength", durationMinutes = 45, caloriesBurned = 380, dateStr = fiveDaysAgo))
                repository.addWorkoutLog(WorkoutLogEntity(workoutName = "Functional Core Stamina HIIT", category = "HIIT", durationMinutes = 35, caloriesBurned = 340, dateStr = fourDaysAgo))
                repository.addWorkoutLog(WorkoutLogEntity(workoutName = "Heavy Barbell Squat Quadricep Block", category = "Strength", durationMinutes = 50, caloriesBurned = 460, dateStr = threeDaysAgo))
                repository.addWorkoutLog(WorkoutLogEntity(workoutName = "High-Knees Speed & Agility Routine", category = "Cardio", durationMinutes = 30, caloriesBurned = 310, dateStr = twoDaysAgo))
                repository.addWorkoutLog(WorkoutLogEntity(workoutName = "Active Chest Pulls & Deep Mobility Stretch", category = "Yoga", durationMinutes = 20, caloriesBurned = 140, dateStr = yesterday))

                // Seed some entry into today's calorie tracker for live initial display
                val today = getTodayStr()
                repository.addCalorieLog(CalorieLogEntity(foodName = "Peanut Butter Honey Toast & Coffee", calories = 410, mealType = "Breakfast", dateStr = today))
                repository.addWaterLog(WaterLogEntity(amountMl = 600, dateStr = today))
            }
        }
    }

    private fun observeProfileAndTriggerAi() {
        viewModelScope.launch {
            // Trigger load cached AI planner
            cachedPlan.collect { entity ->
                if (entity != null) {
                    val parsedState = parseWorkoutPlanJson(entity.content)
                    _aiPlannerState.value = parsedState
                }
            }
        }

        // Periodically refresh the conversational suggestion text based on current tracking tallies
        viewModelScope.launch {
            combine(
                userProfile,
                calorieLogs,
                waterLogs,
                allWorkoutLogs
            ) { profile, calories, water, workouts ->
                val currentCalSum = calories.sumOf { it.calories }
                val currentWaterSum = water.sumOf { it.amountMl }
                val workoutsThisWeek = workouts.take(5).size // count recent activities

                // Generate suggest
                triggerSuggestionRefresh(
                    profile.fitnessGoal,
                    currentCalSum,
                    profile.targetDailyCalories,
                    currentWaterSum,
                    profile.targetDailyWaterMl,
                    workoutsThisWeek
                )
            }.catch { e ->
                Log.e("FitnessViewModel", "Error in combine metrics for suggestions", e)
            }.collect()
        }
    }

    fun triggerSuggestionRefresh(
        goal: String,
        currentCalories: Int,
        targetCalories: Int,
        currentWaterMl: Int,
        targetWaterMl: Int,
        workoutHistoryCount: Int
    ) {
        viewModelScope.launch {
            _isGeneratingSuggestion.value = true
            val advice = GeminiAiService.generateSuggestions(
                goal, currentCalories, targetCalories, currentWaterMl, targetWaterMl, workoutHistoryCount
            )
            _coachSuggestion.value = advice
            _isGeneratingSuggestion.value = false
        }
    }

    fun triggerGenerateWorkoutPlan() {
        viewModelScope.launch {
            _aiPlannerState.value = AiPlannerState.Loading
            val profile = userProfile.value
            try {
                val jsonResult = GeminiAiService.generateWorkoutPlan(
                    name = profile.name,
                    goal = profile.fitnessGoal,
                    level = profile.activityLevel,
                    weight = profile.weightKg,
                    height = profile.heightCm,
                    age = profile.age,
                    gender = profile.gender
                )
                // Cache locally
                repository.saveAiCache("workout_plan", jsonResult)
                // The cachedPlan StateFlow collector will handle parsing and mapping to UI State automatically!
            } catch (e: Exception) {
                _aiPlannerState.value = AiPlannerState.Error("Generation failed: ${e.message}")
            }
        }
    }

    private fun parseWorkoutPlanJson(jsonText: String): AiPlannerState {
        return try {
            val root = JSONObject(jsonText)
            val coachIntro = root.optString("coachIntro", "Plan successfully assembled for your goal.")
            val dailyPlanArray = root.optJSONArray("dailyPlan")
            val dailyPlanList = mutableListOf<DailyWorkoutDay>()
            if (dailyPlanArray != null) {
                for (i in 0 until dailyPlanArray.length()) {
                    val dayObj = dailyPlanArray.getJSONObject(i)
                    val dayName = dayObj.optString("day", "Day")
                    val duration = dayObj.optString("duration", "45 mins")
                    val intensity = dayObj.optString("intensity", "Moderate")
                    val calBurn = dayObj.optInt("caloriesBurnedEst", 350)
                    
                    val exercisesArray = dayObj.optJSONArray("exercises")
                    val exercisesList = mutableListOf<PlannedExercise>()
                    if (exercisesArray != null) {
                        for (j in 0 until exercisesArray.length()) {
                            val exObj = exercisesArray.getJSONObject(j)
                            val name = exObj.optString("name", "Exercise")
                            val sets = exObj.optInt("sets", 3)
                            val reps = exObj.optString("reps", "10")
                            val tip = exObj.optString("tip", "")
                            exercisesList.add(PlannedExercise(name, sets, reps, tip))
                        }
                    }
                    dailyPlanList.add(DailyWorkoutDay(dayName, duration, intensity, calBurn, exercisesList))
                }
            }
            val tipsArray = root.optJSONArray("keySuccessTips")
            val tipsList = mutableListOf<String>()
            if (tipsArray != null) {
                for (k in 0 until tipsArray.length()) {
                    tipsList.add(tipsArray.getString(k))
                }
            }
            AiPlannerState.Success(coachIntro, dailyPlanList, tipsList)
        } catch (e: Exception) {
            Log.e("FitnessViewModel", "Error parsing workout plan JSON", e)
            AiPlannerState.Error("The generated response format was invalid. Please request high performance plan retry.")
        }
    }

    // Interactive Actions: Calorie tracking
    fun logCalorieItem(name: String, calories: Int, mealType: String) {
        viewModelScope.launch {
            if (name.isNotBlank() && calories > 0) {
                val log = CalorieLogEntity(
                    foodName = name.trim(),
                    calories = calories,
                    mealType = mealType,
                    dateStr = _selectedDateStr.value
                )
                repository.addCalorieLog(log)
            }
        }
    }

    fun deleteCalorieItem(id: Int) {
        viewModelScope.launch {
            repository.removeCalorieLog(id)
        }
    }

    // Interactive Actions: Water tracking
    fun logWater(amountMl: Int) {
        viewModelScope.launch {
            if (amountMl > 0) {
                val log = WaterLogEntity(
                    amountMl = amountMl,
                    dateStr = _selectedDateStr.value
                )
                repository.addWaterLog(log)
            }
        }
    }

    fun deleteWaterLog(id: Int) {
        viewModelScope.launch {
            repository.removeWaterLog(id)
        }
    }

    // Interactive Actions: Workout Logging
    fun logWorkout(name: String, category: String, duration: Int, caloriesBurned: Int) {
        viewModelScope.launch {
            if (name.isNotBlank() && duration > 0) {
                val log = WorkoutLogEntity(
                    workoutName = name.trim(),
                    category = category,
                    durationMinutes = duration,
                    caloriesBurned = caloriesBurned,
                    dateStr = _selectedDateStr.value
                )
                repository.addWorkoutLog(log)
            }
        }
    }

    fun deleteWorkoutLog(id: Int) {
        viewModelScope.launch {
            repository.removeWorkoutLog(id)
        }
    }

    // Interactive Actions: Profile Modifying
    fun updateProfile(
        name: String,
        age: Int,
        gender: String,
        weight: Float,
        height: Float,
        goal: String,
        level: String,
        targetCal: Int,
        targetWater: Int
    ) {
        viewModelScope.launch {
            val update = UserProfileEntity(
                id = 1,
                name = name.trim(),
                age = age,
                gender = gender,
                weightKg = weight,
                heightCm = height,
                fitnessGoal = goal,
                activityLevel = level,
                targetDailyCalories = targetCal,
                targetDailyWaterMl = targetWater
            )
            repository.saveUserProfile(update)
        }
    }

    companion object {
        fun Factory(application: Application): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                val database = AppDatabase.getDatabase(application)
                val repository = FitnessRepository(database.fitnessDao())
                return FitnessViewModel(application, repository) as T
            }
        }
    }
}

// Global helpers
fun getTodayStr(): String {
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(Date())
}

fun getDateStringOffset(offset: Int): String {
    val cal = Calendar.getInstance()
    cal.add(Calendar.DAY_OF_YEAR, offset)
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    return sdf.format(cal.time)
}

fun formatDisplayDate(dateStr: String): String {
    val today = getTodayStr()
    val yesterday = getDateStringOffset(-1)
    if (dateStr == today) return "Today"
    if (dateStr == yesterday) return "Yesterday"

    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr) ?: Date()
        val formatter = SimpleDateFormat("MMM d, yyyy", Locale.getDefault())
        formatter.format(date)
    } catch (e: Exception) {
        dateStr
    }
}
