package com.example.proyecto_multimedia.ui.components.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.KeyboardArrowRight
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
import com.example.proyecto_multimedia.models.Workout
import com.example.proyecto_multimedia.repository.WorkoutRepository
import kotlinx.coroutines.launch

@Composable
fun WorkoutCard(workout: Workout, navController: NavController, profileId: Int?,onDeleteSuccess: () -> Unit) {

    var showMenu by remember { mutableStateOf(false) }
    val repository = remember { WorkoutRepository() }
    val scope = rememberCoroutineScope()

    Box {
        Card(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 6.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = { navController.navigate("WorkoutDetail/${workout.id}/${profileId}") },
                        onLongPress = { showMenu = true }
                    )
                },
            colors = CardDefaults.cardColors(containerColor = Color(0xFF1e1c1c)),
            shape = RoundedCornerShape(12.dp)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        workout.name,
                        color = Color.White,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold
                    )
                    if (workout.description.isNotEmpty()) {
                        Text(workout.description, color = Color.Gray, fontSize = 14.sp)
                    }
                }
                Icon(
                    imageVector = Icons.Default.KeyboardArrowRight,
                    contentDescription = null,
                    tint = Color(0xFFFEB900)
                )
            }
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            modifier = Modifier.background(Color(0xFF2c2a2a)).align(Alignment.TopEnd)
        ) {
            DropdownMenuItem(
                text = {
                    Text("Delete workout", color = Color.White)
                },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFEB900))
                },
                onClick = {
                    showMenu = false
                    scope.launch {
                        val success = repository.deleteWorkout(workout.id)
                        if (success) {
                            onDeleteSuccess()
                        }
                    }
                }
            )
        }
    }
}