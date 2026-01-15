package com.example.proyecto_multimedia.ui.components.profile.sessionExercise

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DoubleArrow
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import com.example.proyecto_multimedia.models.SessionDetails
import com.example.proyecto_multimedia.repository.SessionReoository
import kotlinx.coroutines.launch
import java.time.Duration
import java.time.ZonedDateTime

@Composable
fun CardSessionExercise(detail: SessionDetails, onDeleteSuccess: () -> Unit) {

    var showMenu by remember { mutableStateOf(false) }
    val repository = remember { SessionReoository() }
    val scope = rememberCoroutineScope()

    val duration = remember(detail) {
        try {
            val start = ZonedDateTime.parse(detail.startedAt.replace(" ", "T"))
            val end = ZonedDateTime.parse(detail.finishedAt.replace(" ", "T"))
            Duration.between(start, end).toMinutes()
        } catch (e: Exception) {
            0L
        }
    }

    Box {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2c2a2a), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                .padding(12.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onLongPress = { showMenu = true }
                    )
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = detail.exercise?.name ?: "Unknown Exercise",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
                Text(
                    text = "${detail.reps} repetitions",
                    color = Color(0xFFFFC107),
                    fontSize = 14.sp
                )
            }

            Text(
                text = "$duration min",
                color = Color.Gray,
                fontSize = 14.sp
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            modifier = Modifier.background(Color(0xFF2c2a2a))
        ) {
            DropdownMenuItem(
                text = { Text("Remove from session", color = Color.White) },
                leadingIcon = { Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFEB900)) },
                onClick = {
                    showMenu = false
                    scope.launch {
                        val success = repository.deleteSessionDetail(detail.id)
                        if (success) onDeleteSuccess()
                    }
                }
            )
        }
    }
}