package com.example.proyecto_multimedia.repository

import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.models.Exercise
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ExerciseRepository {
    suspend fun getExercicses(): List<Exercise> {
        return withContext(Dispatchers.IO) {
            SupabaseClient.client.postgrest["exercises"]
                .select()
                .decodeList<Exercise>()
        }
    }
}