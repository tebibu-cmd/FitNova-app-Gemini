package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.WorkoutLogEntity
import com.example.viewmodel.FitnessViewModel
import com.example.viewmodel.getDateStringOffset
import com.example.viewmodel.formatDisplayDate
import com.example.ui.theme.*
import java.text.SimpleDateFormat
import java.util.*

@Composable
fun ProgressScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val allWorkoutLogs by viewModel.allWorkoutLogs.collectAsState()

    // Holds add form expansion states
    var isFormExpanded by remember { mutableStateOf(false) }

    // Form states
    var workoutNameInput by remember { mutableStateOf("") }
    val categories = listOf("Strength", "Cardio", "HIIT", "Yoga")
    var selectedCategory by remember { mutableStateOf(categories.first()) }
    var durationInput by remember { mutableStateOf("") }
    var caloriesBurnedInput by remember { mutableStateOf("") }

    // Tally totals
    val totalWorkouts = allWorkoutLogs.size
    val totalCaloriesBurned = allWorkoutLogs.sumOf { it.caloriesBurned }
    val totalDurationMinutes = allWorkoutLogs.sumOf { it.durationMinutes }

    // Map last 7 days dynamically for charting
    val last7Dates = (0 downTo -6).map { offset ->
        getDateStringOffset(offset)
    }.reversed() // earliest first

    val dailyBurns = last7Dates.map { date ->
        val logsForDate = allWorkoutLogs.filter { it.dateStr == date }
        logsForDate.sumOf { it.caloriesBurned }.toFloat()
    }

    val maxBurnVal = (dailyBurns.maxOrNull() ?: 100f).coerceAtLeast(100f)

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Progress Header Banner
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
                            imageVector = Icons.Default.BarChart,
                            contentDescription = "Analysis Icon",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "METRIC ANALYTICS",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Progress Dashboard",
                            color = FitNovaWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Analyze weekly calorie burning performance",
                            color = FitNovaMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Summary Statistics Grid Card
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
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    // Total sessions
                    StatBox(
                        stat = "$totalWorkouts",
                        label = "SESSIONS",
                        icon = Icons.Default.EventNote,
                        tint = FitNovaWhite,
                        modifier = Modifier.weight(1f)
                    )

                    // Total Burn
                    StatBox(
                        stat = "$totalCaloriesBurned",
                        label = "KCAL BURNED",
                        icon = Icons.Default.LocalFireDepartment,
                        tint = FitNovaNeonGreen,
                        modifier = Modifier.weight(1f)
                    )

                    // Total Duration
                    StatBox(
                        stat = "$totalDurationMinutes m",
                        label = "DURATION",
                        icon = Icons.Default.Timer,
                        tint = FitNovaWaterBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Custom High-Fidelity Canvas Weekly Bar Chart
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FitNovaLightGray)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Text(
                        text = "Weekly Calorie Expenditure (kcal)",
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )

                    // Draw historical chart columns with clean canvas parameters
                    Canvas(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(160.dp)
                    ) {
                        val barWidth = 18.dp.toPx()
                        val spacerWidth = (size.width - (barWidth * last7Dates.size)) / (last7Dates.size + 1)
                        val chartHeight = size.height - 24.dp.toPx()

                        // Draw baseline axis
                        drawLine(
                            color = FitNovaLightGray,
                            start = Offset(0f, chartHeight),
                            end = Offset(size.width, chartHeight),
                            strokeWidth = 1.dp.toPx()
                        )

                        // Draw bars
                        last7Dates.forEachIndexed { idx, _ ->
                            val burn = dailyBurns[idx]
                            val barHeightPercentage = (burn / maxBurnVal).coerceIn(0f, 1f)
                            val barDrawHeight = chartHeight * barHeightPercentage

                            val xOffset = spacerWidth + idx * (barWidth + spacerWidth)
                            val yOffset = chartHeight - barDrawHeight

                            // Main structural rounded rectangle
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(FitNovaNeonGreen, FitNovaNeonGreen.copy(alpha = 0.4f))
                                ),
                                topLeft = Offset(xOffset, yOffset),
                                size = Size(barWidth, barDrawHeight.coerceAtLeast(4.dp.toPx())),
                                cornerRadius = CornerRadius(4.dp.toPx(), 4.dp.toPx())
                            )
                        }
                    }

                    // Bottom Date short labels row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        last7Dates.forEach { date ->
                            Text(
                                text = parseShortDayName(date),
                                color = FitNovaMutedText,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.width(36.dp),
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        // Toggle Expand Workout Form Card
        item {
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { isFormExpanded = !isFormExpanded },
                colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (isFormExpanded) FitNovaCardBorder else FitNovaLightGray)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.AddCircle,
                            contentDescription = "Log New",
                            tint = FitNovaNeonGreen
                        )
                        Text(
                            text = "Record Physical Exercise Activity",
                            color = FitNovaWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                    Icon(
                        imageVector = if (isFormExpanded) Icons.Default.ExpandLess else Icons.Default.ExpandMore,
                        contentDescription = "exp",
                        tint = FitNovaWhite
                    )
                }
            }
        }

        // Expandable input fields form
        item {
            AnimatedVisibility(
                visible = isFormExpanded,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, FitNovaCardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        // Title
                        OutlinedTextField(
                            value = workoutNameInput,
                            onValueChange = { workoutNameInput = it },
                            label = { Text("Workout / Activity Name") },
                            placeholder = { Text("e.g. Kettlebell Deadlifts Block") },
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("workout_name_input_field"),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = FitNovaNeonGreen,
                                unfocusedBorderColor = FitNovaLightGray,
                                focusedTextColor = FitNovaWhite,
                                unfocusedTextColor = FitNovaWhite,
                                focusedLabelColor = FitNovaNeonGreen,
                                unfocusedLabelColor = FitNovaMutedText
                            ),
                            singleLine = true
                        )

                        // Category Selector
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text(
                                "Category split:",
                                color = FitNovaMutedText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                categories.forEach { cat ->
                                    val selected = selectedCategory == cat
                                    Box(
                                        modifier = Modifier
                                            .weight(1f)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(if (selected) FitNovaSoftGreenValue else FitNovaMediumGray)
                                            .border(
                                                BorderStroke(
                                                    1.dp,
                                                    if (selected) FitNovaNeonGreen else Color.Transparent
                                                ),
                                                RoundedCornerShape(8.dp)
                                            )
                                            .clickable { selectedCategory = cat }
                                            .padding(vertical = 8.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = cat,
                                            color = if (selected) FitNovaNeonGreen else FitNovaMutedText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }

                        // Side by side Inputs: duration & calories
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedTextField(
                                value = durationInput,
                                onValueChange = { durationInput = it },
                                label = { Text("Duration (mins)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("duration_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = FitNovaNeonGreen,
                                    unfocusedBorderColor = FitNovaLightGray,
                                    focusedTextColor = FitNovaWhite,
                                    unfocusedTextColor = FitNovaWhite,
                                    focusedLabelColor = FitNovaNeonGreen,
                                    unfocusedLabelColor = FitNovaMutedText
                                ),
                                singleLine = true
                            )

                            OutlinedTextField(
                                value = caloriesBurnedInput,
                                onValueChange = { caloriesBurnedInput = it },
                                label = { Text("Burned (kcal)") },
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("calories_burned_input_field"),
                                colors = OutlinedTextFieldDefaults.colors(
                                    focusedBorderColor = FitNovaNeonGreen,
                                    unfocusedBorderColor = FitNovaLightGray,
                                    focusedTextColor = FitNovaWhite,
                                    unfocusedTextColor = FitNovaWhite,
                                    focusedLabelColor = FitNovaNeonGreen,
                                    unfocusedLabelColor = FitNovaMutedText
                                ),
                                singleLine = true
                            )
                        }

                        // Submit
                        Button(
                            onClick = {
                                val mins = durationInput.toIntOrNull() ?: 0
                                val burn = caloriesBurnedInput.toIntOrNull() ?: 0
                                if (workoutNameInput.isNotBlank() && mins > 0 && burn > 0) {
                                    viewModel.logWorkout(workoutNameInput, selectedCategory, mins, burn)
                                    workoutNameInput = ""
                                    durationInput = ""
                                    caloriesBurnedInput = ""
                                    isFormExpanded = false
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("add_workout_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = FitNovaNeonGreen,
                                contentColor = FitNovaBlack
                            ),
                            shape = RoundedCornerShape(10.dp)
                        ) {
                            Text(
                                "Submit Workout Record",
                                fontWeight = FontWeight.Black,
                                fontSize = 15.sp
                            )
                        }
                    }
                }
            }
        }

        // Historic Session Item Feed
        item {
            Text(
                text = "Historical Training Logs",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (allWorkoutLogs.isEmpty()) {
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
                        Text(
                            text = "No recorded sessions in account history",
                            color = FitNovaMutedText,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        } else {
            items(allWorkoutLogs) { log ->
                HistoricalSessionRow(
                    log = log,
                    onDelete = { viewModel.deleteWorkoutLog(log.id) }
                )
            }
        }
    }
}

@Composable
fun HistoricalSessionRow(
    log: WorkoutLogEntity,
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
                        imageVector = getCategoryIcon(log.category),
                        contentDescription = "cat",
                        tint = FitNovaNeonGreen,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = log.workoutName,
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
                            text = formatDisplayDate(log.dateStr),
                            color = FitNovaMutedText,
                            fontSize = 11.sp
                        )
                        Text(
                            text = "•",
                            color = FitNovaMutedText,
                            fontSize = 10.sp
                        )
                        Text(
                            text = "${log.durationMinutes} mins",
                            color = FitNovaMutedText,
                            fontSize = 11.sp
                        )
                    }
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${log.caloriesBurned} kcal",
                    color = FitNovaNeonGreen,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Delete Session Log",
                        tint = Color.Red.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun StatBox(
    stat: String,
    label: String,
    icon: ImageVector,
    tint: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.padding(vertical = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tint,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = stat,
            color = FitNovaWhite,
            fontWeight = FontWeight.Black,
            fontSize = 18.sp
        )
        Text(
            text = label,
            color = FitNovaMutedText,
            fontSize = 9.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

fun parseShortDayName(dateStr: String): String {
    return try {
        val parser = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())
        val date = parser.parse(dateStr) ?: Date()
        val formatter = SimpleDateFormat("EEE", Locale.getDefault()) // e.g. Mon
        formatter.format(date).uppercase(Locale.getDefault())
    } catch (e: Exception) {
        "DAY"
    }
}
