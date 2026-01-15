package com.example.proyecto_multimedia.ui.components.profile.session

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.KeyboardArrowRight
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import com.example.proyecto_multimedia.models.Session

@Composable
fun SessionSection(
    navController: NavController,
    onClick: (() -> Unit)? = null,
    onDeleteSuccess: (Session) -> Unit,
    title: String,
    label: String,
    limit: Int? = null,
    sessions: List<Session>,
    text: String = ""
) {

    val displayedSessions = if (limit != null && sessions.size > limit) {
        sessions.take(limit)
    } else {
        sessions
    }

    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
            Box(
                Modifier
                    .background(Color(0xFF3f3d3c), RoundedCornerShape(12.dp))
                    .padding(horizontal = 8.dp)
            ) {
                Text(text = label, color = Color.White, fontSize = 10.sp)
            }
        }
        if (sessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 10.dp),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = "No sessions recorded yet",
                    color = Color.Gray,
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Light
                )
            }
        } else {
            displayedSessions.forEach { session ->
                CardSession(navController, session, onDeleteSuccess = {onDeleteSuccess(session)})
            }

            if (limit != null && sessions.size > limit) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Color(0xFF2c2a2a), shape = RoundedCornerShape(12.dp))
                        .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                        .padding(12.dp)
                        .clickable {
                            if (onClick != null) {
                                onClick()
                            }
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
                                imageVector = Icons.Default.History,
                                contentDescription = null,
                                tint = Color(0xFF898483)
                            )
                        }
                        Column {
                            Text(text = text, color = Color.White, fontWeight = FontWeight.Bold)
                            Text(
                                text = "${sessions.size} recorded sessions",
                                color = Color.Gray,
                                fontSize = 14.sp
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.Default.KeyboardArrowRight,
                        contentDescription = null,
                        tint = Color(0xFFFFC107),
                    )
                }
            }
        }
    }
}