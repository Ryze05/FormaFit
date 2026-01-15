package com.example.proyecto_multimedia.repository

import com.example.proyecto_multimedia.supabase.SupabaseClient
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {
    suspend fun login(email: String, pass: String) {
        withContext(Dispatchers.IO) {
            SupabaseClient.client.auth.signInWith(Email) {
                this.email = email
                this.password = pass
            }
        }
    }
    suspend fun register(email: String, pass: String, username: String) {
        withContext(Dispatchers.IO) {
            val session = SupabaseClient.client.auth.signUpWith(Email) {
                this.email = email
                this.password = pass
                this.data = buildJsonObject {
                    put("username", username)
                }
            }

            val userId = session?.id
            if (userId != null) {
                SupabaseClient.client.postgrest["profiles"].insert(
                    mapOf(
                        "email" to email,
                        "username" to username,
                        "user_id" to userId
                    )
                )
            }
        }
    }
    suspend fun signOut() {
        withContext(Dispatchers.IO) {
            SupabaseClient.client.auth.signOut()
        }
    }
}