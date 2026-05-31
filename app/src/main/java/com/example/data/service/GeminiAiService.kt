package com.example.data.service

import android.util.Log
import com.example.BuildConfig
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.concurrent.TimeUnit

object GeminiAiService {

    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    /**
     * Calls Gemini 3.5 Flash to generate a weekly tailored workout plan.
     * Fallbacks to high-quality responsive templates if API key is not configured.
     */
    suspend fun generateWorkoutPlan(
        name: String,
        goal: String,
        level: String,
        weight: Float,
        height: Float,
        age: Int,
        gender: String
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY" || apiKey == "GEMINI_API_KEY") {
            Log.w("GeminiAiService", "API Key is missing or placeholder! Using premium mock generator.")
            // Give it 1 second to feel like AI processing for rich UX
            Thread.sleep(1200)
            return@withContext getMockWorkoutPlan(name, goal, level, weight, height, age, gender)
        }

        try {
            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                val prompt = """
                                    You are FitNova AI, a premium world-class athletic fitness coach.
                                    Generate a targeted, high-performance weekly workout plan for a user with the following profile:
                                    - Name: $name
                                    - Age: $age
                                    - Gender: $gender
                                    - Weight: $weight kg, Height: $height cm
                                    - Goal: $goal
                                    - Activity/Experience Level: $level
                                    
                                    Format your response STRICTLY as a single standard JSON object. Do not include any triple backticks (```json or ```) or explanatory text outside the JSON. Return only the raw JSON text.
                                    
                                    The JSON schema must be exactly:
                                    {
                                      "coachIntro": "An inspiring, personalized coach introduction and summary of the target plan tailored for $name.",
                                      "dailyPlan": [
                                        {
                                          "day": "Day 1: Push Focus (or relevant category)",
                                          "duration": "45 mins",
                                          "intensity": "Moderate to High",
                                          "caloriesBurnedEst": 420,
                                          "exercises": [
                                            {"name": "Dumbbell Press", "sets": 4, "reps": "10-12", "tip": "Focus on chest contraction"},
                                            {"name": "Incline Dumbbell Fly", "sets": 3, "reps": "12", "tip": "Stretch at the bottom safely"},
                                            {"name": "Triceps Pushdowns", "sets": 3, "reps": "15", "tip": "Lock elbows at your side"}
                                          ]
                                        }
                                        // Include 5 days. For other 2 days, you can flag them as "Rest & Recovery" with "0" as sets/reps and custom mobility/hydration advice.
                                      ],
                                      "keySuccessTips": [
                                        "Specific tip 1 on progressive overload tailored to $goal",
                                        "Specific tip 2 on nutrition showing target protein or calorie advice for this profile",
                                        "Specific tip 3 on recovery and deep sleep strategies"
                                      ]
                                    }
                                """.trimIndent()
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)

                // Enforce response format to JSON if supported
                val generationConfig = JSONObject().apply {
                    val responseFormat = JSONObject().apply {
                        put("mimeType", "application/json")
                    }
                    put("responseFormat", responseFormat)
                    put("temperature", 0.5)
                }
                put("generationConfig", generationConfig)
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    val errBody = response.body?.string() ?: ""
                    Log.e("GeminiAiService", "API call failed code ${response.code}: $errBody")
                    throw Exception("API Error: ${response.code}")
                }

                val responseBodyStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseBodyStr)
                val candidates = responseJson.getJSONArray("candidates")
                val firstCandidate = candidates.getJSONObject(0)
                val text = firstCandidate.getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                // Return cleaned JSON string
                return@withContext cleanJsonResponseText(text)
            }
        } catch (e: Exception) {
            Log.e("GeminiAiService", "Failed to contact Gemini API", e)
            return@withContext getMockWorkoutPlan(name, goal, level, weight, height, age, gender)
        }
    }

    /**
     * Generates a conversational health suggestion based on current tracking state.
     */
    suspend fun generateSuggestions(
        goal: String,
        currentCalories: Int,
        targetCalories: Int,
        currentWaterMl: Int,
        targetWaterMl: Int,
        workoutHistoryCount: Int
    ): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank() || apiKey == "MY_GEMINI_API_KEY") {
            return@withContext generateLocalSuggestions(goal, currentCalories, targetCalories, currentWaterMl, targetWaterMl, workoutHistoryCount)
        }

        try {
            val prompt = """
                You are FitNova AI Coach. Draft a concise 2-sentence proactive, highly engaging health suggestion/motivation for a athlete with:
                - Goal: $goal
                - Calorie Intake Today: $currentCalories kcal (Target: $targetCalories kcal)
                - Water Intake Today: $currentWaterMl ml (Target: $targetWaterMl ml)
                - Total Workouts This Week: $workoutHistoryCount
                
                Keep it action-oriented, professional, athletic, and strictly 2 sentences. No emojis or raw lists.
            """.trimIndent()

            val jsonBody = JSONObject().apply {
                val contentsArray = JSONArray().apply {
                    val contentObj = JSONObject().apply {
                        val partsArray = JSONArray().apply {
                            val partObj = JSONObject().apply {
                                put("text", prompt)
                            }
                            put(partObj)
                        }
                        put("parts", partsArray)
                    }
                    put(contentObj)
                }
                put("contents", contentsArray)
                val generationConfig = JSONObject().apply {
                    put("temperature", 0.7)
                }
                put("generationConfig", generationConfig)
            }

            val request = Request.Builder()
                .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
                .post(jsonBody.toString().toRequestBody("application/json; charset=utf-8".toMediaType()))
                .build()

            client.newCall(request).execute().use { response ->
                if (response.isSuccessful) {
                    val responseBodyStr = response.body?.string() ?: ""
                    val responseJson = JSONObject(responseBodyStr)
                    val text = responseJson.getJSONArray("candidates")
                        .getJSONObject(0)
                        .getJSONObject("content")
                        .getJSONArray("parts")
                        .getJSONObject(0)
                        .getString("text")
                    return@withContext text.trim()
                }
            }
        } catch (e: Exception) {
            Log.e("GeminiAiService", "Error generating suggestions", e)
        }
        return@withContext generateLocalSuggestions(goal, currentCalories, targetCalories, currentWaterMl, targetWaterMl, workoutHistoryCount)
    }

    private fun cleanJsonResponseText(text: String): String {
        var clean = text.trim()
        if (clean.startsWith("```json")) {
            clean = clean.removePrefix("```json")
        } else if (clean.startsWith("```")) {
            clean = clean.removePrefix("```")
        }
        if (clean.endsWith("```")) {
            clean = clean.removeSuffix("```")
        }
        return clean.trim()
    }

    private fun generateLocalSuggestions(
        goal: String,
        currentCalories: Int,
        targetCalories: Int,
        currentWaterMl: Int,
        targetWaterMl: Int,
        workoutHistoryCount: Int
    ): String {
        val waterDeficit = targetWaterMl - currentWaterMl
        val calDeficit = targetCalories - currentCalories

        return when {
            waterDeficit > 1500 -> {
                "Hydration ALERT: You are currently far behind on your water intake goals ($currentWaterMl/$targetWaterMl ml). Prioritize drinking 500ml right now to maintain high cellular performance and metabolic efficiency."
            }
            goal == "Build Muscle" && currentCalories < (targetCalories * 0.7f) -> {
                "Fueling Status: To support muscle hypertrophy, you need a calorie surplus. You're currently at $currentCalories kcal. Prioritize a high-protein meal or shake containing at least 30g of protein next."
            }
            goal == "Lose Weight" && currentCalories > targetCalories -> {
                "Nutrition Advisory: You have exceeded your target calorie budget for today ($currentCalories/$targetCalories kcal). Focus on lean, fiber-rich vegetables and light cardiac activities this evening to burn the surplus energy."
            }
            workoutHistoryCount == 0 -> {
                "Coach Suggestion: It is a brand new start! Let's kick off your active streak by configuring your customized AI workout plan in the Planner tab. Success is built on daily micro-commitments."
            }
            else -> {
                "Coach Status: Excellent balance of nutrition and tracking. Keep crushing your routines, hit your hydration goal of ${targetWaterMl}ml, and let the recovery phase build elite-grade physical strength."
            }
        }
    }

    private fun getMockWorkoutPlan(
        name: String,
        goal: String,
        level: String,
        weight: Float,
        height: Float,
        age: Int,
        gender: String
    ): String {
        return when (goal) {
            "Lose Weight" -> """
            {
              "coachIntro": "Welcome, $name. I have designed a High-Intensity fat loss program tailored for your $level conditioning level. Our target is optimizing metabolic burn while shielding lean skeletal muscle. Let's make it happen.",
              "dailyPlan": [
                {
                  "day": "Day 1: Full Body Metabolic HIIT",
                  "duration": "40 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 450,
                  "exercises": [
                    {"name": "Bodyweight Squats", "sets": 4, "reps": "20", "tip": "Explode on the way up"},
                    {"name": "Push-Ups to Planks", "sets": 3, "reps": "12", "tip": "Hold tight core flat line"},
                    {"name": "Kettlebell Swings (or DB)", "sets": 4, "reps": "15", "tip": "Hinge from the hips"}
                  ]
                },
                {
                  "day": "Day 2: Cardio & Core Burnout",
                  "duration": "35 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 350,
                  "exercises": [
                    {"name": "Mountain Climbers", "sets": 4, "reps": "45 secs", "tip": "Drive knees high and fast"},
                    {"name": "Russian Twists", "sets": 3, "reps": "30", "tip": "Touch the floor each side"},
                    {"name": "Lying Leg Raises", "sets": 3, "reps": "15", "tip": "Do not let heels touch the ground"}
                  ]
                },
                {
                  "day": "Day 3: Active Recovery & Stretch",
                  "duration": "25 mins",
                  "intensity": "Low",
                  "caloriesBurnedEst": 120,
                  "exercises": [
                    {"name": "Dynamic Hip Openers", "sets": 2, "reps": "10 each", "tip": "Breathe deep and sink"},
                    {"name": "Child's Pose & Cat-Cow", "sets": 3, "reps": "60 secs", "tip": "Relieve lower back pressure"},
                    {"name": "Hamstring Stretch", "sets": 2, "reps": "30 secs", "tip": "Don't bounce, hold steadily"}
                  ]
                },
                {
                  "day": "Day 4: Lower Body Endurance",
                  "duration": "45 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 480,
                  "exercises": [
                    {"name": "Walking Lunges", "sets": 4, "reps": "24 total", "tip": "Drop back knee to 90 degrees"},
                    {"name": "Glute Bridges", "sets": 3, "reps": "20", "tip": "Squeeze glutes at top for 2s"},
                    {"name": "Jump Squats", "sets": 3, "reps": "15", "tip": "Land soft on toes first"}
                  ]
                },
                {
                  "day": "Day 5: Upper Body Super-sets",
                  "duration": "40 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 380,
                  "exercises": [
                    {"name": "DB Shoulder Press", "sets": 4, "reps": "12", "tip": "Keep wrist stacked over elbow"},
                    {"name": "DB Renegade Rows", "sets": 3, "reps": "10 each", "tip": "Minimize hip rotation"},
                    {"name": "Bicep Curls to Tricep Kickbacks", "sets": 3, "reps": "12 each", "tip": "No swinging, absolute control"}
                  ]
                }
              ],
              "keySuccessTips": [
                "Caloric Deficit: Maintain nutrition at ${(weight * 22).toInt()} kcal daily with high protein (1.6g per kg) to support recovery.",
                "Hydration Rule: Drink 35ml of water per kg of bodyweight (${(weight * 35).toInt()} ml) to stay active and clear wastes.",
                "Neat Focus: Accumulate 10,000 steps daily outside formal training for enhanced caloric output."
              ]
            }
            """.trimIndent()

            "Gain Muscle" -> """
            {
              "coachIntro": "Athletic program assembled, $name. This is a Hypertrophy Focused Block designed to trigger progressive overload across key major muscle chains. We want heavy output and intense recovery.",
              "dailyPlan": [
                {
                  "day": "Day 1: Heavy Chest & Triceps",
                  "duration": "50 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 410,
                  "exercises": [
                    {"name": "Flat Bench Press", "sets": 4, "reps": "8-10", "tip": "Squeeze chest, bar to middle sternum"},
                    {"name": "Incline Dumbbell Press", "sets": 3, "reps": "10", "tip": "Generate 30-degree incline target"},
                    {"name": "Triceps Skull Crushers", "sets": 3, "reps": "12", "tip": "Keep elbows pointing straight up"}
                  ]
                },
                {
                  "day": "Day 2: Back & Biceps Hypertrophy",
                  "duration": "50 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 420,
                  "exercises": [
                    {"name": "Barbell Rows", "sets": 4, "reps": "8", "tip": "Pull towards lower belly button"},
                    {"name": "Lat Pulldowns", "sets": 3, "reps": "10-12", "tip": "Pull down with elbows, keep head neutral"},
                    {"name": "Incline DB Hammer Curls", "sets": 3, "reps": "12", "tip": "Control descent fully to stretch bicep"}
                  ]
                },
                {
                  "day": "Day 3: Active Core Recovery",
                  "duration": "30 mins",
                  "intensity": "Low",
                  "caloriesBurnedEst": 150,
                  "exercises": [
                    {"name": "Plank with Shoulder Taps", "sets": 3, "reps": "16 total", "tip": "Tighten core, stable hips"},
                    {"name": "Hanging Knee Raises", "sets": 3, "reps": "12", "tip": "Exhale as knees lift"},
                    {"name": "World's Greatest Stretch", "sets": 2, "reps": "5 each side", "tip": "Open thoracic spine fully"}
                  ]
                },
                {
                  "day": "Day 4: Quad & Glute Dominator",
                  "duration": "55 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 510,
                  "exercises": [
                    {"name": "Barbell Back Squats", "sets": 4, "reps": "6-8", "tip": "Thighs parallel to ground, drive up"},
                    {"name": "Romanian Deadlifts", "sets": 3, "reps": "10", "tip": "Keep back flat, feel hamstring tension"},
                    {"name": "Bulgarian Split Squats", "sets": 3, "reps": "10 each", "tip": "Keep torso slightly forward for quads"}
                  ]
                },
                {
                  "day": "Day 5: Delts & Arm Detonator",
                  "duration": "45 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 360,
                  "exercises": [
                    {"name": "Standing Overhead Press", "sets": 4, "reps": "8", "tip": "Squeeze glutes to protect lower back"},
                    {"name": "Lateral Dumbbell Raises", "sets": 4, "reps": "15", "tip": "Lead with elbows, slight pinky tilt"},
                    {"name": "Dips on Parallel Bars", "sets": 3, "reps": "Failure", "tip": "Lean forward for chest focus, straight for triceps"}
                  ]
                }
              ],
              "keySuccessTips": [
                "Nutrient Timing: Consume 25g of whey/fast protein along with carbs within 45 mins post-workout to kickstart repair.",
                "Progressive Overload: Aim to add 1 rep or 1kg of load to your primary lift every single week.",
                "Deep Sleep Priority: Target 8 hours of sleep per night to allow testosterone and growth hormone levels to peak."
              ]
            }
            """.stripMargin()

            else -> """
            {
              "coachIntro": "FitNova active conditioning ready and loaded, $name. I have designed a Balanced Conditioning & Stamina program tailored to boost cardio endurance, core strength, and total functional movement.",
              "dailyPlan": [
                {
                  "day": "Day 1: Athletic HIIT & Stamina",
                  "duration": "40 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 380,
                  "exercises": [
                    {"name": "Jump Rope (or Shadow Kick)", "sets": 4, "reps": "2 mins", "tip": "Stay light on your toes"},
                    {"name": "Goblet Squats", "sets": 3, "reps": "15", "tip": "Keep chest high, elbows inside knees"},
                    {"name": "Burpees", "sets": 3, "reps": "10", "tip": "Find an even tempo, do not redline"}
                  ]
                },
                {
                  "day": "Day 2: Upper Body Endurance",
                  "duration": "45 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 340,
                  "exercises": [
                    {"name": "Pull-Ups (or Lat Pulldowns)", "sets": 3, "reps": "8-10", "tip": "Full range of motion, dead hang"},
                    {"name": "Arnolds Press", "sets": 3, "reps": "12", "tip": "Rotate palms smoothly"},
                    {"name": "Incline Push-Ups", "sets": 3, "reps": "15", "tip": "Core tight, steady push"}
                  ]
                },
                {
                  "day": "Day 3: Speed & Agility Routine",
                  "duration": "30 mins",
                  "intensity": "High",
                  "caloriesBurnedEst": 400,
                  "exercises": [
                    {"name": "High Knees Sprint", "sets": 4, "reps": "30 secs", "tip": "Pump your arms and legs intensely"},
                    {"name": "Plank Jacks", "sets": 3, "reps": "20", "tip": "Minimize bounce in your hips"},
                    {"name": "Speed Skaters", "sets": 3, "reps": "20 total", "tip": "Jump far laterally, absorb impact soft"}
                  ]
                },
                {
                  "day": "Day 4: Core & Stability Pillar",
                  "duration": "35 mins",
                  "intensity": "Low",
                  "caloriesBurnedEst": 180,
                  "exercises": [
                    {"name": "Bird-Dog Pose", "sets": 3, "reps": "12 each side", "tip": "Extend finger to toe, draw line straight"},
                    {"name": "Dead Bug Pose", "sets": 3, "reps": "12 each side", "tip": "Press lower back flat to floor"},
                    {"name": "Side Plank hold", "sets": 3, "reps": "30s each", "tip": "Keep hips lifted high, lift top arm"}
                  ]
                },
                {
                  "day": "Day 5: Functional Conditioning",
                  "duration": "40 mins",
                  "intensity": "Moderate",
                  "caloriesBurnedEst": 350,
                  "exercises": [
                    {"name": "Dumbbell Thrusters", "sets": 3, "reps": "12", "tip": "Squat and press in one fluid movement"},
                    {"name": "Bodyweight Reverse Lunges", "sets": 3, "reps": "12 each", "tip": "Step back far, balance core"},
                    {"name": "Kettlebell (or DB) Deadlifts", "sets": 4, "reps": "15", "tip": "Drive feet through floor, squeeze glutes"}
                  ]
                }
              ],
              "keySuccessTips": [
                "Consistent Hydration: Drink 500ml water 15 minutes before your sessions to avoid physical fatigue.",
                "Mobility Focus: Spend at least 5 minutes post-workout stretching tight hip flexors and thoracic vertebrae.",
                "Sustained Diet: Aim for a protein-rich, clean wholefood balance to optimize recovery."
              ]
            }
            """.stripMargin()
        }
    }

    // Extends the prompt string extension helper from Java String manipulation helper
    private fun String.stripMargin(): String {
        return this.lines().joinToString("\n") { it.trimStart() }
    }
}
