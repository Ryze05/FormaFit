package com.example.proyecto_multimedia.repository

import com.example.proyecto_multimedia.BuildConfig
import com.example.proyecto_multimedia.models.GroqResponse
import com.example.proyecto_multimedia.models.GroqWorkoutResponse
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

class GroqRepository(private val client: HttpClient) {

    private val apiKey = BuildConfig.GROQ_KEY

    suspend fun generateWorkout(userPrompt: String): GroqWorkoutResponse? {
        val url = BuildConfig.GROQ_URL

        val instruction = """
            You are a professional fitness coach.
            Create a workout for: "$userPrompt".
            Rules:
            1. Use ONLY these Exercise IDs: 1 (Push-ups), 2 (Sit-ups), 3 (Squats).
            2. Return ONLY a valid JSON object.
            3. English language for name and description.
            
            JSON Structure:
            {
              "name": "Routine Name",
              "description": "Short desc",
              "exercises": [
                { "exercise_id": 1, "reps": 15 },
                { "exercise_id": 3, "reps": 20 }
              ]
            }
        """.trimIndent()

        return try {
            val response = client.post(url) {
                contentType(ContentType.Application.Json)
                header("Authorization", "Bearer $apiKey")
                setBody(buildJsonObject {
                    put("model", "llama-3.3-70b-versatile")
                    putJsonArray("messages") {
                        addJsonObject {
                            put("role", "user")
                            put("content", instruction)
                        }
                    }
                    put("temperature", 0.7)
                    put("stream", false)
                    putJsonObject("response_format") {
                        put("type", "json_object")
                    }
                })
            }

            val rawBody = response.bodyAsText()
            println("GROQ_DEBUG_RAW: $rawBody")

            if (response.status == HttpStatusCode.OK) {
                val jsonParser = Json { ignoreUnknownKeys = true }
                val groqData = jsonParser.decodeFromString<GroqResponse>(rawBody)

                val routineJsonText = groqData.choices.firstOrNull()?.message?.content ?: ""

                jsonParser.decodeFromString<GroqWorkoutResponse>(routineJsonText)
            } else {
                println("GROQ_ERROR_STATUS: ${response.status}")
                null
            }
        } catch (e: Exception) {
            println("GROQ_EXCEPTION: ${e.localizedMessage}")
            e.printStackTrace()
            null
        }
    }
}