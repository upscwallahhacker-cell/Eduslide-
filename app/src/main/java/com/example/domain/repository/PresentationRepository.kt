package com.example.domain.repository

import com.example.domain.model.Presentation
import com.example.domain.model.Slide
import kotlinx.coroutines.flow.Flow

interface PresentationRepository {
    fun getAllPresentationsFlow(): Flow<List<Presentation>>
    suspend fun getPresentationById(id: String): Presentation?
    suspend fun savePresentation(presentation: Presentation)
    suspend fun deletePresentation(id: String)
    fun getSlidesFlow(presentationId: String): Flow<List<Slide>>
    suspend fun getSlidesList(presentationId: String): List<Slide>
    suspend fun saveSlides(slides: List<Slide>)
}
