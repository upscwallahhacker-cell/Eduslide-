package com.example.data.remote

import android.util.Log
import com.example.BuildConfig
import com.example.domain.model.OutlineItem
import com.example.domain.model.Slide
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONArray
import org.json.JSONObject
import java.util.UUID
import java.util.concurrent.TimeUnit

class GeminiService {
    private val apiKey = BuildConfig.GEMINI_API_KEY
    private val client = OkHttpClient.Builder()
        .connectTimeout(60, TimeUnit.SECONDS)
        .readTimeout(60, TimeUnit.SECONDS)
        .writeTimeout(60, TimeUnit.SECONDS)
        .build()

    private val moshi = Moshi.Builder().build()

    suspend fun generateOutline(
        topic: String,
        audience: String,
        language: String,
        slidesCount: Int,
        teachingStyle: String,
        presentationStyle: String
    ): List<OutlineItem> = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiService", "API Key is empty or placeholder!")
            return@withContext getMockOutline(topic, slidesCount)
        }

        val prompt = """
            Create a highly structured educational presentation outline about "$topic".
            Target Audience: $audience
            Language: $language
            Number of Slides: $slidesCount
            Teaching Style: $teachingStyle
            Presentation Style: $presentationStyle

            Return a valid JSON object exactly in this format, with NO code blocks or markdown wrappers:
            {
              "slides": [
                {
                  "slideIndex": 1,
                  "title": "Title of Slide",
                  "description": "Short description of slide content"
                }
              ]
            }
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(
                    JSONObject().put("text", prompt)
                ))
            ))
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.7)
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    Log.e("GeminiService", "Unsuccessful response: ${response.code} ${response.message}")
                    return@withContext getMockOutline(topic, slidesCount)
                }
                val responseStr = response.body?.string() ?: ""
                Log.d("GeminiService", "Raw Response: $responseStr")
                val responseJson = JSONObject(responseStr)
                val textResponse = responseJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val outlineObj = JSONObject(textResponse)
                val slidesArray = outlineObj.getJSONArray("slides")
                val list = mutableListOf<OutlineItem>()
                for (i in 0 until slidesArray.length()) {
                    val slideJson = slidesArray.getJSONObject(i)
                    list.add(
                        OutlineItem(
                            id = UUID.randomUUID().toString(),
                            slideIndex = slideJson.getInt("slideIndex"),
                            title = slideJson.getString("title"),
                            description = slideJson.getString("description")
                        )
                    )
                }
                list
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Outline Generation failed", e)
            getMockOutline(topic, slidesCount)
        }
    }

    suspend fun generateSlideContent(
        presentationId: String,
        outlineItem: OutlineItem,
        audience: String,
        language: String,
        teachingStyle: String,
        presentationStyle: String
    ): Slide = withContext(Dispatchers.IO) {
        if (apiKey.isEmpty() || apiKey == "MY_GEMINI_API_KEY") {
            Log.e("GeminiService", "API Key is empty or placeholder!")
            return@withContext getMockSlide(presentationId, outlineItem)
        }

        val prompt = """
            Create detailed presentation slide content for the slide title "${outlineItem.title}" (${outlineItem.description}).
            Presentation ID: $presentationId
            Target Audience: $audience
            Language: $language
            Teaching Style: $teachingStyle
            Presentation Style: $presentationStyle

            Return a valid JSON object exactly in this format, with NO code blocks or markdown wrappers:
            {
              "title": "Title of Slide",
              "subtitle": "Brief elegant tagline",
              "bulletPoints": ["Point 1", "Point 2", "Point 3"],
              "explanation": "Detailed explanation of the concepts on this slide",
              "teacherNotes": "Spoken speaker notes or teaching script",
              "diagramType": "FLOWCHART",
              "diagramTitle": "Visualizing the system structure",
              "diagramNodes": ["Step 1", "Step 2", "Step 3"],
              "quizQuestion": "An interactive review question",
              "quizOptions": ["Option A", "Option B", "Option C", "Option D"],
              "quizAnswer": "Option A",
              "exampleText": "Real-world example or case study",
              "imagePrompt": "A highly detailed prompt describing a 3D illustration of this concept"
            }

            Rule for diagramType: Must be one of "NONE", "FLOWCHART", "TIMELINE", "COMPARISON", "ROADMAP", "MINDMAP". Choose "NONE" only if no system flow, sequence, comparison, or progression makes sense. Set diagramNodes as the list of items inside that chart.
        """.trimIndent()

        val jsonRequest = JSONObject().apply {
            put("contents", JSONArray().put(
                JSONObject().put("parts", JSONArray().put(
                    JSONObject().put("text", prompt)
                ))
            ))
            put("generationConfig", JSONObject().apply {
                put("responseMimeType", "application/json")
                put("temperature", 0.7)
            })
        }

        val mediaType = "application/json; charset=utf-8".toMediaType()
        val requestBody = jsonRequest.toString().toRequestBody(mediaType)
        val request = Request.Builder()
            .url("https://generativelanguage.googleapis.com/v1beta/models/gemini-3.5-flash:generateContent?key=$apiKey")
            .post(requestBody)
            .build()

        try {
            client.newCall(request).execute().use { response ->
                if (!response.isSuccessful) {
                    return@withContext getMockSlide(presentationId, outlineItem)
                }
                val responseStr = response.body?.string() ?: ""
                val responseJson = JSONObject(responseStr)
                val textResponse = responseJson
                    .getJSONArray("candidates")
                    .getJSONObject(0)
                    .getJSONObject("content")
                    .getJSONArray("parts")
                    .getJSONObject(0)
                    .getString("text")

                val slideObj = JSONObject(textResponse)
                val bulletsArr = slideObj.optJSONArray("bulletPoints")
                val bulletsList = mutableListOf<String>()
                if (bulletsArr != null) {
                    for (i in 0 until bulletsArr.length()) {
                        bulletsList.add(bulletsArr.getString(i))
                    }
                }

                val nodesArr = slideObj.optJSONArray("diagramNodes")
                val nodesList = mutableListOf<String>()
                if (nodesArr != null) {
                    for (i in 0 until nodesArr.length()) {
                        nodesList.add(nodesArr.getString(i))
                    }
                }

                val optsArr = slideObj.optJSONArray("quizOptions")
                val optsList = mutableListOf<String>()
                if (optsArr != null) {
                    for (i in 0 until optsArr.length()) {
                        optsList.add(optsArr.getString(i))
                    }
                }

                Slide(
                    id = UUID.randomUUID().toString(),
                    presentationId = presentationId,
                    slideIndex = outlineItem.slideIndex,
                    title = slideObj.optString("title", outlineItem.title),
                    subtitle = slideObj.optString("subtitle", null),
                    bulletPoints = bulletsList,
                    explanation = slideObj.optString("explanation", ""),
                    teacherNotes = slideObj.optString("teacherNotes", ""),
                    diagramType = slideObj.optString("diagramType", "NONE"),
                    diagramTitle = slideObj.optString("diagramTitle", null),
                    diagramNodes = nodesList,
                    quizQuestion = slideObj.optString("quizQuestion", null),
                    quizOptions = optsList,
                    quizAnswer = slideObj.optString("quizAnswer", null),
                    exampleText = slideObj.optString("exampleText", null),
                    imagePrompt = slideObj.optString("imagePrompt", null),
                    imageUrl = null
                )
            }
        } catch (e: Exception) {
            Log.e("GeminiService", "Slide Generation failed for ${outlineItem.title}", e)
            getMockSlide(presentationId, outlineItem)
        }
    }

    private fun getMockOutline(topic: String, slidesCount: Int): List<OutlineItem> {
        val list = mutableListOf<OutlineItem>()
        for (i in 1..slidesCount) {
            val title = when (i) {
                1 -> "Introduction to $topic"
                2 -> "Core Fundamentals of $topic"
                3 -> "Advanced Architectures"
                4 -> "Real-world Applications & Case Studies"
                slidesCount -> "Summary & Key Takeaways"
                else -> "Deep Dive into $topic (Part ${i - 3})"
            }
            list.add(
                OutlineItem(
                    id = UUID.randomUUID().toString(),
                    slideIndex = i,
                    title = title,
                    description = "Comprehensive exploration of $topic in slide index $i."
                )
            )
        }
        return list
    }

    private fun getMockSlide(presentationId: String, item: OutlineItem): Slide {
        return Slide(
            id = UUID.randomUUID().toString(),
            presentationId = presentationId,
            slideIndex = item.slideIndex,
            title = item.title,
            subtitle = "A fundamental deep-dive perspective.",
            bulletPoints = listOf(
                "Key Concept A: Exploring primary architectural principles.",
                "Key Concept B: Practical integrations for educational research.",
                "Key Concept C: Summary of developmental roadmaps."
            ),
            explanation = "This slide focuses on explaining ${item.title} deeply, highlighting core mechanics, design decisions, and educational impact for students and researchers.",
            teacherNotes = "Start by introducing the slide topic. Emphasize Concept A, and ask students if they have experienced any real-life examples related to ${item.title}.",
            diagramType = if (item.slideIndex % 2 == 0) "FLOWCHART" else "TIMELINE",
            diagramTitle = "Workflow Matrix of ${item.title}",
            diagramNodes = listOf("Initiation Phase", "Processing Matrix", "Active Delivery", "Optimization Feedback"),
            quizQuestion = "What is the primary objective of ${item.title}?",
            quizOptions = listOf("To increase structural complexity", "To enable streamlined educational Delivery", "To bypass local validation constraints", "To disable interactive widgets"),
            quizAnswer = "To enable streamlined educational Delivery",
            exampleText = "Example case study: Educational institutes implemented this exact workflow to improve learner retention rates by up to 45%.",
            imagePrompt = "Minimalist 3D vector graphics of a glowing orb representing structured knowledge, isolated on a clean dark slate background.",
            imageUrl = null
        )
    }
}
