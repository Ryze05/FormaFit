package com.example.proyecto_multimedia.ui.screens.workout

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto_multimedia.models.WorkoutExerciseInsert
import com.example.proyecto_multimedia.models.WorkoutInsert
import com.example.proyecto_multimedia.repository.ProfileRepository
import com.example.proyecto_multimedia.repository.WorkoutRepository
import kotlinx.coroutines.launch

@Composable
fun CreateWorkoutScreen(modifier: Modifier = Modifier, navController: NavController, profileId: Int) {

    val repository = remember { WorkoutRepository() }
    var isLoading by remember { mutableStateOf(true) }
    val profileRepository = remember { ProfileRepository() }
    var workoutName by remember { mutableStateOf("") }
    var workoutDescription by remember { mutableStateOf("") }
    val exerciseList = remember { mutableStateListOf<WorkoutExerciseInsert>() }

    var showDialog by remember { mutableStateOf(false) }
    var selectedExerciseId by remember { mutableStateOf(0) }
    var repsToSet by remember { mutableStateOf(1) }

    val scope = rememberCoroutineScope()


    if (showDialog) {
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Configure repetitions") },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("How many repetitions do you want to do?", modifier = Modifier.padding(bottom = 16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconButton(onClick = { if (repsToSet > 1) repsToSet -= 1 }) {
                            Icon(Icons.Default.Remove, contentDescription = null)
                        }
                        Text(repsToSet.toString(), fontSize = 32.sp, fontWeight = FontWeight.Bold)
                        IconButton(onClick = { repsToSet += 1 }) {
                            Icon(Icons.Default.Add, contentDescription = null)
                        }
                    }
                }
            },

            confirmButton = {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Button(
                        onClick = { showDialog = false },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color.Transparent,
                            contentColor = Color.Gray
                        )
                    ) {
                        Text("Cancel")
                    }

                    Button(
                        onClick = {
                            exerciseList.add(WorkoutExerciseInsert(0, selectedExerciseId, exerciseList.size, repsToSet))
                            showDialog = false
                            repsToSet = 1
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFFFEB900),
                            contentColor = Color.Black
                        ),
                        shape = RoundedCornerShape(10.dp)
                    ) {
                        Text("Add", fontWeight = FontWeight.Bold)
                    }
                }
            }
        )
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
        Column(modifier = Modifier.fillMaxSize().padding(16.dp)) {

            OutlinedTextField(
                value = workoutName,
                onValueChange = { workoutName = it },
                label = { Text("Routine name") },
                modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
                textStyle = TextStyle(color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFFEB900),
                    unfocusedBorderColor = Color(0xFF7b7675)
                )
            )

            OutlinedTextField(
                value = workoutDescription,
                onValueChange = { workoutDescription = it },
                label = { Text("Description (Optional)") },
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp, bottom = 16.dp),
                textStyle = TextStyle(color = Color.White),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedBorderColor = Color(0xFFFEB900),
                    unfocusedBorderColor = Color(0xFF7b7675)
                )
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                ExerciseActionButton("Pushup", Color(0xFFFEB900), modifier = Modifier.weight(0.5f)) {
                    selectedExerciseId = 1
                    showDialog = true
                }
                ExerciseActionButton("Situp", Color(0xFFFEB900), modifier = Modifier.weight(0.5f)) {
                    selectedExerciseId = 2
                    showDialog = true
                }
                ExerciseActionButton("Squat", Color(0xFFFEB900), modifier = Modifier.weight(0.5f)) {
                    selectedExerciseId = 3
                    showDialog = true
                }
            }

            LazyColumn(modifier = Modifier.weight(1f).padding(vertical = 16.dp)) {
                items(exerciseList) { item ->
                    val name = when(item.exerciseId) {
                        1 -> "Pushup"
                        2 -> "Situp"
                        3 -> "Squat"
                        else -> "Ejercicio"
                    }
                    Card(
                        modifier = Modifier.fillMaxWidth().padding(4.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White.copy(alpha = 0.1f))
                    ) {
                        Row(modifier = Modifier.fillMaxWidth().padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(name, color = Color.White)
                            Text("${item.reps} Repetitions", color = Color(0xFFFEB900))
                        }
                    }
                }
            }

            Button(
                onClick = {
                    scope.launch {
                        val workoutId = repository.createWorkout(WorkoutInsert(workoutName, workoutDescription, profileId))
                        val finalExercises = exerciseList.map { it.copy(workoutId = workoutId) }
                        repository.insertWorkoutExercises(finalExercises)
                        navController.navigate("WorkoutsList")
                    }
                },
                modifier = Modifier.fillMaxWidth().height(50.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = Color(0xFFFEB900),
                    contentColor = Color.Black,
                    disabledContainerColor = Color(0xFF8B6500),
                    disabledContentColor = Color.Black.copy(alpha = 0.5f)
                ),
                shape = RoundedCornerShape(10.dp),
                enabled = workoutName.isNotEmpty() && exerciseList.isNotEmpty() && profileId != null
            ) {
                Text("Save Workout",fontSize = 16.sp,fontWeight = FontWeight.ExtraBold)
            }
        }
    }
}

@Composable
fun ExerciseActionButton(label: String, color: Color, modifier: Modifier ,onClick: () -> Unit) {
    Button(
        onClick = onClick,
        colors = ButtonDefaults.buttonColors(containerColor = color, contentColor = Color.Black),
        shape = RoundedCornerShape(8.dp),
        modifier = modifier
    ) {
        Text(label, fontSize = 12.sp, fontWeight = FontWeight.Bold)
    }
}