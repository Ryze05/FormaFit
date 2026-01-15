# FormaFit github repository

<p align="center">
  <img src="screenshots/logo1.png" width="250"/>
</p>

## 📱 App Overview

**FormaFit** is an advanced fitness application designed to provide guided and safe training through **Artificial Intelligence**. Utilizing the **MoveNet** pose estimation model, the app monitors user movements in real-time to ensure proper form. Users can perform guided exercises, create personalized routines, and use AI to automatically generate workouts tailored to their needs.

---

## 🚀 Key Features

* **AI Motion Detection:** Real-time pose tracking using **MoveNet Lightning** to monitor exercise execution.
* **AI Coach (Groq Integration):** Dynamic workout generation using **Llama 3.3** via Groq API to create routines from natural language prompts.
* **Personalized Routines:** Tools to create and manage custom workout plans.
* **Cloud Infrastructure:** Secure authentication, database management, and file storage powered by **Supabase**.
* **Activity Tracking:** Detailed history and performance summaries of all training sessions.

---

## 🛠️ Tech Stack

* **Language:** Kotlin
* **UI Framework:** Jetpack Compose
* **BaaS:** [Supabase](https://supabase.com/) (Auth, Postgrest, Storage)
* **AI Engine:** [Groq Cloud](https://groq.com/)
* **Computer Vision:** TensorFlow Lite ([MoveNet](https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/float16/4))
* **Networking:** Ktor Client

---

## ⚙️ Architecture & Logic

The project follows a **Layered Architecture** pattern focused on modularity and direct data access:

* **UI Layer:** Built with **Jetpack Compose**, using `Scaffold` and specialized `Composables` to handle the user interface and state.
* **Data Layer (Repositories):** Centralized logic for external communications. These repositories handle:
    * **Supabase Integration:** Management of authentication and remote database CRUD operations.
    * **AI Integration:** Handling prompts and structured JSON responses from the Groq API.
* **Direct Interaction:** Screens and components interact directly with Repositories to ensure a responsive and efficient data flow.

---

## 📸 Screenshots

### Authentication

<p align="center">
  <img src="screenshots/1.jpg" width="250"/>
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/2.jpg" width="250"/>
</p>

<p align="center">
  <em>Login and Registration screens.</em>
</p>

### Exercise List

<p align="center">
  <img src="screenshots/3.jpg" width="250"/>
</p>

<p align="center">
  <em>List of available exercises.</em>
</p>

### Workouts

<p align="center">
  <img src="screenshots/4.jpg" width="250"/>
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/5.jpg" width="250"/>
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/11.jpg" width="250"/>
</p>

<p align="center">
  <em>Creating workouts, listing workouts, and previewing exercises.</em>
</p>

### AI Coach

<p align="center">
  <img src="screenshots/6.jpg" width="250"/>
</p>

<p align="center">
  <em>AI-generated workouts using Groq and MoveNet detection.</em>
</p>

### Profile & Sessions Summary

<p align="center">
  <img src="screenshots/7.jpg" width="250"/>
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/12.jpg" width="250"/>
  &nbsp;&nbsp;&nbsp;
  <img src="screenshots/8.jpg" width="250"/>
</p>

<p align="center">
   <em>User profile and session history.</em>
</p>

### Traking

<p align="center">
  <img src="screenshots/tracking.png" width="250"/>
</p>

<p align="center">
  <em>Exercise tracking and performance overview.</em>
</p>

---

## ⚙️ Setup & Configuration

For it to work correctly, download the Lightning version of the [MoveNet model from TensorFlow Hub](https://tfhub.dev/google/lite-model/movenet/singlepose/lightning/tflite/float16/4?lite-format=tflite) and place it in the `app/src/main/assets` directory.

Then, create the `supabase` directory inside `app/src/main/java/com/example/proyecto_multimedia` and then create the `SupabaseClient`:

```kotlin
package com.example.proyecto_multimedia.supabase

import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.storage.Storage

object SupabaseClient {
    val client = createSupabaseClient(
        supabaseUrl = SUPABASE_URL, //Your URL
        supabaseKey = SUPABASE_API_KEY //Your API KEY
    ) {
        install(Postgrest)
        install(Auth)
        install(Storage)
    }
}
```

Finally, the application uses Groq as its artificial intelligence engine. To do this, we will create the `GroqRepository` file inside the `app/src/main/java/com/example/proyecto_multimedia/repository` directory:

```kotlin
package com.example.proyecto_multimedia.repository

import com.example.proyecto_multimedia.models.GroqResponse
import com.example.proyecto_multimedia.models.GroqWorkoutResponse
import io.ktor.client.*
import io.ktor.client.request.*
import io.ktor.client.statement.*
import io.ktor.http.*
import kotlinx.serialization.json.*

class GroqRepository(private val client: HttpClient) {

    private val apiKey = API_KEY //Your Groq API_KEY

    suspend fun generateWorkout(userPrompt: String): GroqWorkoutResponse? {
        val url = "https://api.groq.com/openai/v1/chat/completions"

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
```

---

## ✒️ Author

* **Rommel Romero** - *Software Developer*
    * 🎓 **Associate Degree in Web Application Development (DAW)**
    * 🚀 **Currently pursuing an Associate Degree in Multi-platform Application Development (DAM)**
    * 🔗 **GitHub:** [Ryze05](https://github.com/Ryze05)

---

## 📄 License

**Copyright © 2026 Rommel Romero - FormaFit**

**All Rights Reserved.** This project is a private professional portfolio piece. The source code, AI prompts, database structures, and assets are the exclusive property of the author. 

* **No Derivatives:** Unauthorized copying, modification, or distribution of this software is strictly prohibited.
* **Non-Commercial:** Use of this code for commercial purposes, financial gain, or migration to other platforms by third parties is not allowed.
* **Portfolio Use Only:** Public access to this repository is granted for demonstration and code review purposes only.

For more details, please see the [LICENSE](LICENSE) file.


© 2026 Rommel Romero - FormaFit