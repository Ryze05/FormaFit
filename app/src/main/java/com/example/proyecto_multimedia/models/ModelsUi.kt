package com.example.proyecto_multimedia.models

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: Int,
    val username: String,
    val email: String,
    val avatar: String? = null,
    @SerialName("current_streak") val currentStreak: Int
)

@Serializable
data class Exercise(
    val id: Int,
    val name: String,
    val description: String,
    val difficult: String,
    val picture: String
)

@Serializable
data class Session(
    val id: Int,
    @SerialName("user_id") val userId: Int,
    @SerialName("created_at") val createdAt: String,
    @SerialName("session_details") val details: List<SessionDetails> = emptyList()
)

@Serializable
data class SessionDetails(
    val id: Int,
    @SerialName("started_at") val startedAt: String,
    @SerialName("finished_at") val finishedAt: String,
    @SerialName("session_id") val sessionId: Int,
    @SerialName("exercise_id") val exerciseId: Int,
    @SerialName("repsCompleted") val reps: Int,
    @SerialName("workout_id") val workoutId: Int? = null,
    @SerialName("exercises") val exercise: Exercise? = null,
    @SerialName("workout") val workout: Workout? = null
)

@Serializable
data class SessionInsert(
    @SerialName("user_id") val userId: Int
)

@Serializable
data class SessionDetailInsert(
    @SerialName("session_id") val sessionId: Int,
    @SerialName("exercise_id") val exerciseId: Int,
    @SerialName("repsCompleted") val reps: Int,
    @SerialName("started_at") val startedAt: String,
    @SerialName("finished_at") val finishedAt: String,
    @SerialName("workout_id") val workoutId: Int? = null
)

@Serializable
data class Workout(
    val id: Int,
    val name: String,
    val description: String,
    @SerialName("is_public") val isPublic: Boolean = false,
    @SerialName("created_at") val createdAt: String? = null,
    @SerialName("user_id") val userId: Int,
    @SerialName("workout_exercises") val workoutExercises: List<WorkoutExercise> = emptyList()
)

@Serializable
data class WorkoutExercise(
    val id: Int,
    @SerialName("workout_id") val workoutId: Int,
    @SerialName("exercise_id") val exerciseId: Int,
    @SerialName("order_index") val orderIndex: Int,
    val reps: Int,
    val exercises: Exercise? = null
)

@Serializable
data class WorkoutInsert(
    val name: String,
    val description: String,
    @SerialName("user_id") val userId: Int,
    @SerialName("is_public") val isPublic: Boolean = false
)

@Serializable
data class WorkoutExerciseInsert(
    @SerialName("workout_id") val workoutId: Int,
    @SerialName("exercise_id") val exerciseId: Int,
    @SerialName("order_index") val orderIndex: Int,
    val reps: Int
)
@Serializable data class GroqWorkoutResponse(val name: String, val description: String, val exercises: List<GroqExerciseRef>)
@Serializable data class GroqExerciseRef(val exercise_id: Int, val reps: Int)

@Serializable
data class GroqResponse(
    val choices: List<GroqChoice>
)

@Serializable
data class GroqChoice(
    val message: GroqMessage
)

@Serializable
data class GroqMessage(
    val content: String
)
enum class ExerciseType {
    PUSHUP,
    SITUP,
    SQUATS
}

enum class ExerciseState {
    UP,
    DOWN
}