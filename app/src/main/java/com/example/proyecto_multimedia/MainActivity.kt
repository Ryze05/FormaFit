package com.example.proyecto_multimedia

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.proyecto_multimedia.ui.components.CustomTopBar
import com.example.proyecto_multimedia.ui.components.NavigationBar
import com.example.proyecto_multimedia.models.ExerciseType
import com.example.proyecto_multimedia.ui.screens.Ai.AICoachScreen
import com.example.proyecto_multimedia.ui.screens.auth.AuthSplash
import com.example.proyecto_multimedia.ui.screens.auth.LoginScreen
import com.example.proyecto_multimedia.ui.screens.auth.RegisterScreen
import com.example.proyecto_multimedia.ui.screens.exercises.ExerciseListScreen
import com.example.proyecto_multimedia.ui.screens.exercises.TrackingScreen
import com.example.proyecto_multimedia.ui.screens.profile.ProfileScreen
import com.example.proyecto_multimedia.ui.screens.profile.SessionExerciseHistory
import com.example.proyecto_multimedia.ui.screens.profile.SessionHistory
import com.example.proyecto_multimedia.ui.screens.workout.CreateWorkoutScreen
import com.example.proyecto_multimedia.ui.screens.workout.WorkoutDetailScreen
import com.example.proyecto_multimedia.ui.screens.workout.WorkoutsListScreen
import com.example.proyecto_multimedia.ui.theme.Proyecto_multimediaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            Proyecto_multimediaTheme {

                val navController = rememberNavController()
                val navBackStackEntry by navController.currentBackStackEntryAsState()
                val currentRoute = navBackStackEntry?.destination?.route

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute !in listOf("Login", "Register")) {
                            NavigationBar(navController)
                        }
                    },
                    topBar = {
                        if (currentRoute !in listOf("Login", "Register", "Profile")) {
                            when {
                                currentRoute == "ExerciseList" -> {
                                    CustomTopBar("Exercise List")
                                }

                                currentRoute == "AiCoach" -> {
                                    CustomTopBar("AI Coach")
                                }

                                currentRoute?.startsWith("CreateWorkout/") == true -> {
                                    CustomTopBar("Configure Workout")
                                }

                                currentRoute == "WorkoutsList" -> {
                                    CustomTopBar("Workouts")
                                }

                                currentRoute?.startsWith("WorkoutDetail/") == true -> {
                                    CustomTopBar("Workout Detail")
                                }

                                currentRoute?.startsWith("SessionHistory/") == true -> {
                                    val historyType =
                                        navBackStackEntry?.arguments?.getString("sessionHistory")
                                    val title =
                                        if (historyType == "month") "Monthly History" else "Full History"
                                    CustomTopBar(title)
                                }

                                currentRoute?.startsWith("SessionExerciseHistory/") == true -> {
                                    CustomTopBar("SESSION SUMMARY")
                                }
                            }
                        }
                    }
                ) { innerPadding ->

                    NavHost(
                        navController = navController,
                        startDestination = "AuthSplash"
                    ) {
                        composable("AuthSplash") {
                            AuthSplash(navController)
                        }
                        composable("Login") {
                            LoginScreen(modifier = Modifier.padding(innerPadding), navController)
                        }
                        composable("Register") {
                            RegisterScreen(modifier = Modifier.padding(innerPadding), navController)
                        }
                        composable("ExerciseList") {
                            ExerciseListScreen(
                                modifier = Modifier.padding(innerPadding),
                                navController
                            )
                        }
                        composable("Profile") {
                            ProfileScreen(modifier = Modifier.padding(innerPadding), navController)
                        }
                        composable("SessionHistory/{sessionHistory}") { backStackEntry ->
                            val sessionHistory =
                                backStackEntry.arguments?.getString("sessionHistory") ?: ""
                            SessionHistory(
                                modifier = Modifier.padding(innerPadding),
                                sessionHistory,
                                navController
                            )
                        }
                        composable(
                            "SessionExerciseHistory/{sessionId}",
                            arguments = listOf(navArgument("sessionId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val sessionId = backStackEntry.arguments?.getInt("sessionId")

                            if (sessionId != null) {
                                SessionExerciseHistory(
                                    modifier = Modifier.padding(innerPadding),
                                    navController,
                                    sessionId
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                        composable(
                            route = "TrackingScreen/{exerciseId}/{profileId}/{workoutId}/{orderIndex}/{reps}",
                            arguments = listOf(
                                navArgument("exerciseId") { type = NavType.IntType },
                                navArgument("profileId") { type = NavType.IntType },
                                navArgument("workoutId") { type = NavType.IntType },
                                navArgument("orderIndex") { type = NavType.IntType },
                                navArgument("reps") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val eId = backStackEntry.arguments?.getInt("exerciseId")
                            val pId = backStackEntry.arguments?.getInt("profileId")
                            val wId = backStackEntry.arguments?.getInt("workoutId") ?: 0
                            val oIdx = backStackEntry.arguments?.getInt("orderIndex") ?: 0
                            val reps = backStackEntry.arguments?.getInt("reps") ?: 0

                            val exerciseType = when (eId) {
                                1 -> ExerciseType.PUSHUP
                                2 -> ExerciseType.SITUP
                                3 -> ExerciseType.SQUATS
                                else -> ExerciseType.SQUATS
                            }

                            if (eId != null && pId != null) {
                                TrackingScreen(
                                    exerciseType = exerciseType,
                                    exerciseId = eId,
                                    profileId = pId,
                                    workoutId = if (wId != 0) wId else null,
                                    currentOrderIndex = oIdx,
                                    navController = navController,
                                    reps = reps
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                        composable(
                            route = "CreateWorkout/{profileId}",
                            arguments = listOf(navArgument("profileId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val profileId = backStackEntry.arguments?.getInt("profileId")

                            if (profileId != null) {
                                CreateWorkoutScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    navController = navController,
                                    profileId
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }
                        composable("WorkoutsList") {
                            WorkoutsListScreen(
                                modifier = Modifier.padding(innerPadding),
                                navController = navController
                            )
                        }
                        composable(
                            "WorkoutDetail/{workoutId}/{profileId}",
                            arguments = listOf(
                                navArgument("workoutId") { type = NavType.IntType },
                                navArgument("profileId") { type = NavType.IntType }
                            )
                        ) { backStackEntry ->
                            val workoutId = backStackEntry.arguments?.getInt("workoutId")
                            val profileId = backStackEntry.arguments?.getInt("profileId")

                            if (workoutId != null && profileId != null) {
                                WorkoutDetailScreen(
                                    modifier = Modifier.padding(innerPadding),
                                    navController,
                                    workoutId,
                                    profileId
                                )
                            } else {
                                LaunchedEffect(Unit) {
                                    navController.popBackStack()
                                }
                            }
                        }

                        composable("AiCoach") {
                            AICoachScreen(modifier = Modifier.padding(innerPadding), navController)
                        }
                    }
                }
            }
        }
    }
}