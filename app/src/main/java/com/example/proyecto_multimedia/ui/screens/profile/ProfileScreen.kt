package com.example.proyecto_multimedia.ui.screens.profile

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.EmojiEvents
import androidx.compose.material.icons.filled.Leaderboard
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import coil.compose.AsyncImage
import com.example.proyecto_multimedia.models.Profile
import com.example.proyecto_multimedia.models.Session
import com.example.proyecto_multimedia.repository.AuthRepository
import com.example.proyecto_multimedia.repository.ProfileRepository
import com.example.proyecto_multimedia.repository.SessionReoository
import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.ui.components.profile.session.SessionSection
import com.example.proyecto_multimedia.ui.components.profile.session.SessionSection2
import com.example.proyecto_multimedia.ui.theme.Proyecto_multimediaTheme
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.launch
import java.time.DayOfWeek
import java.time.ZonedDateTime
import java.time.temporal.ChronoUnit
import java.time.temporal.TemporalAdjusters

@Composable
fun ProfileScreen(modifier: Modifier = Modifier, navController: NavController) {

    var isLoading by remember { mutableStateOf(true) }
    var isImageLoaded by remember { mutableStateOf(false) }
    var profile by remember { mutableStateOf<Profile?>(null) }
    var allSessions by remember { mutableStateOf<List<Session>?>(null) }


    val showLoader = isLoading || !isImageLoaded || allSessions == null

    val scope = rememberCoroutineScope()
    val context = LocalContext.current

    val profileRepository = remember { ProfileRepository() }
    val authRepository = remember { AuthRepository() }
    val sessionReoository = remember { SessionReoository() }

    val launcher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            scope.launch {
                try {
                    val bytes = context.contentResolver.openInputStream(uri)?.readBytes() ?: return@launch

                    val userId = SupabaseClient.client.auth.currentUserOrNull()?.id ?: return@launch

                    val newImageUrl = profileRepository.updateAvatar(userId, profile!!.id, bytes)

                    profile = profile?.copy(avatar = newImageUrl)

                } catch (e: Exception) {
                    println("Error al subir: ${e.message}")
                }
            }
        }
    }

    LaunchedEffect(Unit) {
        try {
            val user = SupabaseClient.client.auth.currentUserOrNull()
            if (user != null) {
                val fetchedProfile = profileRepository.getProfile(user.id)
                profile = fetchedProfile
                allSessions = sessionReoository.getUserSessionsWithDetails(fetchedProfile.id)
            }
        } catch (e: Exception) {
            println("Error cargando perfil: ${e.message}")
            navController.navigate("Login") { popUpTo(0) }
        } finally {
            isLoading = false
        }
    }

    LaunchedEffect(profile?.avatar) {
        if (profile != null && profile?.avatar == null) {
            isImageLoaded = true
        }
    }

    val now = ZonedDateTime.now()

    val startOfThisWeek = now
        .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))
        .truncatedTo(ChronoUnit.DAYS)

    val startOfThisMonth = now
        .with(TemporalAdjusters.firstDayOfMonth())
        .truncatedTo(ChronoUnit.DAYS)

    val weeklySessions = remember(allSessions) {
        allSessions?.filter {
            val sessionDate = ZonedDateTime.parse(it.createdAt.replace(" ", "T"))
            !sessionDate.isBefore(startOfThisWeek)
        } ?: emptyList()
    }

    val monthlySessions = remember(allSessions) {
        allSessions?.filter {
            val sessionDate = ZonedDateTime.parse(it.createdAt.replace(" ", "T"))
            !sessionDate.isBefore(startOfThisMonth)
        } ?: emptyList()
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
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            item {
                AsyncImage(
                    model = profile?.avatar,
                    contentDescription = "Profile picture",
                    modifier = Modifier
                        .size(150.dp)
                        .clip(CircleShape)
                        .clickable {
                            launcher.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                    contentScale = ContentScale.Crop,
                    onState = {
                        if (
                            it is coil.compose.AsyncImagePainter.State.Success ||
                            it is coil.compose.AsyncImagePainter.State.Error
                        ) {
                            isImageLoaded = true
                        }
                    }
                )

                Spacer(modifier = Modifier.size(20.dp))

                profile?.let {
                    Text(
                        text = it.username,
                        color = Color.White,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Medium
                    )

                    Spacer(modifier = Modifier.size(5.dp))

                    Text(
                        text = it.email,
                        color = Color.Gray
                    )
                }

                Spacer(modifier = Modifier.size(20.dp))
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(
                        12.dp,
                        Alignment.CenterHorizontally
                    )
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp)
                            .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2c2a2a)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.CalendarMonth,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${weeklySessions.size}",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "THIS WEEK",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp)
                            .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2c2a2a)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${monthlySessions.size}",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "THIS MONTH",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(110.dp)
                            .border(1.dp, Color(0xFF7b7675), RoundedCornerShape(12.dp))
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF2c2a2a)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Leaderboard,
                                contentDescription = null,
                                tint = Color(0xFFFFC107),
                                modifier = Modifier.size(24.dp)
                            )

                            Spacer(modifier = Modifier.height(4.dp))

                            Text(
                                text = "${allSessions?.size}",
                                color = Color.White,
                                fontSize = 20.sp,
                                fontWeight = FontWeight.Bold
                            )

                            Text(
                                text = "TOTAL",
                                color = Color.Gray,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.size(20.dp))
            }

            item {
                SessionSection(navController, onClick = null, onDeleteSuccess = { deletedSession ->
                    allSessions = allSessions?.filter { it.id != deletedSession.id }
                }, "WEEKLY TRAINING", "This week", null, weeklySessions)
                Spacer(modifier = Modifier.size(20.dp))
            }

            item {
                SessionSection(
                    navController,
                    onClick = { navHistoryMonth(navController) },
                    onDeleteSuccess = { deletedSession ->
                        allSessions = allSessions?.filter { it.id != deletedSession.id }
                    },
                    "MONTHLY TRAINING",
                    "This month",
                    3,
                    monthlySessions,
                    "Show all monthly history"
                )

                Spacer(modifier = Modifier.size(20.dp))
            }

            item {
                SessionSection2(
                    navController,
                    title = "OVERALL HISTORY",
                    label = "Total",
                    sessions = allSessions ?: emptyList(),
                    onClick = { navHistoryOverAll(navController) }
                )

                Spacer(modifier = Modifier.size(20.dp))
            }

            item {
                Button(
                    onClick = {
                        scope.launch {
                            try {
                                authRepository.signOut()

                                navController.navigate("Login") {
                                    popUpTo(0) { inclusive = true }
                                }
                            } catch (e: Exception) {
                                println("Error al cerrar sesión: ${e.message}")
                            }
                        }
                    },
                    modifier = Modifier
                        .width(250.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF401414),
                        contentColor = Color.Red
                    )

                ) {
                    Text(text = "Sign Out")
                }
            }
        }

        if (showLoader) {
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

fun navHistoryMonth(navController: NavController) {
    navController.navigate("SessionHistory/month")
}

fun navHistoryOverAll(navController: NavController) {
    navController.navigate("SessionHistory/overAll")
}

@Preview(showBackground = true)
@Composable
fun ProfileScreenPreview() {
    Proyecto_multimediaTheme {
        val previewNavController = rememberNavController()
        ProfileScreen(navController = previewNavController)
    }
}