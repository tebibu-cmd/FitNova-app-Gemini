package com.example.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.viewmodel.FitnessViewModel
import com.example.ui.theme.*

@Composable
fun ProfileScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()

    // Form inputs state
    var name by remember { mutableStateOf("") }
    var age by remember { mutableStateOf("") }
    var weightStr by remember { mutableStateOf("") }
    var heightStr by remember { mutableStateOf("") }
    var dailyCaloriesStr by remember { mutableStateOf("") }
    var dailyWaterStr by remember { mutableStateOf("") }

    val genders = listOf("Male", "Female", "Other")
    var selectedGender by remember { mutableStateOf(genders.first()) }

    val goals = listOf("Lose Weight", "Gain Muscle", "Stay Active", "Build Endurance")
    var selectedGoal by remember { mutableStateOf(goals.first()) }

    val activityLevels = listOf("Sedentary", "Moderately Active", "Very Active")
    var selectedActivityLevel by remember { mutableStateOf(activityLevels.first()) }

    var saveSuccessful by remember { mutableStateOf(false) }

    // Read values strictly from current database values
    LaunchedEffect(profile) {
        name = profile.name
        age = profile.age.toString()
        weightStr = profile.weightKg.toString()
        heightStr = profile.heightCm.toString()
        dailyCaloriesStr = profile.targetDailyCalories.toString()
        dailyWaterStr = profile.targetDailyWaterMl.toString()
        if (profile.gender in genders) selectedGender = profile.gender
        if (profile.fitnessGoal in goals) selectedGoal = profile.fitnessGoal
        if (profile.activityLevel in activityLevels) selectedActivityLevel = profile.activityLevel
    }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Profile Header Banner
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
                            imageVector = Icons.Default.Person,
                            contentDescription = "Profile Icon",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "ACCOUNT STATUS",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Athlete Profile",
                            color = FitNovaWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Adjust targeted metrics and workout variables",
                            color = FitNovaMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Compliant Security Warning Notice Block
        item {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = FitNovaDarkGray),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, FitNovaCardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Security,
                            contentDescription = "Shield",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "SECURE COCH CONFIGURES",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }

                    Text(
                        text = "Security Warning: I have included your API keys in the generated APK file for this prototype. Please be aware that Android APKs can be easily decompiled, and these keys can be extracted by anyone who has access to the file. Do not share this APK file publicly or with unauthorized individuals to prevent potential misuse.",
                        color = FitNovaWhite.copy(alpha = 0.9f),
                        fontSize = 11.sp,
                        lineHeight = 15.sp
                    )

                    Divider(color = FitNovaLightGray, modifier = Modifier.padding(vertical = 4.dp))

                    Text(
                        text = "To customize the intelligence levels of your training strategies, adjust the GEMINI_API_KEY directly inside the Google AI Studio Secrets workspace panel.",
                        color = FitNovaMutedText,
                        fontSize = 10.sp,
                        lineHeight = 14.sp
                    )
                }
            }
        }

        // Profile Editing Fields Form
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
                        text = "Edit Core Metrics",
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    // User Name Field
                    OutlinedTextField(
                        value = name,
                        onValueChange = { name = it },
                        label = { Text("Athlete Full Name") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("profile_name_field"),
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

                    // Side-by-side age, weight and height
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = age,
                            onValueChange = { age = it },
                            label = { Text("Age") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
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
                            value = weightStr,
                            onValueChange = { weightStr = it },
                            label = { Text("Weight (kg)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1.2f),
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
                            value = heightStr,
                            onValueChange = { heightStr = it },
                            label = { Text("Height (cm)") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            modifier = Modifier.weight(1.2f),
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

                    // Gender pills selection row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Gender:",
                            color = FitNovaMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            genders.forEach { gen ->
                                val selected = selectedGender == gen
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
                                        .clickable { selectedGender = gen }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = gen,
                                        color = if (selected) FitNovaNeonGreen else FitNovaMutedText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 12.sp
                                    )
                                }
                            }
                        }
                    }

                    // Fitness Goal chips selection row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Ultimate Training Goal:",
                            color = FitNovaMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        goals.chunked(2).forEach { goalRow ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                goalRow.forEach { goal ->
                                    val selected = selectedGoal == goal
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
                                            .clickable { selectedGoal = goal }
                                            .padding(vertical = 10.dp),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Text(
                                            text = goal,
                                            color = if (selected) FitNovaNeonGreen else FitNovaMutedText,
                                            fontWeight = FontWeight.Bold,
                                            fontSize = 12.sp
                                        )
                                    }
                                }
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                        }
                    }

                    // Activity levels selection row
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Conditioning Level:",
                            color = FitNovaMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            activityLevels.forEach { level ->
                                val selected = selectedActivityLevel == level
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
                                        .clickable { selectedActivityLevel = level }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = level.split(" ").first(), // shorten to Sedentary, Moderately, Very
                                        color = if (selected) FitNovaNeonGreen else FitNovaMutedText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    // Side-by-side Target Intake goals
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = dailyCaloriesStr,
                            onValueChange = { dailyCaloriesStr = it },
                            label = { Text("Calorie Target") },
                            placeholder = { Text("e.g. 2500") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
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
                            value = dailyWaterStr,
                            onValueChange = { dailyWaterStr = it },
                            label = { Text("Water Target (ml)") },
                            placeholder = { Text("e.g. 3000") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            modifier = Modifier.weight(1f),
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

                    Spacer(modifier = Modifier.height(4.dp))

                    // Save Button
                    Button(
                        onClick = {
                            val ageVal = age.toIntOrNull() ?: profile.age
                            val weightVal = weightStr.toFloatOrNull() ?: profile.weightKg
                            val heightVal = heightStr.toFloatOrNull() ?: profile.heightCm
                            val calVal = dailyCaloriesStr.toIntOrNull() ?: profile.targetDailyCalories
                            val waterVal = dailyWaterStr.toIntOrNull() ?: profile.targetDailyWaterMl

                            viewModel.updateProfile(
                                name = name,
                                age = ageVal,
                                gender = selectedGender,
                                weight = weightVal,
                                height = heightVal,
                                goal = selectedGoal,
                                level = selectedActivityLevel,
                                targetCal = calVal,
                                targetWater = waterVal
                            )
                            saveSuccessful = true
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(50.dp)
                            .testTag("save_profile_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitNovaNeonGreen,
                            contentColor = FitNovaBlack
                        ),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(
                            imageVector = if (saveSuccessful) Icons.Default.CheckCircle else Icons.Default.Save,
                            contentDescription = "Save Icon",
                            tint = FitNovaBlack
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (saveSuccessful) "Profile Metrics Saved Successfully" else "Save Account Profile Metrics",
                            fontWeight = FontWeight.Black,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }
    }
}
