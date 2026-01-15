package com.example.proyecto_multimedia.ui.screens.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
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
import com.example.proyecto_multimedia.models.WorkoutExercise
import com.example.proyecto_multimedia.repository.WorkoutRepository
import com.example.proyecto_multimedia.ui.components.workout.ExerciseDetailCard

@Composable
fun WorkoutDetailScreen(modifier: Modifier = Modifier, navController: NavController, workoutId: Int, profileId: Int) {
    val repository = remember { WorkoutRepository() }
    var exercises by remember { mutableStateOf<List<WorkoutExercise>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }

    LaunchedEffect(workoutId) {
        try {
            exercises = repository.getWorkoutExercises(workoutId)
        } catch (e: Exception) {
            println("Error: ${e.message}")
        } finally {
            isLoading = false
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Black, Color(0xff1a1c12)),
                    start = Offset.Zero,
                    end = Offset.Infinite
                )
            )
    ) {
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

        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            LazyColumn(modifier = Modifier.weight(1f)) {
                items(exercises) { item ->
                    ExerciseDetailCard(item)
                }
            }

            Button(
                onClick = {
                    val firstExercise = exercises.minByOrNull { it.orderIndex }

                    firstExercise?.let {
                        navController.navigate("TrackingScreen/${it.exerciseId}/$profileId/$workoutId/${it.orderIndex}/${it.reps}")
                    }
                },
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEB900),
                    contentColor = Color.Black
                ),
                shape = RoundedCornerShape(10.dp)
            ) {
                Text(
                    text = "Start Workout",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 16.sp
                )
            }
        }

    }
}