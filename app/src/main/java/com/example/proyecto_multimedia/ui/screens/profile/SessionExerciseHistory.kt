package com.example.proyecto_multimedia.ui.screens.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.example.proyecto_multimedia.models.Session
import com.example.proyecto_multimedia.models.SessionDetails
import com.example.proyecto_multimedia.repository.SessionReoository
import com.example.proyecto_multimedia.ui.components.profile.sessionExercise.CardRoutineSummary
import com.example.proyecto_multimedia.ui.components.profile.sessionExercise.CardSessionExercise
import com.example.proyecto_multimedia.ui.theme.Proyecto_multimediaTheme
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun SessionExerciseHistory(
    modifier: Modifier = Modifier,
    navController: NavController,
    sessionId: Int
) {

    var session by remember { mutableStateOf<Session?>(null) }
    var isLoading by remember { mutableStateOf(true) }
    val sessionRepository = remember { SessionReoository() }

    LaunchedEffect(sessionId) {
        session = sessionRepository.getSessionWithExercises(sessionId)
        isLoading = false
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
        val details = session?.details.orEmpty()

        val processedItems = remember(details) {
            val result = mutableListOf<Any>()

            val (conRutina, sinRutina) = details.partition { it.workoutId != null }

            val gruposDeRutina = conRutina.groupBy { it.workoutId }

            gruposDeRutina.forEach { (_, ejercicios) ->
                result.add(ejercicios)
            }

            result.addAll(sinRutina)

            result
        }

        if (details.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "There are no exercises in this session",
                    color = Color.Gray,
                    fontWeight = FontWeight.Light
                )
            }
        } else {
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(12.dp),
                contentPadding = PaddingValues(16.dp),
            ) {
                item {
                    Text(
                        text = formatSessionDate(session?.createdAt),
                        color = Color.Gray,
                        modifier = Modifier.padding(bottom = 16.dp)
                    )
                }

                items(processedItems) { item ->
                    when (item) {
                        is List<*> -> {
                            val routineDetails = item.filterIsInstance<SessionDetails>()

                            CardRoutineSummary(
                                details = routineDetails,
                                navController = navController,
                                onDeleteSuccess = {
                                    val workoutIdDelete = routineDetails.firstOrNull()?.workoutId
                                    val updatedDetails = session?.details?.filter { it.workoutId != workoutIdDelete }
                                    session = session?.copy(details = updatedDetails ?: emptyList())
                                }
                            )
                        }
                        is SessionDetails -> {
                            CardSessionExercise(
                                detail = item,
                                onDeleteSuccess = {
                                    val updatedDetails = session?.details?.filter { it.id != item.id }
                                    session = session?.copy(details = updatedDetails ?: emptyList())
                                }
                            )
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

fun formatSessionDate(isoString: String?): String {
    if (isoString == null) return ""
    return try {
        val parsedDate = ZonedDateTime.parse(isoString.replace(" ", "T"))

        val formatter = DateTimeFormatter.ofPattern("EEEE, dd MMMM yyyy", Locale.getDefault())

        parsedDate.format(formatter).replaceFirstChar { it.uppercase() }
    } catch (e: Exception) {
        isoString
    }
}

@Preview(showBackground = true)
@Composable
fun SessionExercisePreview() {
    Proyecto_multimediaTheme {
        val previewNavController = rememberNavController()
        SessionExerciseHistory(navController = previewNavController, sessionId = 1)
    }
}