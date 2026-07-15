package com.example.domain.model

import com.squareup.moshi.JsonClass

@JsonClass(generateAdapter = true)
data class Presentation(
    val id: String,
    val topic: String,
    val audience: String,
    val language: String,
    val slidesCount: Int,
    val presentationStyle: String,
    val teachingStyle: String,
    val createdAt: Long = System.currentTimeMillis(),
    val status: String = "CREATING" // "CREATING", "COMPLETED", "FAILED"
)

@JsonClass(generateAdapter = true)
data class Slide(
    val id: String,
    val presentationId: String,
    val slideIndex: Int,
    val title: String,
    val subtitle: String? = null,
    val bulletPoints: List<String> = emptyList(),
    val explanation: String = "",
    val teacherNotes: String = "",
    val diagramType: String = "NONE", // "NONE", "FLOWCHART", "TIMELINE", "COMPARISON", "ROADMAP", "MINDMAP"
    val diagramTitle: String? = null,
    val diagramNodes: List<String> = emptyList(), // Custom node text lists for charts
    val quizQuestion: String? = null,
    val quizOptions: List<String> = emptyList(),
    val quizAnswer: String? = null,
    val exampleText: String? = null,
    val imagePrompt: String? = null,
    val imageUrl: String? = null // For downloaded/generated illustrations
)

@JsonClass(generateAdapter = true)
data class OutlineItem(
    val id: String,
    val slideIndex: Int,
    val title: String,
    val description: String
)
