package com.example.proyecto_multimedia.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.material.icons.filled.Blind
import androidx.compose.material.icons.filled.FormatListNumbered
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Sports
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController

@Composable
fun NavigationBar(navController: NavController) {
    var selectedItem by remember { mutableStateOf(0) }

    NavigationBar(
        containerColor = Color(0xFF1E1E1E),
        tonalElevation = 4.dp
    ) {
        Destination.entries.forEachIndexed { index, destination ->

            NavigationBarItem(
                icon = {
                    Icon(
                        imageVector =destination.icon,
                        contentDescription = destination.contentDescription,
                        //tint = if (isSelected) Color(0xFFFEB900) else Color(0xFF888888)
                    )
                },
                label = {
                    Text(
                        destination.label,
                        //color = if (isSelected) Color(0xFFFEB900) else Color(0xFF888888)
                    )
                },
                selected = selectedItem == index,
                colors = NavigationBarItemDefaults.colors(
                    indicatorColor = Color(0xFF1E1E1E),
                    selectedIconColor = Color(0xFFFEB900),
                    unselectedIconColor = Color(0xFF888888),
                    selectedTextColor = Color(0xFFFEB900),
                    unselectedTextColor = Color(0xFF888888),
                ),
                onClick = {
                    selectedItem = index
                    //Log.d("Navigation", "Navigation to ${destination.route}")
                    navController.navigate(destination.route)
                }
            )
        }
    }
}

enum class Destination(
    val route: String,
    val icon: ImageVector,
    val label: String,
    val contentDescription: String
) {
    EXERCISELIST(
        route = "ExerciseList",
        icon = Icons.Filled.Home,
        label = "Exercises",
        contentDescription = "Go to ExerciseList"
    ),
    WORKOUT(
        route = "WorkoutsList",
        icon = Icons.Filled.FormatListNumbered,
        label = "MyWorkouts",
        contentDescription = "Go to Workout"
    ),
    IACOACH(
        route = "AiCoach",
        icon = Icons.Filled.Sports,
        label = "AI Coach",
        contentDescription = "Go to IA Coach"
    ),
    PROFILE(
        route = "Profile",
        icon = Icons.Filled.AccountCircle,
        label = "Profile",
        contentDescription = "Go to Profile"
    )
}