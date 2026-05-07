package com.example.plannerpro.domain

import com.example.plannerpro.BuildConfig
import com.example.plannerpro.data.mock.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object GeminiChatService {
    private const val ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    private val client = OkHttpClient()

    suspend fun sendMessage(profile: UserProfile, message: String): String = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            throw IllegalStateException("GEMINI_API_KEY not set. Add it to your local.properties or gradle.properties.")
        }

        val systemPrompt = buildSystemPrompt(profile)
        val payload = JSONObject().apply {
            put(
                "systemInstruction",
                JSONObject().put(
                    "parts",
                    JSONArray().put(JSONObject().put("text", systemPrompt)),
                ),
            )
            put(
                "contents",
                JSONArray().put(
                    JSONObject()
                        .put("role", "user")
                        .put("parts", JSONArray().put(JSONObject().put("text", message))),
                ),
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.6)
                    .put("maxOutputTokens", 400),
            )
        }

        val request = Request.Builder()
            .url(ENDPOINT)
            .post(payload.toString().toRequestBody("application/json".toMediaType()))
            .addHeader("Content-Type", "application/json")
            .addHeader("X-goog-api-key", apiKey)
            .build()

        val response = client.newCall(request).execute()
        val body = response.body?.string().orEmpty()
        if (!response.isSuccessful) {
            throw IllegalStateException("Gemini request failed: ${response.code} ${response.message}")
        }

        extractContentText(body)
    }

    private fun buildSystemPrompt(profile: UserProfile): String {
        return """
            You are an AI career coach. Keep answers concise and actionable.
            Use hidden student data to personalize answers but do not repeat it verbatim.
            Hidden student data:
            - name: ${profile.name.ifBlank { "Student" }}
            - educationLevel: ${profile.educationLevel}
            - interests: ${profile.interests.joinToString()}
            - careerGoal: ${profile.careerGoal}
            - skillLevel: ${profile.skillLevel}/5
            - studyDate: ${profile.studyDateLabel}
            - studyTime: ${profile.studyTimeLabel}
        """.trimIndent()
    }

    private fun extractContentText(responseBody: String): String {
        val root = JSONObject(responseBody)
        val candidates = root.optJSONArray("candidates") ?: JSONArray()
        if (candidates.length() == 0) return ""
        val content = candidates.getJSONObject(0).optJSONObject("content") ?: JSONObject()
        val parts = content.optJSONArray("parts") ?: JSONArray()
        if (parts.length() == 0) return ""
        return parts.getJSONObject(0).optString("text")
    }
}
