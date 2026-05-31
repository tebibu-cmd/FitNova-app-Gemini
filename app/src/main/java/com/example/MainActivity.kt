package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.screens.*
import com.example.ui.theme.*
import com.example.viewmodel.FitnessScreen
import com.example.viewmodel.FitnessViewModel

class MainActivity : ComponentActivity() {

    private val viewModel: FitnessViewModel by viewModels {
        FitnessViewModel.Factory(application)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            FitNovaTheme {
                val activeScreen by viewModel.activeScreen.collectAsState()

                Scaffold(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(FitNovaBlack),
                    bottomBar = {
                        FitNovaNavigationBar(
                            currentScreen = activeScreen,
                            onTabSelected = { screen -> viewModel.navigateTo(screen) }
                        )
                    }
                ) { innerPadding ->
                    // Full-bleed edge-to-edge container that fits dynamically
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                            .background(FitNovaBlack)
                    ) {
                        Crossfade(
                            targetState = activeScreen,
                            animationSpec = tween(300),
                            label = "ScreenTransition"
                        ) { screen ->
                            when (screen) {
                                FitnessScreen.HOME -> DashboardScreen(viewModel = viewModel)
                                FitnessScreen.PLANNER -> PlannerScreen(viewModel = viewModel)
                                FitnessScreen.BMI -> BmiScreen(viewModel = viewModel)
                                FitnessScreen.CALORIES -> CalorieScreen(viewModel = viewModel)
                                FitnessScreen.PROGRESS -> ProgressScreen(viewModel = viewModel)
                                FitnessScreen.PROFILE -> ProfileScreen(viewModel = viewModel)
                            }
                        }
                    }
                }
            }
        }
    }
}

data class NavItem(
    val screen: FitnessScreen,
    val icon: ImageVector,
    val label: String,
    val tag: String
)

@Composable
fun FitNovaNavigationBar(
    currentScreen: FitnessScreen,
    onTabSelected: (FitnessScreen) -> Unit
) {
    val items = listOf(
        NavItem(FitnessScreen.HOME, Icons.Default.Home, "Home", "nav_home"),
        NavItem(FitnessScreen.PLANNER, Icons.Default.AutoAwesome, "Planner", "nav_planner"),
        NavItem(FitnessScreen.BMI, Icons.Default.Calculate, "BMI", "nav_bmi"),
        NavItem(FitnessScreen.CALORIES, Icons.Default.RestaurantMenu, "Fuel", "nav_calories"),
        NavItem(FitnessScreen.PROGRESS, Icons.Default.BarChart, "Analysis", "nav_progress"),
        NavItem(FitnessScreen.PROFILE, Icons.Default.Person, "Profile", "nav_profile")
    )

    NavigationBar(
        modifier = Modifier
            .fillMaxWidth()
            .height(84.dp)
            .clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp)),
        containerColor = FitNovaDarkGray,
        tonalElevation = 8.dp,
        windowInsets = WindowInsets.navigationBars
    ) {
        items.forEach { item ->
            val isSelected = currentScreen == item.screen
            NavigationBarItem(
                selected = isSelected,
                onClick = { onTabSelected(item.screen) },
                icon = {
                    Icon(
                        imageVector = item.icon,
                        contentDescription = item.label,
                        tint = if (isSelected) FitNovaBlack else FitNovaMutedText,
                        modifier = Modifier.size(20.dp)
                    )
                },
                label = {
                    Text(
                        text = item.label,
                        color = if (isSelected) FitNovaNeonGreen else FitNovaMutedText,
                        fontSize = 10.sp,
                        fontWeight = if (isSelected) FontWeight.Black else FontWeight.Bold
                    )
                },
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = FitNovaNeonGreen,
                    selectedIconColor = FitNovaBlack,
                    unselectedIconColor = FitNovaMutedText
                ),
                modifier = Modifier.testTag(item.tag)
            )
        }
    }
}
