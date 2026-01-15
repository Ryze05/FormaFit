package com.example.proyecto_multimedia.repository

import android.util.Log
import com.example.proyecto_multimedia.models.Workout
import com.example.proyecto_multimedia.models.WorkoutExercise
import com.example.proyecto_multimedia.models.WorkoutExerciseInsert
import com.example.proyecto_multimedia.models.WorkoutInsert
import com.example.proyecto_multimedia.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class WorkoutRepository {

    suspend fun createWorkout(workout: WorkoutInsert): Int {
        val response = SupabaseClient.client.postgrest["workout"]
            .insert(workout) { select() }
            .decodeSingle<Workout>()
        return response.id
    }

    suspend fun insertWorkoutExercises(exercises: List<WorkoutExerciseInsert>) {
        SupabaseClient.client.postgrest["workout_exercises"].insert(exercises)
    }

    suspend fun getWorkouts(userId: Int): List<Workout> {
        return SupabaseClient.client.postgrest["workout"]
            .select {
                filter {
                    eq("user_id", userId)
                }
            }.decodeList<Workout>()
    }

    suspend fun deleteWorkout(workoutId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClient.client.postgrest["workout"].delete {
                    filter { eq("id", workoutId) }
                }
                true
            } catch (e: Exception) {
                Log.e("Supabase", "Delete error session: ${e.message}")
                false
            }
        }
    }

    suspend fun getWorkoutExercises(workoutId: Int): List<WorkoutExercise> {
        return SupabaseClient.client.postgrest["workout_exercises"]
            .select(columns = Columns.raw("""
            *,
            exercises (*)
        """.trimIndent())) {
                filter {
                    eq("workout_id", workoutId)
                }
            }.decodeList<WorkoutExercise>()
    }

    suspend fun getNextExerciseInWorkout(workoutId: Int, currentOrderIndex: Int): WorkoutExercise? {
        return SupabaseClient.client.postgrest["workout_exercises"]
            .select(columns = Columns.raw("*, exercises(*)")) {
                filter {
                    eq("workout_id", workoutId)
                    gt("order_index", currentOrderIndex)
                }
                order("order_index", Order.ASCENDING)
                limit(1)
            }.decodeSingleOrNull<WorkoutExercise>()
    }

    suspend fun saveFullWorkout(
        name: String,
        description: String,
        userId: Int,
        exercisesList: List<Pair<Int, Int>>
    ) {
        val workoutId = createWorkout(WorkoutInsert(name, description, userId))

        val exercisesToInsert = exercisesList.mapIndexed { index, (exId, reps) ->
            WorkoutExerciseInsert(
                workoutId = workoutId,
                exerciseId = exId,
                orderIndex = index,
                reps = reps
            )
        }

        insertWorkoutExercises(exercisesToInsert)
    }
}