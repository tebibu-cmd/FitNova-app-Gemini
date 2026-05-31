package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.AiPlannerState
import com.example.viewmodel.DailyWorkoutDay
import com.example.viewmodel.FitnessViewModel
import com.example.ui.theme.*

@Composable
fun PlannerScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val userProfile by viewModel.userProfile.collectAsState()
    val aiPlannerState by viewModel.aiPlannerState.collectAsState()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Planner Header banner
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FitNovaLightGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(CircleShape)
                            .background(FitNovaSoftGreenValue),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.AutoAwesome,
                            contentDescription = "Generator Icon",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "AI TRAINING PLANNER",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "FitNova Core Coach",
                            color = FitNovaWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Tailored to: ${userProfile.fitnessGoal} • ${userProfile.activityLevel}",
                            color = FitNovaMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Handle states of the Generator
        when (val state = aiPlannerState) {
            is AiPlannerState.Idle -> {
                item {
                    EmptyPlannerView(
                        goalName = userProfile.fitnessGoal,
                        weight = userProfile.weightKg,
                        height = userProfile.heightCm,
                        onGenerate = { viewModel.triggerGenerateWorkoutPlan() }
                    )
                }
            }

            is AiPlannerState.Loading -> {
                item {
                    LoadingPlannerView()
                }
            }

            is AiPlannerState.Success -> {
                // Header Coach greeting
                item {
                    CoachIntroCard(intro = state.coachIntro)
                }

                // Sub-heading
                item {
                    Text(
                        text = "Weekly Activity Blueprint",
                        color = FitNovaWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Daily plans expansion
                items(state.dailyPlan) { dayPlan ->
                    DailyPlanCard(
                        dayPlan = dayPlan,
                        onAddWorkoutToHistory = { name, burn ->
                            // Fast shortcut log
                            viewModel.logWorkout(name, "Strength", 45, burn)
                        }
                    )
                }

                // Coach Checklists / Key Success Tips
                item {
                    Text(
                        text = "Success Accelerators",
                        color = FitNovaWhite,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(top = 8.dp)
                    )
                }

                item {
                    SuccessTipsCard(tips = state.successTips)
                }

                // Re-build Button CTA
                item {
                    Button(
                        onClick = { viewModel.triggerGenerateWorkoutPlan() },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(52.dp)
                            .testTag("generate_workout_plan_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitNovaMediumGray,
                            contentColor = FitNovaNeonGreen
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Sync",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Regenerate Plan with AI",
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                    }
                }
            }

            is AiPlannerState.Error -> {
                item {
                    ErrorPlannerView(
                        msg = state.message,
                        onRetry = { viewModel.triggerGenerateWorkoutPlan() }
                    )
                }
            }
        }
    }
}

@Composable
fun EmptyPlannerView(
    goalName: String,
    weight: Float,
    height: Float,
    onGenerate: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Icon(
                imageVector = Icons.Default.DashboardCustomize,
                contentDescription = "Optimize",
                tint = FitNovaNeonGreen,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "No Active Workout Plan",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(
                text = "FitNova Coach AI is ready to synthesize a customized high-performance training routine targeting '$goalName' based on your current physical stats ($weight kg, $height cm).",
                color = FitNovaMutedText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center,
                lineHeight = 20.sp
            )

            Button(
                onClick = onGenerate,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("generate_workout_plan_button"),
                colors = ButtonDefaults.buttonColors(
                    containerColor = FitNovaNeonGreen,
                    contentColor = FitNovaBlack
                ),
                shape = RoundedCornerShape(12.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.FlashOn,
                    contentDescription = "Flash",
                    tint = FitNovaBlack
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Generate AI Plan Now",
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )
            }
        }
    }
}

@Composable
fun LoadingPlannerView() {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            CircularProgressIndicator(
                color = FitNovaNeonGreen,
                strokeWidth = 4.dp,
                modifier = Modifier.size(48.dp)
            )

            Text(
                text = "Synthesizing AI Strategy...",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp
            )

            Text(
                text = "Structuring training splits, calculated calorie burns, optimal volume distribution, and adaptive physical restoration guidelines.",
                color = FitNovaMutedText,
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 18.sp
            )
        }
    }
}

@Composable
fun CoachIntroCard(intro: String) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .border(BorderStroke(1.dp, FitNovaCardBorder), RoundedCornerShape(16.dp)),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Psychology,
                    contentDescription = "Coach AI Head",
                    tint = FitNovaNeonGreen,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = "COACH NOTES",
                    color = FitNovaNeonGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 12.sp,
                    letterSpacing = 1.sp
                )
            }
            Text(
                text = intro,
                color = FitNovaWhite,
                fontSize = 14.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium
            )
        }
    }
}

@Composable
fun DailyPlanCard(
    dayPlan: DailyWorkoutDay,
    onAddWorkoutToHistory: (String, Int) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(12.dp),
        border = BorderStroke(1.dp, if (expanded) FitNovaCardBorder else FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier
                .clickable { expanded = !expanded }
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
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
                        Text(
                            text = dayPlan.day.firstOrNull()?.toString()?.uppercase() ?: "W",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 16.sp
                        )
                    }

                    Column {
                        Text(
                            text = dayPlan.day,
                            color = FitNovaWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 15.sp
                        )
                        Row(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${dayPlan.duration} • ${dayPlan.intensity}",
                                color = FitNovaMutedText,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "•",
                                color = FitNovaMutedText,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "~${dayPlan.caloriesBurned} kcal",
                                color = FitNovaNeonGreen,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Icon(
                    imageVector = if (expanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                    contentDescription = "Expand Split",
                    tint = FitNovaWhite
                )
            }

            AnimatedVisibility(
                visible = expanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    modifier = Modifier.padding(top = 8.dp)
                ) {
                    Divider(color = FitNovaLightGray, thickness = 1.dp)

                    dayPlan.exercises.forEachIndexed { i, exercise ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Text(
                                text = "${i + 1}.",
                                color = FitNovaNeonGreen,
                                fontWeight = FontWeight.Black,
                                fontSize = 14.sp
                            )

                            Column(modifier = Modifier.weight(1f)) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    Text(
                                        text = exercise.name,
                                        color = FitNovaWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 14.sp
                                    )
                                    Text(
                                        text = "${exercise.sets} sets x ${exercise.reps}",
                                        color = FitNovaNeonGreen,
                                        fontWeight = FontWeight.Medium,
                                        fontSize = 12.sp
                                    )
                                }
                                if (exercise.tip.isNotBlank()) {
                                    Spacer(modifier = Modifier.height(2.dp))
                                    Text(
                                        text = exercise.tip,
                                        color = FitNovaMutedText,
                                        fontSize = 11.sp,
                                        lineHeight = 15.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Direct shortcut logging button
                    var workoutLogged by remember { mutableStateOf(false) }

                    Button(
                        onClick = {
                            onAddWorkoutToHistory(dayPlan.day, dayPlan.caloriesBurned)
                            workoutLogged = true
                        },
                        enabled = !workoutLogged,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(40.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (workoutLogged) FitNovaMediumGray else FitNovaNeonGreen,
                            contentColor = if (workoutLogged) FitNovaMutedText else FitNovaBlack
                        ),
                        shape = RoundedCornerShape(8.dp)
                    ) {
                        Icon(
                            imageVector = if (workoutLogged) Icons.Default.CheckCircle else Icons.Default.DirectionsRun,
                            contentDescription = "Log",
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = if (workoutLogged) "Workout Logged to History" else "Mark Workout as Logged",
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun SuccessTipsCard(tips: List<String>) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            tips.forEach { tip ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Bullet",
                        tint = FitNovaNeonGreen,
                        modifier = Modifier
                            .size(18.dp)
                            .padding(top = 2.dp)
                    )
                    Text(
                        text = tip,
                        color = FitNovaWhite,
                        fontSize = 13.sp,
                        lineHeight = 18.sp
                    )
                }
            }
        }
    }
}

@Composable
fun ErrorPlannerView(msg: String, onRetry: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, FitNovaLightGray)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.Default.Warning,
                contentDescription = "Warning",
                tint = Color.Red,
                modifier = Modifier.size(36.dp)
            )
            Text(
                text = "Generation Error",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp
            )
            Text(
                text = msg,
                color = FitNovaMutedText,
                fontSize = 14.sp,
                textAlign = TextAlign.Center
            )
            Button(
                onClick = onRetry,
                colors = ButtonDefaults.buttonColors(containerColor = FitNovaNeonGreen, contentColor = FitNovaBlack),
                shape = RoundedCornerShape(8.dp)
            ) {
                Text("Retry Now")
            }
        }
    }
}
