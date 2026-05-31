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
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.entity.CalorieLogEntity
import com.example.viewmodel.FitnessViewModel
import com.example.ui.theme.*

@Composable
fun CalorieScreen(
    viewModel: FitnessViewModel,
    modifier: Modifier = Modifier
) {
    val profile by viewModel.userProfile.collectAsState()
    val calorieLogs by viewModel.calorieLogs.collectAsState()

    val totalCalConsumed = calorieLogs.sumOf { it.calories }
    val budget = profile.targetDailyCalories
    val remaining = (budget - totalCalConsumed).coerceAtLeast(0)
    val progress = if (budget > 0) totalCalConsumed.toFloat() / budget else 0f

    // Inputs
    var foodNameInput by remember { mutableStateOf("") }
    var caloriesInput by remember { mutableStateOf("") }
    val mealTypes = listOf("Breakfast", "Lunch", "Dinner", "Snack")
    var selectedMealType by remember { mutableStateOf(mealTypes.first()) }

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .background(FitNovaBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
        contentPadding = PaddingValues(top = 16.dp, bottom = 100.dp)
    ) {
        // Calorie Header Banner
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
                            imageVector = Icons.Default.RestaurantMenu,
                            contentDescription = "Cal Calc Icon",
                            tint = FitNovaNeonGreen,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "METABOLIC INGEST",
                            color = FitNovaNeonGreen,
                            fontWeight = FontWeight.Black,
                            fontSize = 11.sp,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Calorie Fuel Tracker",
                            color = FitNovaWhite,
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Monitor daily energetic foods and meals",
                            color = FitNovaMutedText,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Daily Calorie Progress Card
        item {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Daily Budget Tally",
                                color = FitNovaMutedText,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold
                            )
                            Row(verticalAlignment = Alignment.Bottom) {
                                Text(
                                    text = "$totalCalConsumed",
                                    color = FitNovaNeonGreen,
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Black
                                )
                                Text(
                                    text = " / $budget kcal",
                                    color = FitNovaWhite,
                                    fontSize = 16.sp,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(bottom = 4.dp)
                                )
                            }
                        }

                        // Remaining Card
                        Column(
                            horizontalAlignment = Alignment.End
                        ) {
                            Text(
                                text = "Remaining",
                                color = FitNovaMutedText,
                                fontSize = 12.sp
                            )
                            Text(
                                text = "$remaining kcal",
                                color = FitNovaWhite,
                                fontSize = 18.sp,
                                fontWeight = FontWeight.Black
                            )
                        }
                    }

                    // Progress bar
                    LinearProgressIndicator(
                        progress = { progress.coerceIn(0f, 1f) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(10.dp)
                            .clip(CircleShape),
                        color = if (totalCalConsumed > budget) Color.Red else FitNovaNeonGreen,
                        trackColor = FitNovaLightGray
                    )
                }
            }
        }

        // Log Food Input Form
        item {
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
                    Text(
                        text = "Log Foods Intake",
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 15.sp
                    )

                    // Food name input
                    OutlinedTextField(
                        value = foodNameInput,
                        onValueChange = { foodNameInput = it },
                        label = { Text("Food / Meal Name") },
                        placeholder = { Text("e.g. Scrambled Eggs & Avocado") },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("food_name_input_field"),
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

                    // Calorie input
                    OutlinedTextField(
                        value = caloriesInput,
                        onValueChange = { caloriesInput = it },
                        label = { Text("Calorie Value (kcal)") },
                        placeholder = { Text("e.g. 320") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("calories_input_field"),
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

                    // Horizontal meal type horizontal pills selector
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = "Meal Classification:",
                            color = FitNovaMutedText,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            mealTypes.forEach { type ->
                                val selected = selectedMealType == type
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
                                        .clickable { selectedMealType = type }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = type,
                                        color = if (selected) FitNovaNeonGreen else FitNovaMutedText,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 11.sp
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    // Log food button
                    Button(
                        onClick = {
                            val calVal = caloriesInput.toIntOrNull() ?: 0
                            if (foodNameInput.isNotBlank() && calVal > 0) {
                                viewModel.logCalorieItem(foodNameInput, calVal, selectedMealType)
                                // Reset inputs
                                foodNameInput = ""
                                caloriesInput = ""
                            }
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .testTag("add_calorie_button"),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = FitNovaNeonGreen,
                            contentColor = FitNovaBlack
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text(
                            text = "Submit Intake Log",
                            fontWeight = FontWeight.Black,
                            fontSize = 15.sp
                        )
                    }
                }
            }
        }

        // Today's Meal Streams
        item {
            Text(
                text = "Today's Logged Items",
                color = FitNovaWhite,
                fontWeight = FontWeight.Bold,
                fontSize = 16.sp,
                modifier = Modifier.padding(top = 8.dp)
            )
        }

        if (calorieLogs.isEmpty()) {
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
                                imageVector = Icons.Default.Restaurant,
                                contentDescription = "plate",
                                tint = FitNovaMutedText,
                                modifier = Modifier.size(32.dp)
                            )
                            Spacer(modifier = Modifier.height(8.dp))
                            Text(
                                "No nutritious items recorded for this date",
                                color = FitNovaMutedText,
                                fontSize = 14.sp
                            )
                        }
                    }
                }
            }
        } else {
            items(calorieLogs) { meal ->
                MealIntakeItem(
                    meal = meal,
                    onDelete = { viewModel.deleteCalorieItem(meal.id) }
                )
            }
        }
    }
}

@Composable
fun MealIntakeItem(
    meal: CalorieLogEntity,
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
                modifier = Modifier.weight(1f),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Colored small tag mapping meals
                Box(
                    modifier = Modifier
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(getMealColor(meal.mealType).copy(alpha = 0.15f))
                        .border(BorderStroke(1.dp, getMealColor(meal.mealType)), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = meal.mealType.firstOrNull()?.toString() ?: "S",
                        color = getMealColor(meal.mealType),
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp
                    )
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = meal.foodName,
                        color = FitNovaWhite,
                        fontWeight = FontWeight.Bold,
                        fontSize = 14.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = meal.mealType,
                        color = FitNovaMutedText,
                        fontSize = 11.sp
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "${meal.calories} kcal",
                    color = FitNovaWhite,
                    fontWeight = FontWeight.Black,
                    fontSize = 15.sp
                )

                IconButton(
                    onClick = onDelete,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Delete,
                        contentDescription = "Remove Meal Entry",
                        tint = Color.Red.copy(alpha = 0.8f),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

fun getMealColor(mealType: String): Color {
    return when (mealType.lowercase()) {
        "breakfast" -> FitNovaNeonGreen
        "lunch" -> FitNovaWaterBlue
        "dinner" -> FitNovaCalorieOrange
        else -> Color(0xFFE040FB) // Snack Purple
    }
}
