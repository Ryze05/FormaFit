package com.example.proyecto_multimedia.repository

import android.util.Log
import com.example.proyecto_multimedia.models.Session
import com.example.proyecto_multimedia.models.SessionDetailInsert
import com.example.proyecto_multimedia.models.SessionInsert
import com.example.proyecto_multimedia.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.time.ZoneOffset
import java.time.ZonedDateTime

class SessionReoository {
    suspend fun getUserSessions(profileId: Int): List<Session> {
        return withContext(Dispatchers.IO) {
            SupabaseClient.client.postgrest["sessions"]
                .select {
                    filter { eq("user_id", profileId) }
                }
                .decodeList<Session>()
        }
    }

    suspend fun getUserSessionsWithDetails(profileId: Int): List<Session> {
        return withContext(Dispatchers.IO) {
            SupabaseClient.client.postgrest["sessions"]
                .select(Columns.raw("*, session_details(*, exercises(*))")) {
                    filter {
                        eq("user_id", profileId)
                    }
                }
                .decodeList<Session>()
        }
    }

    suspend fun getSessionWithExercises(sessionId: Int): Session? {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClient.client.postgrest["sessions"]
                    .select(columns = Columns.raw("""
                    *,
                    session_details(
                        *,
                        exercises(*),
                        workout(*)
                    )
                """.trimIndent())) {
                        filter {
                            eq("id", sessionId)
                        }
                    }.decodeSingleOrNull<Session>()
            } catch (e: Exception) {
                Log.e("Repository", "Error al obtener sesión completa: ${e.message}")
                null
            }
        }
    }

    suspend fun getOrCreateTodaySession(profileId: Int): Int {
        return withContext(Dispatchers.IO) {
            val now = java.time.LocalDate.now()
            val startOfDay = now.atStartOfDay().toString()
            val endOfDay = now.plusDays(1).atStartOfDay().toString()

            val existingSession = SupabaseClient.client.postgrest["sessions"]
                .select {
                    filter {
                        eq("user_id", profileId)
                        gte("created_at", startOfDay)
                        lt("created_at", endOfDay)
                    }
                }.decodeSingleOrNull<Session>()

            if (existingSession != null) {
                existingSession.id
            } else {
                val newSession = SupabaseClient.client.postgrest["sessions"].insert(
                    SessionInsert(userId = profileId)
                ) { select() }.decodeSingle<Session>()
                newSession.id
            }
        }
    }

    suspend fun insertSessionDetail(detail: SessionDetailInsert) {
        withContext(Dispatchers.IO) {
            SupabaseClient.client.postgrest["session_details"].insert(detail)
        }
    }

    suspend fun deleteSession(sessionId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClient.client.postgrest["sessions"].delete {
                    filter { eq("id", sessionId) }
                }
                true
            } catch (e: Exception) {
                Log.e("Supabase", "Delete error session: ${e.message}")
                false
            }
        }
    }

    suspend fun deleteSessionDetail(detailId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClient.client.postgrest["session_details"].delete {
                    filter { eq("id", detailId) }
                }
                true
            } catch (e: Exception) {
                Log.e("Supabase", "Error borrando detalle: ${e.message}")
                false
            }
        }
    }

    suspend fun deleteRoutineFromSession(sessionId: Int, workoutId: Int): Boolean {
        return withContext(Dispatchers.IO) {
            try {
                SupabaseClient.client.postgrest["session_details"].delete {
                    filter {
                        eq("session_id", sessionId)
                        eq("workout_id", workoutId)
                    }
                }
                true
            } catch (e: Exception) {
                false
            }
        }
    }
}