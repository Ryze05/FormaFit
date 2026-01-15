package com.example.proyecto_multimedia.ui.screens.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto_multimedia.models.Workout
import com.example.proyecto_multimedia.repository.ProfileRepository
import com.example.proyecto_multimedia.repository.WorkoutRepository
import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.ui.components.workout.WorkoutCard
import io.github.jan.supabase.auth.auth

@Composable
fun WorkoutsListScreen(modifier: Modifier = Modifier, navController: NavController) {

    val repository = remember { WorkoutRepository() }
    val profileRepository = remember { ProfileRepository() }

    var profileId by remember { mutableStateOf<Int?>(null) }
    var workouts by remember { mutableStateOf<List<Workout>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(Unit) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull()
            if (user != null) {
                val profile = profileRepository.getProfile(user.id)
                profileId = profile.id
                workouts = repository.getWorkouts(profile.id)
            }
        } catch (e: Exception) {
            println("Error cargando datos: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Black, Color(0xff323424)),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
    ) {
        Column(modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    "You have ${workouts.size} workouts",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )

                IconButton(onClick = { navController.navigate("CreateWorkout/${profileId}") }) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color(0xFFFEB900))
                }
            }

            if (workouts.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("You don't have any saved workouts yet", color = Color.Gray, fontWeight = FontWeight.Light)
                }
            } else {
                LazyColumn(modifier = Modifier.padding(top = 16.dp)) {
                    items(workouts) { workout ->
                        WorkoutCard(workout, navController, profileId) {
                            workouts = workouts.filter { it.id != workout.id }
                        }
                    }
                }
            }
        }

        if (isLoading) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = 0.7f))
                    .pointerInput(Unit) {
                        detectTapGestures { }
                    },
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    CircularProgressIndicator(
                        color = Color(0xFFFFC107),
                        strokeWidth = 4.dp
                    )
                    Spacer(modifier = Modifier.height(16.dp))
                    Text("Charging...", color = Color.White)
                }
            }
        }
    }
}