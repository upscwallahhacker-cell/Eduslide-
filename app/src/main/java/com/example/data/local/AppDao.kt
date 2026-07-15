package com.example.data.local

import androidx.room.*
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    @Query("SELECT * FROM presentations ORDER BY createdAt DESC")
    fun getAllPresentationsFlow(): Flow<List<PresentationEntity>>

    @Query("SELECT * FROM presentations WHERE id = :id")
    suspend fun getPresentationById(id: String): PresentationEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPresentation(presentation: PresentationEntity)

    @Query("DELETE FROM presentations WHERE id = :id")
    suspend fun deletePresentationById(id: String)

    @Query("SELECT * FROM slides WHERE presentationId = :presentationId ORDER BY slideIndex ASC")
    fun getSlidesForPresentationFlow(presentationId: String): Flow<List<SlideEntity>>

    @Query("SELECT * FROM slides WHERE presentationId = :presentationId ORDER BY slideIndex ASC")
    suspend fun getSlidesForPresentation(presentationId: String): List<SlideEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSlides(slides: List<SlideEntity>)

    @Query("DELETE FROM slides WHERE presentationId = :presentationId")
    suspend fun deleteSlidesForPresentation(presentationId: String)
}
