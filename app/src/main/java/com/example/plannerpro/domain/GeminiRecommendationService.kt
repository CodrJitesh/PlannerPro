package com.example.plannerpro.domain

import com.example.plannerpro.BuildConfig
import com.example.plannerpro.data.mock.CareerRecommendation
import com.example.plannerpro.data.mock.ResourceLink
import com.example.plannerpro.data.mock.RoadmapStep
import com.example.plannerpro.data.mock.UserProfile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject

object GeminiRecommendationService {
    private const val ENDPOINT =
        "https://generativelanguage.googleapis.com/v1beta/models/gemini-2.5-flash:generateContent"

    private val client = OkHttpClient()

    suspend fun generate(profile: UserProfile): CareerRecommendation = withContext(Dispatchers.IO) {
        val apiKey = BuildConfig.GEMINI_API_KEY
        if (apiKey.isBlank()) {
            throw IllegalStateException("GEMINI_API_KEY not set. Add it to your local.properties or gradle.properties.")
        }

        val systemPrompt = buildSystemPrompt(profile)
        val userPrompt = buildUserPrompt()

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
                        .put("parts", JSONArray().put(JSONObject().put("text", userPrompt))),
                ),
            )
            put(
                "generationConfig",
                JSONObject()
                    .put("temperature", 0.4)
                    .put("maxOutputTokens", 900),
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

        val contentText = extractContentText(body)
        val jsonText = extractJson(contentText)
        parseRecommendation(jsonText)
    }

    private fun buildSystemPrompt(profile: UserProfile): String {
        return """
            You are CareerGuide AI. Generate concise, actionable student career roadmaps.
            Use the hidden student data below to personalize output but do not repeat it verbatim.
            Hidden student data:
            - name: ${profile.name.ifBlank { "Student" }}
            - educationLevel: ${profile.educationLevel}
            - interests: ${profile.interests.joinToString()}
            - careerGoal: ${profile.careerGoal}
            - skillLevel: ${profile.skillLevel}/5
            - studyDate: ${profile.studyDateLabel}
            - studyTime: ${profile.studyTimeLabel}
            Rules:
            - Return ONLY valid JSON, no markdown.
            - Keep the roadmap to 4 steps.
            - Provide 2-3 careers, 5-7 required skills, and 2 resources.
        """.trimIndent()
    }

    private fun buildUserPrompt(): String {
        return """
            Create a personalized career recommendation in this JSON schema:
            {
              "summary": "...",
              "careers": ["..."],
              "requiredSkills": ["..."],
              "roadmap": [
                {"title":"Month 1", "detail":"...", "completion":0.25}
              ],
              "resources": [
                {"title":"...", "url":"https://..."}
              ]
            }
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

    private fun extractJson(raw: String): String {
        val fenced = Regex("```(?:json)?\\s*([\\s\\S]*?)```").find(raw)?.groupValues?.get(1)
        if (!fenced.isNullOrBlank()) return fenced.trim()
        val start = raw.indexOf('{')
        val end = raw.lastIndexOf('}')
        return if (start >= 0 && end > start) raw.substring(start, end + 1).trim() else raw.trim()
    }

    private fun parseRecommendation(json: String): CareerRecommendation {
        val root = JSONObject(json)
        val summary = root.optString("summary")
        val careers = root.optJSONArray("careers").toStringList()
        val skills = root.optJSONArray("requiredSkills").toStringList()
        val roadmap = parseRoadmap(root.optJSONArray("roadmap"))
        val resources = parseResources(root.optJSONArray("resources"))

        if (summary.isBlank() || careers.isEmpty() || skills.isEmpty() || roadmap.isEmpty()) {
            throw IllegalStateException("Gemini returned incomplete recommendation JSON.")
        }

        return CareerRecommendation(
            summary = summary,
            careers = careers,
            requiredSkills = skills,
            roadmap = roadmap,
            resources = resources,
        )
    }

    private fun parseRoadmap(array: JSONArray?): List<RoadmapStep> {
        if (array == null || array.length() == 0) return emptyList()
        val steps = mutableListOf<RoadmapStep>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title")
            val detail = item.optString("detail")
            val completion = item.optDouble("completion", (i + 1).toDouble() / array.length()).toFloat()
            if (title.isNotBlank() && detail.isNotBlank()) {
                steps.add(RoadmapStep(title, detail, completion.coerceIn(0f, 1f)))
            }
        }
        return steps
    }

    private fun parseResources(array: JSONArray?): List<ResourceLink> {
        if (array == null || array.length() == 0) return emptyList()
        val resources = mutableListOf<ResourceLink>()
        for (i in 0 until array.length()) {
            val item = array.optJSONObject(i) ?: continue
            val title = item.optString("title")
            val url = item.optString("url")
            if (title.isNotBlank() && url.isNotBlank()) {
                resources.add(ResourceLink(title, url))
            }
        }
        return resources
    }

    private fun JSONArray?.toStringList(): List<String> {
        if (this == null || length() == 0) return emptyList()
        val items = mutableListOf<String>()
        for (i in 0 until length()) {
            val value = optString(i)
            if (value.isNotBlank()) items.add(value)
        }
        return items
    }
}
