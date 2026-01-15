package com.example.proyecto_multimedia.ui.components.profile.session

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
import androidx.navigation.NavController
import com.example.proyecto_multimedia.models.Session
import com.example.proyecto_multimedia.repository.SessionReoository
import com.example.proyecto_multimedia.utils.calculateSessionMinutes
import kotlinx.coroutines.launch

@Composable
fun CardSession(navController: NavController, session: Session, onDeleteSuccess: () -> Unit) {

    var showMenu by remember { mutableStateOf(false) }
    val repository = remember { SessionReoository() }
    val scope = rememberCoroutineScope()

    val durationReal = remember(session) {
        "${calculateSessionMinutes(session)} min"
    }

    val formattedDate = remember(session.createdAt) {
        try {
            val datePart = session.createdAt.split("T")[0]
            val parts = datePart.split("-")
            "Session ${parts[2]}/${parts[1]}/${parts[0]}"
        } catch (e: Exception) {
            "Session --/--/--"
        }
    }

    Box(modifier = Modifier
        .fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF2c2a2a), shape = RoundedCornerShape(12.dp))
                .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                .padding(12.dp)
                .pointerInput(Unit) {
                    detectTapGestures(
                        onTap = {
                            navController.navigate("SessionExerciseHistory/${session.id}")
                        },
                        onLongPress = {
                            showMenu = true
                        }
                    )
                },
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .background(Color(0xFF3f3d3c), shape = RoundedCornerShape(10.dp))
                        .padding(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.DoubleArrow,
                        contentDescription = null,
                        tint = Color(0xFFFFC107)
                    )
                }
                Column {
                    Text(text = formattedDate, color = Color.White, fontWeight = FontWeight.Bold)
                    Text(text = durationReal, color = Color.Gray, fontSize = 14.sp)
                }
            }
            Icon(
                imageVector = Icons.Default.KeyboardArrowRight,
                contentDescription = null,
                tint = Color(0xFFFFC107)
            )
        }

        DropdownMenu(
            expanded = showMenu,
            onDismissRequest = { showMenu = false },
            modifier = Modifier.background(Color(0xFF2c2a2a)).align(Alignment.TopEnd)
        ) {
            DropdownMenuItem(
                text = {
                    Text("Delete session", color = Color.White)
                },
                leadingIcon = {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color(0xFFFEB900))
                },
                onClick = {
                    showMenu = false
                    scope.launch {
                        val success = repository.deleteSession(session.id)
                        if (success) {
                            onDeleteSuccess()
                        }
                    }
                }
            )
        }
    }
}