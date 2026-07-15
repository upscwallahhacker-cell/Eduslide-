package com.example.data.repository

import com.example.data.local.AppDao
import com.example.data.local.PresentationEntity
import com.example.data.local.SlideEntity
import com.example.domain.model.Presentation
import com.example.domain.model.Slide
import com.example.domain.repository.PresentationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class PresentationRepositoryImpl(private val appDao: AppDao) : PresentationRepository {
    override fun getAllPresentationsFlow(): Flow<List<Presentation>> {
        return appDao.getAllPresentationsFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getPresentationById(id: String): Presentation? {
        return appDao.getPresentationById(id)?.toDomain()
    }

    override suspend fun savePresentation(presentation: Presentation) {
        appDao.insertPresentation(PresentationEntity.fromDomain(presentation))
    }

    override suspend fun deletePresentation(id: String) {
        appDao.deletePresentationById(id)
        appDao.deleteSlidesForPresentation(id)
    }

    override fun getSlidesFlow(presentationId: String): Flow<List<Slide>> {
        return appDao.getSlidesForPresentationFlow(presentationId).map { entities ->
            entities.map { it.toDomain() }
        }
    }

    override suspend fun getSlidesList(presentationId: String): List<Slide> {
        return appDao.getSlidesForPresentation(presentationId).map { it.toDomain() }
    }

    override suspend fun saveSlides(slides: List<Slide>) {
        appDao.insertSlides(slides.map { SlideEntity.fromDomain(it) })
    }
}
