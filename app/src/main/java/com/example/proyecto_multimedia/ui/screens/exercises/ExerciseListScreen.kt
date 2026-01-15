package com.example.proyecto_multimedia.ui.screens.exercises

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.proyecto_multimedia.repository.ExerciseRepository
import com.example.proyecto_multimedia.ui.components.CardExercise
import com.example.proyecto_multimedia.models.Exercise
import com.example.proyecto_multimedia.repository.ProfileRepository
import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.ui.theme.Proyecto_multimediaTheme
import io.github.jan.supabase.auth.auth

@Composable
fun ExerciseListScreen(modifier: Modifier = Modifier, navController: NavController) {

    var exercises by remember { mutableStateOf<List<Exercise>>(emptyList()) }
    var isLoading by remember { mutableStateOf(true) }
    val repository = remember { ExerciseRepository() }

    var profileId by remember { mutableStateOf<Int?>(null) }
    val profileRepository = remember { ProfileRepository() }

    LaunchedEffect(Unit) {
        try {
            exercises = repository.getExercicses()
            val user = SupabaseClient.client.auth.currentUserOrNull()
            if (user != null) {
                val profile = profileRepository.getProfile(user.id)
                profileId = profile.id
            }
        } catch (e: Exception) {
            println("Error cargando ejercicios: ${e.message}")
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
        LazyColumn(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            items(exercises) {
                CardExercise(
                    it.picture,
                    it.name,
                    it.description,
                    it.difficult,
                    getLevelColor(it.difficult)
                ) {
                    navController.navigate("TrackingScreen/${it.id}/$profileId/0/0/0")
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

fun getLevelColor(level: String): Color {
    return when (level.lowercase()) {
        "beginner" -> Color(0xFF385b3a)
        "intermediate" -> Color(0xFFFEB900)
        "advanced" -> Color(0xFF401414)
        else -> Color.Gray
    }
}

@Preview(showBackground = true)
@Composable
fun ExerciseListScreenPreview() {
    Proyecto_multimediaTheme {
        val previewNavController = rememberNavController()
        ExerciseListScreen(navController = previewNavController)
    }
}