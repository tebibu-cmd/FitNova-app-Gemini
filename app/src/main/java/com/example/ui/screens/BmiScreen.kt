package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.FitnessViewModel
import com.example.ui.theme.*
import kotlin.math.roundToInt

@Composable
fun BmiScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()

    // Hold input state initialized from profile
    var weightInput by remember { mutableStateOf(profile.weightKg.toString()) }
    var heightInput by remember { mutableStateOf(profile.heightCm.toString()) }

    var calculatedBmi by remember { mutableStateOf<Float?>(null) }
    var classification by remember { mutableStateOf("") }
    var classificationColor by remember { mutableStateOf(FitNovaNeonGreen) }
    var bmiAdvice by remember { mutableStateOf("") }

    // Synchronize initial input if profile completes loading
    LaunchedEffect(profile) {
        if (weightInput.isEmpty() || weightInput == "0.0") {
            weightInput = profile.weightKg.toString()
        }
        if (heightInput.isEmpty() || heightInput == "0.0") {
            heightInput = profile.heightCm.toString()
        }
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // BMI Header Banner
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
                            imageVector = Icons.Default.Calculate,
                            contentDescription = "BMI Calc Icon",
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
                            text = "BMI Index Calculator",
                            color = FitNovaWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Track physical body composition variables",
                            color = FitNovaMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Input Form Card
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, FitNovaLightGray)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Text(
                        text = "Enter Athlete Metrics",
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    // Weight Input
                    OutlinedTextField(
                        value = weightInput,
                        onValueChange = { weightInput = it },
                        label = { Text("Body Weight (kg)") },
                        placeholder = { Text("e.g. 78.5") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("weight_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FitNovaNeonGreen,
                            unfocusedBorderColor = FitNovaLightGray,
                            focusedLabelColor = FitNovaNeonGreen,
                            unfocusedLabelColor = FitNovaMutedText,
                            focusedTextColor = FitNovaWhite,
                            unfocusedTextColor = FitNovaWhite
                        ),
                        singleLine = true
                    )

                    // Height Input
                    OutlinedTextField(
                        value = heightInput,
                        onValueChange = { heightInput = it },
                        label = { Text("Body Height (cm)") },
                        placeholder = { Text("e.g. 180") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("height_input_field"),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = FitNovaNeonGreen,
                            unfocusedBorderColor = FitNovaLightGray,
                            focusedLabelColor = FitNovaNeonGreen,
                            unfocusedLabelColor = FitNovaMutedText,
                            focusedTextColor = FitNovaWhite,
                            unfocusedTextColor = FitNovaWhite
                        ),
                        singleLine = true
                    )

                    Spacer(modifier = Modifier.height(4.dp))

                    // Compute Button
                    Button(
                        onClick = {
                            val w = weightInput.toFloatOrNull() ?: 0f
                            val h = heightInput.toFloatOrNull() ?: 0f
                            if (w > 0 && h > 0) {
                                val hMeters = h / 100f
                                val bmi = w / (hMeters * hMeters)
                                calculatedBmi = bmi

                                // Classify
                                when {
                                    bmi < 18.5f -> {
                                        classification = "Underweight"
                                        classificationColor = FitNovaActiveBmiYellow
                                        bmiAdvice = "Priority nutrition: Increase wholesome calorie intake with complex carbs and quality proteins to support healthy weight gain."
                                    }
                                    bmi in 18.5f..24.99f -> {
                                        classification = "Healthy / Normal Weight"
                                        classificationColor = FitNovaActiveBmiGreen
                                        bmiAdvice = "Aesthetic performance: You are in the optimal health zone! Maintain this state with sustained strength training and rich hydration."
                                    }
                                    bmi in 25.0f..29.99f -> {
                                        classification = "Overweight"
                                        classificationColor = FitNovaCalorieOrange
                                        bmiAdvice = "Metabolic focus: Prioritize moderate daily calorie deficits, increase fiber intake, and boost routine cardiovascular activities."
                                    }
                                    else -> {
                                        classification = "Obese"
                                        classificationColor = FitNovaActiveBmiRed
                                        bmiAdvice = "Clinical Advisory: Focus on active lifestyle transformations, low-impact conditioning block, and targeted nutrition adjustments."
                                    }
                                }
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("calculate_bmi_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitNovaNeonGreen,
                            contentColor = FitNovaBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Calculate Athlete BMI",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // Result Card (shows on successful calculation)
        item {
            AnimatedVisibility(
                visible = calculatedBmi != null,
                enter = expandVertically() + fadeIn(),
                exit = shrinkVertically() + fadeOut()
            ) {
                val bmi = calculatedBmi ?: 0f
                val idealMin = (18.5f * (heightInput.toFloatOrNull()?.let { (it/100)*(it/100) } ?: 1f)).roundToInt()
                val idealMax = (24.9f * (heightInput.toFloatOrNull()?.let { (it/100)*(it/100) } ?: 1f)).roundToInt()

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                    shape = RoundedCornerShape(16.dp),
                    border = BorderStroke(1.dp, classificationColor.copy(alpha = 0.5f))
                ) {
                    Column(
                        modifier = Modifier.padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Text(
                            text = "Body Composition Report",
                            color = FitNovaWhite,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(
                                    text = String.format("%.1f", bmi),
                                    color = classificationColor,
                                    fontSize = 44.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = "BODY MASS INDEX (BMI)",
                                    color = FitNovaMutedText,
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(classificationColor.copy(alpha = 0.15f))
                                    .border(BorderStroke(1.dp, classificationColor), RoundedCornerShape(8.dp))
                                    .padding(horizontal = 12.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = classification.uppercase(),
                                    color = classificationColor,
                                    fontWeight = FontWeight.Black,
                                    fontSize = 12.sp
                                )
                            }
                        }

                        // Static simple scale bar representation
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("15.0", color = FitNovaMutedText, fontSize = 10.sp)
                                Text("Underweight", color = FitNovaMutedText, fontSize = 10.sp)
                                Text("Normal", color = FitNovaMutedText, fontSize = 10.sp)
                                Text("Overweight", color = FitNovaMutedText, fontSize = 10.sp)
                                Text("40.0", color = FitNovaMutedText, fontSize = 10.sp)
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(8.dp)
                                    .clip(CircleShape)
                                    .background(FitNovaLightGray)
                            ) {
                                val percent = ((bmi - 15) / (40 - 15)).coerceIn(0f, 1f)
                                Box(
                                    modifier = Modifier
                                        .fillMaxHeight()
                                        .fillMaxWidth(percent)
                                        .clip(CircleShape)
                                        .background(classificationColor)
                                )
                            }
                        }

                        // Optimal weight advice
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = FitNovaMediumGray)
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Info,
                                    contentDescription = "info",
                                    tint = FitNovaNeonGreen,
                                    modifier = Modifier.size(18.dp)
                                )
                                Column {
                                    Text(
                                        text = "Healthy Range for ${heightInput}cm Height:",
                                        color = FitNovaWhite,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                    Text(
                                        text = "$idealMin kg - $idealMax kg",
                                        color = FitNovaNeonGreen,
                                        fontWeight = FontWeight.Black,
                                        fontSize = 14.sp
                                    )
                                }
                            }
                        }

                        // Coach AI advice text
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            Text(
                                "COACH AI RECOMMENDATION:",
                                color = FitNovaNeonGreen,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.5.sp
                            )
                            Text(
                                text = bmiAdvice,
                                color = FitNovaWhite,
                                fontSize = 13.sp,
                                lineHeight = 18.sp
                            )
                        }

                        Divider(color = FitNovaLightGray)

                        // Action: Update Profile
                        var syncSuccess by remember { mutableStateOf(false) }

                        Button(
                            onClick = {
                                val w = weightInput.toFloatOrNull() ?: 0f
                                val h = heightInput.toFloatOrNull() ?: 0f
                                if (w > 0 && h > 0) {
                                    viewModel.updateProfile(
                                        name = profile.name,
                                        age = profile.age,
                                        gender = profile.gender,
                                        weight = w,
                                        height = h,
                                        goal = profile.fitnessGoal,
                                        level = profile.activityLevel,
                                        targetCal = profile.targetDailyCalories,
                                        targetWater = profile.targetDailyWaterMl
                                    )
                                    syncSuccess = true
                                }
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(46.dp)
                                .testTag("save_profile_button"),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = if (syncSuccess) FitNovaMediumGray else FitNovaSoftGreenValue,
                                contentColor = if (syncSuccess) FitNovaMutedText else FitNovaNeonGreen
                            ),
                            shape = RoundedCornerShape(10.dp),
                            border = BorderStroke(1.dp, if (syncSuccess) FitNovaLightGray else FitNovaCardBorder)
                        ) {
                            Icon(
                                imageVector = if (syncSuccess) Icons.Default.Check else Icons.Default.Calculate,
                                contentDescription = "Check",
                                tint = if (syncSuccess) FitNovaMutedText else FitNovaNeonGreen,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = if (syncSuccess) "Athlete Metrics Synced to Database" else "Sync BMI Metrics to Profile Database",
                                fontWeight = FontWeight.Bold,
                                fontSize = 12.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
