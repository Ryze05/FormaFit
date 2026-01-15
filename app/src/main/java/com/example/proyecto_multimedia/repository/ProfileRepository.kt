package com.example.proyecto_multimedia.repository

import com.example.proyecto_multimedia.supabase.SupabaseClient
import com.example.proyecto_multimedia.models.Profile
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.storage.storage
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class ProfileRepository {
    suspend fun getProfile(userId: String): Profile {
        return withContext(Dispatchers.IO) {
            SupabaseClient.client
                .postgrest["profiles"]
                .select {
                    filter {
                        eq("user_id", userId)
                    }
                }
                .decodeSingle<Profile>()
        }
    }

    suspend fun updateAvatar(userId: String, profileId: Int, imageBytes: ByteArray): String {
        return withContext(Dispatchers.IO) {
            val fileName = "$userId/${userId}_avatar.jpg"
            val bucket = SupabaseClient.client.storage.from("avatars")

            bucket.upload(fileName, imageBytes) { upsert = true }

            val imageUrl = bucket.publicUrl(fileName)

            SupabaseClient.client.from("profiles").update(
                {
                    set("avatar", imageUrl)
                }
            ) {
                filter { eq("id", profileId) }
            }

            imageUrl
        }
    }
}