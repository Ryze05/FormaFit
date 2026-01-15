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
import com.example.proyecto_multimedia.repository.ProfileRepository
import com.example.proyecto_multimedia.repository.SessionReoository
import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.ui.components.profile.session.CardSession
import com.example.proyecto_multimedia.ui.theme.Proyecto_multimediaTheme
import io.github.jan.supabase.auth.auth
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

@Composable
fun SessionHistory(
    modifier: Modifier = Modifier,
    sessionHistory: String,
    navController: NavController
) {
    var isLoading by remember { mutableStateOf(true) }
    var allSessions by remember { mutableStateOf<List<Session>?>(null) }

    val profileRepository = remember { ProfileRepository() }
    val sessionRepository = remember { SessionReoository() }

    LaunchedEffect(Unit) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull()
            if (user != null) {
                val fetchedProfile = profileRepository.getProfile(user.id)
                allSessions = sessionRepository.getUserSessionsWithDetails(fetchedProfile.id)
            }
        } catch (e: Exception) {
            navController.navigate("Login") { popUpTo(0) }
        } finally {
            isLoading = false
        }
    }

    val filteredSessions = remember(allSessions, sessionHistory) {
        val now = ZonedDateTime.now()

        when (sessionHistory) {
            "month" -> {
                val startOfThisMonth = now
                    .with(TemporalAdjusters.firstDayOfMonth())
                    .truncatedTo(ChronoUnit.DAYS)

                allSessions?.filter {
                    val sessionDate = ZonedDateTime.parse(it.createdAt.replace(" ", "T"))
                    !sessionDate.isBefore(startOfThisMonth)
                } ?: emptyList()
            }

            else -> allSessions ?: emptyList()
        }
    }

    Box(
        modifier
            .fillMaxSize()
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(Color.Black, Color(0xff323424)),
                    start = Offset.Zero, end = Offset.Infinite
                )
            )
    ) {
        if (filteredSessions.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxSize(),
                contentAlignment = Alignment.Center
            ) {
                Text("No sessions found", color = Color.Gray, fontWeight = FontWeight.Light)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize(),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(filteredSessions) { session ->
                    CardSession(
                        navController = navController,
                        session
                    ) {
                        allSessions = allSessions?.filter { it.id != session.id }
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

@Preview(showBackground = true)
@Composable
fun SessionHistoryPreview() {
    Proyecto_multimediaTheme {
        val previewNavController = rememberNavController()
        SessionHistory(
            sessionHistory = "SESSION MONTHLY HISTORY",
            navController = previewNavController
        )
    }
}