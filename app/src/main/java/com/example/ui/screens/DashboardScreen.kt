package com.example.ui.screens

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.Date
import androidx.compose.foundation.BorderStroke
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CalorieLogEntity
import com.example.data.entity.WaterLogEntity
import com.example.data.entity.WorkoutLogEntity
import com.example.viewmodel.FitnessScreen
import com.example.viewmodel.FitnessViewModel
import com.example.viewmodel.formatDisplayDate
import com.example.ui.theme.*

@Composable
fun DashboardScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val activeScreen by viewModel.activeScreen.collectAsState()
    val userProfile by viewModel.userProfile.collectAsState()
    val calorieLogs by viewModel.calorieLogs.collectAsState()
    val waterLogs by viewModel.waterLogs.collectAsState()
    val allWorkoutLogs by viewModel.allWorkoutLogs.collectAsState()
    val selectedDateStr by viewModel.selectedDateStr.collectAsState()
    val coachSuggestion by viewModel.coachSuggestion.collectAsState()
    val isGeneratingSuggestion by viewModel.isGeneratingSuggestion.collectAsState()

    val totalCalToday = calorieLogs.sumOf { it.calories }
    val totalWaterToday = waterLogs.sumOf { it.amountMl }
    
    // Calculate current week consecutive streak
    val workoutDates = allWorkoutLogs.map { it.dateStr }.toSet()
    val workoutStreak = calculateStreak(workoutDates)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Welcome Header
        item {
            HeaderSection(userName = userProfile.name, streak = workoutStreak)
        }

        // Active Date Selector
        item {
            DateSelector(
                selectedDateStr = selectedDateStr,
                onPreviousDate = { viewModel.changeDateOffset(-1) },
                onNextDate = { viewModel.changeDateOffset(1) }
            )
        }

        // AI Coach Advice Panel (Gradient, glowing card)
        item {
            CoachBanner(
                suggestion = coachSuggestion,
                isLoading = isGeneratingSuggestion,
                onRefresh = {
                    viewModel.triggerSuggestionRefresh(
                        goal = userProfile.fitnessGoal,
                        currentCalories = totalCalToday,
                        targetCalories = userProfile.targetDailyCalories,
                        currentWaterMl = totalWaterToday,
                        targetWaterMl = userProfile.targetDailyWaterMl,
                        workoutHistoryCount = allWorkoutLogs.size
                    )
                }
            )
        }

        // Summary Performance Cards
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                // Calorie Tally
                MetricCard(
                    title = "Calories",
                    currentValue = "$totalCalToday",
                    targetValue = "${userProfile.targetDailyCalories} kcal",
                    progress = if (userProfile.targetDailyCalories > 0) totalCalToday.toFloat() / userProfile.targetDailyCalories else 0f,
                    accentColor = FitNovaCalorieOrange,
                    icon = Icons.Default.Restaurant,
                    modifier = Modifier.weight(1f),
                    onClick = { viewModel.navigateTo(FitnessScreen.CALORIES) }
                )

                // Water Tally
                MetricCard(
                    title = "Hydration",
                    currentValue = "$totalWaterToday",
                    targetValue = "${userProfile.targetDailyWaterMl} ml",
                    progress = if (userProfile.targetDailyWaterMl > 0) totalWaterToday.toFloat() / userProfile.targetDailyWaterMl else 0f,
                    accentColor = FitNovaWaterBlue,
                    icon = Icons.Default.LocalDrink,
                    modifier = Modifier.weight(1f),
                    onClick = { /* Stay on screen & use quick hydrator below */ }
                )
            }
        }

        // Quick Hydration Pill Buttons
        item {
            QuickHydrationSection(
                onHydrationAdd = { amount -> viewModel.logWater(amount) }
            )
        }

        // Action Highlights / Call-To-Action
        item {
            PlanCardCta(
                fitnessGoal = userProfile.fitnessGoal,
                onClick = { viewModel.navigateTo(FitnessScreen.PLANNER) }
            )
        }

        // Today's Activity Logged Sub-head
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Logged Activities",
                    color = FitNovaWhite,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "See All",
                    color = FitNovaNeonGreen,
                    fontWeight = FontWeight.Medium,
                    fontSize = 14.sp,
                    modifier = Modifier.clickable { viewModel.navigateTo(FitnessScreen.PROGRESS) }
                )
            }
        }

        // Load today's workout logs
        val todayWorkouts = allWorkoutLogs.filter { it.dateStr == selectedDateStr }
        if (todayWorkouts.isEmpty()) {
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, FitNovaLightGray)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Icon(
                                imageVector = Icons.Default.DirectionsRun,
                                contentDescription = "Run",
                                tint = FitNovaMutedText,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No workouts recorded for this date",
                                color = FitNovaMutedText,
                                fontSize = 14.sp,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        } else {
            items(todayWorkouts) { workout ->
                WorkoutLogItem(
                    workout = workout,
                    onDelete = { viewModel.deleteWorkoutLog(workout.id) }
                )
            }
        }
    }
}

@Composable
fun HeaderSection(userName: String, streak: Int) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(
                text = "Welcome Back,",
                color = FitNovaMutedText,
                fontSize = 14.sp,
                fontWeight = FontWeight.Medium
            )
            Text(
                text = "$userName Athlete",
                color = FitNovaWhite,
                fontSize = 24.sp,
                fontWeight = FontWeight.Black
            )
        }

        // Workout Streaks Badges
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(FitNovaSoftGreenValue)
                .border(BorderStroke(1.dp, FitNovaCardBorder), RoundedCornerShape(20.dp))
                .padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Default.LocalFireDepartment,
                contentDescription = "Streak Fire",
                tint = FitNovaNeonGreen,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "$streak Day Streak",
                color = FitNovaNeonGreen,
                fontWeight = FontWeight.Bold,
                fontSize = 13.sp
            )
        }
    }
}

@Composable
fun DateSelector(
    selectedDateStr: String,
    onPreviousDate: () -> Unit,
    onNextDate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(
                onClick = onPreviousDate,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronLeft,
                    contentDescription = "Previous Date",
                    tint = FitNovaWhite
                )
            }

            Text(
                text = formatDisplayDate(selectedDateStr),
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.testTag("current_date_display")
            )

            IconButton(
                onClick = onNextDate,
                modifier = Modifier.size(40.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.ChevronRight,
                    contentDescription = "Next Date",
                    tint = FitNovaWhite
                )
            }
        }
    }
}

@Composable
fun CoachBanner(
    suggestion: String,
    isLoading: Boolean,
    onRefresh: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, FitNovaCardBorder), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .drawBehind {
                    drawCircle(
                        color = Color(0x1826FF4B),
                        radius = 280f,
                        center = Offset(size.width * 0.9f, size.height * 0.1f)
                    )
                }
                .padding(16.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(CircleShape)
                                .background(FitNovaSoftGreenValue),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Psychology,
                                contentDescription = "AI Head",
                                tint = FitNovaNeonGreen,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "FITNOVA COACH AI",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 12.sp,
                            letterSpacing = 1.sp
                        )
                    }

                    IconButton(
                        onClick = onRefresh,
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Refresh Advice",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                if (isLoading) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(60.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator(
                            color = FitNovaNeonGreen,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                } else {
                    Text(
                        text = suggestion,
                        color = FitNovaWhite,
                        fontSize = 15.sp,
                        lineHeight = 22.sp,
                        fontWeight = FontWeight.Medium,
                        style = MaterialTheme.typography.bodyLarge
                    )
                }
            }
        }
    }
}

@Composable
fun MetricCard(
    title: String,
    currentValue: String,
    targetValue: String,
    progress: Float,
    accentColor: Color,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Card(
        modifier = modifier
            .fillMaxWidth()
            .height(130.dp)
            .clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = title,
                    color = FitNovaMutedText,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = accentColor,
                    modifier = Modifier.size(16.dp)
                )
            }

            Column {
                Text(
                    text = currentValue,
                    color = FitNovaWhite,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.Black
                )
                Text(
                    text = "Goal: $targetValue",
                    color = FitNovaMutedText,
                    fontSize = 11.sp
                )
            }

            // Custom colored progress bar
            LinearProgressIndicator(
                progress = { progress.coerceIn(0f, 1f) },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp)
                    .clip(CircleShape),
                color = accentColor,
                trackColor = FitNovaLightGray
            )
        }
    }
}

@Composable
fun QuickHydrationSection(
    onHydrationAdd: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Quick Water Tracker",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(250, 500, 750).forEach { ml ->
                    Button(
                        onClick = { onHydrationAdd(ml) },
                        modifier = Modifier
                            .weight(1f)
                            .height(38.dp)
                            .testTag("add_water_button_${ml}ml"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitNovaMediumGray,
                            contentColor = FitNovaWaterBlue
                        ),
                        shape = RoundedCornerShape(8.dp),
                        contentPadding = PaddingValues(0.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.WaterDrop,
                            contentDescription = "Drop",
                            modifier = Modifier.size(14.dp),
                            tint = FitNovaWaterBlue
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+$ml ml",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun PlanCardCta(
    fitnessGoal: String,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .border(BorderStroke(1.dp, FitNovaCardBorder), RoundedCornerShape(16.dp)),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.Transparent)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(
                    brush = Brush.horizontalGradient(
                        colors = listOf(FitNovaMediumGray, Color(0x3526FF4B))
                    )
                )
                .padding(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(FitNovaNeonGreen),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Default.FitnessCenter,
                        contentDescription = "Weights",
                        tint = FitNovaBlack,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    Text(
                        text = "Customize Workout Plan",
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )
                    Text(
                        text = "Generate targeted $fitnessGoal plan using Coach AI",
                        color = FitNovaMutedText,
                        fontSize = 12.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.Default.TrendingUp,
                    contentDescription = "Arrow Up",
                    tint = FitNovaNeonGreen,
                    modifier = Modifier.size(20.dp)
                )
            }
        }
    }
}

@Composable
fun WorkoutLogItem(
    workout: WorkoutLogEntity,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaMediumGray),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(FitNovaSoftGreenValue),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = getCategoryIcon(workout.category),
                        contentDescription = workout.category,
                        tint = FitNovaNeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column {
                    Text(
                        text = workout.workoutName,
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${workout.durationMinutes} mins",
                            color = FitNovaMutedText,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "•",
                            color = FitNovaMutedText,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "${workout.caloriesBurned} kcal",
                            color = FitNovaNeonGreen,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            IconButton(
                onClick = onDelete,
                modifier = Modifier.size(36.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Delete,
                    contentDescription = "Delete Workout Entry",
                    tint = Color.Red.copy(alpha = 0.8f),
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}

fun getCategoryIcon(category: String): ImageVector {
    return when (category.lowercase()) {
        "cardio" -> Icons.Default.DirectionsRun
        "hiit" -> Icons.Default.FlashOn
        "yoga" -> Icons.Default.SelfImprovement
        else -> Icons.Default.FitnessCenter
    }
}

// Fire calculation of consecutive activity days
fun calculateStreak(dates: Set<String>): Int {
    if (dates.isEmpty()) return 0
    val sdf = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
    val format = sdf

    val calendarList = dates.mapNotNull {
        try {
            val date = format.parse(it) ?: return@mapNotNull null
            val cal = Calendar.getInstance()
            cal.time = date
            // Clear time to group strictly by day
            cal.set(Calendar.HOUR_OF_DAY, 0)
            cal.set(Calendar.MINUTE, 0)
            cal.set(Calendar.SECOND, 0)
            cal.set(Calendar.MILLISECOND, 0)
            cal.timeInMillis
        } catch (e: Exception) {
            null
        }
    }.sortedDescending() // most recent first

    if (calendarList.isEmpty()) return 0

    var streak = 0
    val todayCal = Calendar.getInstance().apply {
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    
    // Check if user has logged today or yesterday to continue streak
    val todayMs = todayCal.timeInMillis
    val yesterdayMs = todayMs - 24 * 60 * 60 * 1000L

    val latestMs = calendarList.first()
    if (latestMs != todayMs && latestMs != yesterdayMs) {
        return 0 // Streak broken if no log today or yesterday
    }

    var expectedMs = latestMs
    for (ms in calendarList) {
        if (ms == expectedMs) {
            streak++
            expectedMs -= 24 * 60 * 60 * 1000L // look for day before
        } else if (ms > expectedMs) {
            // Duplicate date, ignore and continue
            continue
        } else {
            // Gap detected, streak ends
            break
        }
    }
    return streak
}
