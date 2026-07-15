package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.domain.model.Presentation
import com.example.domain.model.Slide

@Entity(tableName = "presentations")
data class PresentationEntity(
    @PrimaryKey val id: String,
    val topic: String,
    val audience: String,
    val language: String,
    val slidesCount: Int,
    val presentationStyle: String,
    val teachingStyle: String,
    val createdAt: Long,
    val status: String
) {
    fun toDomain() = Presentation(
        id = id,
        topic = topic,
        audience = audience,
        language = language,
        slidesCount = slidesCount,
        presentationStyle = presentationStyle,
        teachingStyle = teachingStyle,
        createdAt = createdAt,
        status = status
    )

    companion object {
        fun fromDomain(p: Presentation) = PresentationEntity(
            id = p.id,
            topic = p.topic,
            audience = p.audience,
            language = p.language,
            slidesCount = p.slidesCount,
            presentationStyle = p.presentationStyle,
            teachingStyle = p.teachingStyle,
            createdAt = p.createdAt,
            status = p.status
        )
    }
}

@Entity(tableName = "slides")
data class SlideEntity(
    @PrimaryKey val id: String,
    val presentationId: String,
    val slideIndex: Int,
    val title: String,
    val subtitle: String?,
    val bulletPoints: List<String>,
    val explanation: String,
    val teacherNotes: String,
    val diagramType: String,
    val diagramTitle: String?,
    val diagramNodes: List<String>,
    val quizQuestion: String?,
    val quizOptions: List<String>,
    val quizAnswer: String?,
    val exampleText: String?,
    val imagePrompt: String?,
    val imageUrl: String?
) {
    fun toDomain() = Slide(
        id = id,
        presentationId = presentationId,
        slideIndex = slideIndex,
        title = title,
        subtitle = subtitle,
        bulletPoints = bulletPoints,
        explanation = explanation,
        teacherNotes = teacherNotes,
        diagramType = diagramType,
        diagramTitle = diagramTitle,
        diagramNodes = diagramNodes,
        quizQuestion = quizQuestion,
        quizOptions = quizOptions,
        quizAnswer = quizAnswer,
        exampleText = exampleText,
        imagePrompt = imagePrompt,
        imageUrl = imageUrl
    )

    companion object {
        fun fromDomain(s: Slide) = SlideEntity(
            id = s.id,
            presentationId = s.presentationId,
            slideIndex = s.slideIndex,
            title = s.title,
            subtitle = s.subtitle,
            bulletPoints = s.bulletPoints,
            explanation = s.explanation,
            teacherNotes = s.teacherNotes,
            diagramType = s.diagramType,
            diagramTitle = s.diagramTitle,
            diagramNodes = s.diagramNodes,
            quizQuestion = s.quizQuestion,
            quizOptions = s.quizOptions,
            quizAnswer = s.quizAnswer,
            exampleText = s.exampleText,
            imagePrompt = s.imagePrompt,
            imageUrl = s.imageUrl
        )
    }
}
