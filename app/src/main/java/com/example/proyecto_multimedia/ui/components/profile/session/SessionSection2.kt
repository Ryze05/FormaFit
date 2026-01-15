package com.example.proyecto_multimedia.ui.components.profile.session

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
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
fun SessionSection2(navController: NavController, onClick: (() -> Unit), title: String, label: String, sessions: List<Session>) {
    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(text = title, color = Color.White, fontWeight = FontWeight.Bold)
            Box(Modifier.background(Color(0xFF3f3d3c), RoundedCornerShape(12.dp)).padding(horizontal = 8.dp)) {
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
                    fontWeight = FontWeight.Light,
                )
            }
        } else {
            CardSession2(navController,"Show all history", "${sessions.size} recorded sessions", onClick = { onClick() })
        }
    }
}