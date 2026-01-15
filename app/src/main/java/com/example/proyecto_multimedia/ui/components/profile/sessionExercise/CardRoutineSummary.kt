package com.example.proyecto_multimedia.ui.components.profile.sessionExercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto_multimedia.models.SessionDetails
import com.example.proyecto_multimedia.repository.SessionReoository
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime
import kotlin.collections.forEach

@Composable
fun CardRoutineSummary(
    details: List<SessionDetails>,
    navController: NavController,
    onDeleteSuccess: () -> Unit
) {

    var showMenu by remember { mutableStateOf(false) }
    val scope = rememberCoroutineScope()
    val repository = remember { SessionReoository() }

    val totalDurationMin = remember(details) {
        details.sumOf { detail ->
            try {
                val start = ZonedDateTime.parse(detail.startedAt.replace(" ", "T"))
                val end = ZonedDateTime.parse(detail.finishedAt.replace(" ", "T"))
                Duration.between(start, end).toMinutes()
            } catch (e: Exception) {
                0L
            }
        }
    }

    val firstDetail = details.firstOrNull()
    val routineName = firstDetail?.workout?.name ?: "Workout Completed"
    val workoutId = firstDetail?.workoutId
    val sessionId = firstDetail?.sessionId

    Box {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 4.dp)
                .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { showMenu = true }
                    )
                },
            colors = CardDefaults.cardColors(
                containerColor = Color(0xFF2c2a2a)
            ),
            shape = RoundedCornerShape(12.dp)
        ) {
            Column(
                modifier = Modifier.padding(16.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column {
                        Text(
                            text = routineName,
                            color = Color.White,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 20.sp
                        )

                        Text(
                            text = "Total time: $totalDurationMin min",
                            color = Color.White.copy(alpha = 0.6f),
                            fontSize = 12.sp
                        )
                    }

                    Icon(
                        imageVector = Icons.Default.EmojiEvents,
                        contentDescription = "Workout Icon",
                        tint = Color(0xFFFEB900),
                        modifier = Modifier.size(32.dp)
                    )
                }

                Spacer(modifier = Modifier.height(12.dp))

                details.forEach { detail ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "• ${detail.exercise?.name ?: "Exercise"}",
                            color = Color.White,
                            fontWeight = FontWeight.Medium,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${detail.reps} reps",
                            color = Color.White.copy(alpha = 0.8f),
                            fontWeight = FontWeight.Bold,
                            fontSize = 14.sp
                        )
                    }
                }
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            modifier = Modifier.background(Color(0xFF2c2a2a))
        ) {
            DropdownMenuItem(
                text = { Text("Remove routine from session", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFEB900)) },
                onClick = {
                    showMenu = false
                    if (sessionId != null && workoutId != null) {
                        scope.launch {
                            val success = repository.deleteRoutineFromSession(sessionId, workoutId)
                            if (success) onDeleteSuccess()
                        }
                    }
                }
            )
        }
    }
}