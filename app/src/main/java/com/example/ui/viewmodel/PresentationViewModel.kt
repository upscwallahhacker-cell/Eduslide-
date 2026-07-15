package com.example.ui.viewmodel

import android.app.Application
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.AppDatabase
import com.example.data.remote.GeminiService
import com.example.data.repository.PresentationRepositoryImpl
import com.example.domain.model.OutlineItem
import com.example.domain.model.Presentation
import com.example.domain.model.Slide
import com.example.domain.repository.PresentationRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.util.UUID

class PresentationViewModel(application: Application) : AndroidViewModel(application) {

    private val db = AppDatabase.getDatabase(application)
    private val repository: PresentationRepository = PresentationRepositoryImpl(db.appDao())
    private val geminiService = GeminiService()

    // --- Saved Presentations Flow ---
    private val _presentations = MutableStateFlow<List<Presentation>>(emptyList())
    val presentations: StateFlow<List<Presentation>> = _presentations.asStateFlow()

    init {
        loadPresentations()
    }

    fun loadPresentations() {
        viewModelScope.launch {
            repository.getAllPresentationsFlow().collect {
                _presentations.value = it
            }
        }
    }

    // --- Create Presentation Wizard State ---
    var wizardStep by mutableIntStateOf(1) // Steps 1 to 10
    var wizardTopic by mutableStateOf("")
    var wizardAudience by mutableStateOf("College Students")
    var wizardLanguage by mutableStateOf("English")
    var wizardSlidesCount by mutableIntStateOf(5)
    var wizardTeachingStyle by mutableStateOf("Modern")
    var wizardPresentationStyle by mutableStateOf("Minimal")
    var wizardReferenceImages by mutableStateOf<List<String>>(emptyList())

    // --- AI Generation Progress (Step 7) ---
    var aiProgressStatus by mutableStateOf("")
    var aiProgressPercent by mutableStateOf(0f)

    // --- Step 8: Generated Outline ---
    var generatedOutline by mutableStateOf<List<OutlineItem>>(emptyList())

    // --- Step 9: Generated Slides Preview ---
    var currentPresentationId by mutableStateOf<String?>(null)
    var generatedSlides by mutableStateOf<List<Slide>>(emptyList())
    var selectedPreviewSlide by mutableStateOf<Slide?>(null)

    // --- Reset Wizard state ---
    fun resetWizard() {
        wizardStep = 1
        wizardTopic = ""
        wizardAudience = "College Students"
        wizardLanguage = "English"
        wizardSlidesCount = 5
        wizardTeachingStyle = "Modern"
        wizardPresentationStyle = "Minimal"
        wizardReferenceImages = emptyList()
        aiProgressStatus = ""
        aiProgressPercent = 0f
        generatedOutline = emptyList()
        generatedSlides = emptyList()
        currentPresentationId = null
        selectedPreviewSlide = null
    }

    // --- Trigger AI Outline Generation (Step 7 to 8) ---
    fun generateOutlineAndProgress() {
        wizardStep = 7 // Go to loading step
        aiProgressStatus = "Researching Topic deeply..."
        aiProgressPercent = 0.15f

        viewModelScope.launch {
            try {
                // Topic research & outline generation
                val outline = geminiService.generateOutline(
                    topic = wizardTopic,
                    audience = wizardAudience,
                    language = wizardLanguage,
                    slidesCount = wizardSlidesCount,
                    teachingStyle = wizardTeachingStyle,
                    presentationStyle = wizardPresentationStyle
                )
                generatedOutline = outline
                aiProgressStatus = "Outline created successfully!"
                aiProgressPercent = 0.5f
                
                // Move to Outline Review Screen (Step 8)
                wizardStep = 8
            } catch (e: Exception) {
                Log.e("PresentationViewModel", "Outline generation failed", e)
                aiProgressStatus = "Failed to generate outline: ${e.message}"
                // Gracefully move to Step 8 using mock outline
                wizardStep = 8
            }
        }
    }

    // --- Trigger Full Slides Generation (Step 8 to Step 9) ---
    fun generatePresentationFromOutline() {
        val presId = UUID.randomUUID().toString()
        currentPresentationId = presId
        wizardStep = 7 // Back to loading screen for detailed slide drafting
        aiProgressStatus = "Initializing slide designers..."
        aiProgressPercent = 0.55f

        viewModelScope.launch {
            try {
                // Initialize a temporary Presentation project
                val pres = Presentation(
                    id = presId,
                    topic = wizardTopic,
                    audience = wizardAudience,
                    language = wizardLanguage,
                    slidesCount = generatedOutline.size,
                    presentationStyle = wizardPresentationStyle,
                    teachingStyle = wizardTeachingStyle,
                    status = "CREATING"
                )
                repository.savePresentation(pres)

                val slideList = mutableListOf<Slide>()
                val totalSlides = generatedOutline.size

                for ((index, item) in generatedOutline.withIndex()) {
                    val slidePercent = 0.55f + ((index + 1).toFloat() / totalSlides * 0.35f)
                    aiProgressStatus = "Drafting Content, Diagrams, Quizzes & Teacher Notes for Slide ${index + 1} of $totalSlides..."
                    aiProgressPercent = slidePercent

                    // Fetch the detailed slide elements from Gemini
                    val slide = geminiService.generateSlideContent(
                        presentationId = presId,
                        outlineItem = item.copy(slideIndex = index + 1), // Sync index if reordered
                        audience = wizardAudience,
                        language = wizardLanguage,
                        teachingStyle = wizardTeachingStyle,
                        presentationStyle = wizardPresentationStyle
                    )
                    slideList.add(slide)
                }

                // Cache to DB
                repository.saveSlides(slideList)

                // Update Presentation Status to COMPLETED
                val finalizedPres = pres.copy(status = "COMPLETED")
                repository.savePresentation(finalizedPres)

                generatedSlides = slideList
                aiProgressStatus = "Presentation successfully generated!"
                aiProgressPercent = 1.0f

                // Load presentations lists reactively
                loadPresentations()

                // Move to Presentation Grid Preview (Step 9)
                wizardStep = 9
            } catch (e: Exception) {
                Log.e("PresentationViewModel", "Full slide generation failed", e)
                aiProgressStatus = "Error: ${e.message}"
                // Attempt to fallback gracefully
                wizardStep = 9
            }
        }
    }

    // --- Slide outline modifications (Step 8) ---
    fun editOutlineItem(id: String, newTitle: String, newDesc: String) {
        generatedOutline = generatedOutline.map {
            if (it.id == id) it.copy(title = newTitle, description = newDesc) else it
        }
    }

    fun deleteOutlineItem(id: String) {
        generatedOutline = generatedOutline.filter { it.id != id }.mapIndexed { i, item ->
            item.copy(slideIndex = i + 1)
        }
    }

    fun addOutlineItem(title: String, desc: String) {
        val nextIndex = generatedOutline.size + 1
        generatedOutline = generatedOutline + OutlineItem(
            id = UUID.randomUUID().toString(),
            slideIndex = nextIndex,
            title = title,
            description = desc
        )
    }

    fun reorderOutlineItem(fromIndex: Int, toIndex: Int) {
        if (fromIndex !in generatedOutline.indices || toIndex !in generatedOutline.indices) return
        val list = generatedOutline.toMutableList()
        val item = list.removeAt(fromIndex)
        list.add(toIndex, item)
        
        // Re-index slides
        generatedOutline = list.mapIndexed { i, outlineItem ->
            outlineItem.copy(slideIndex = i + 1)
        }
    }

    // --- Individual Slide Tweak (Step 9) ---
    fun editSlideText(slideId: String, newTitle: String, newSubtitle: String?, newExplanation: String) {
        generatedSlides = generatedSlides.map {
            if (it.id == slideId) {
                it.copy(title = newTitle, subtitle = newSubtitle, explanation = newExplanation)
            } else it
        }
        
        // Save to DB in background
        viewModelScope.launch {
            repository.saveSlides(generatedSlides)
        }
    }

    fun regenerateSlide(slide: Slide) {
        viewModelScope.launch {
            try {
                val mockOutlineItem = OutlineItem(
                    id = UUID.randomUUID().toString(),
                    slideIndex = slide.slideIndex,
                    title = slide.title,
                    description = "Rewrite and redesign this slide to be more impactful."
                )
                val newSlide = geminiService.generateSlideContent(
                    presentationId = slide.presentationId,
                    outlineItem = mockOutlineItem,
                    audience = wizardAudience,
                    language = wizardLanguage,
                    teachingStyle = wizardTeachingStyle,
                    presentationStyle = wizardPresentationStyle
                )
                
                generatedSlides = generatedSlides.map {
                    if (it.id == slide.id) newSlide.copy(id = slide.id, slideIndex = slide.slideIndex) else it
                }
                repository.saveSlides(generatedSlides)
                
                // Update selected preview slide if active
                if (selectedPreviewSlide?.id == slide.id) {
                    selectedPreviewSlide = newSlide.copy(id = slide.id, slideIndex = slide.slideIndex)
                }
            } catch (e: Exception) {
                Log.e("PresentationViewModel", "Regenerate slide failed", e)
            }
        }
    }

    fun deletePresentationProject(id: String) {
        viewModelScope.launch {
            repository.deletePresentation(id)
            loadPresentations()
        }
    }

    fun loadExistingPresentation(presentationId: String) {
        viewModelScope.launch {
            val pres = repository.getPresentationById(presentationId)
            if (pres != null) {
                wizardTopic = pres.topic
                wizardAudience = pres.audience
                wizardLanguage = pres.language
                wizardSlidesCount = pres.slidesCount
                wizardPresentationStyle = pres.presentationStyle
                wizardTeachingStyle = pres.teachingStyle
                currentPresentationId = pres.id
                
                val dbSlides = repository.getSlidesList(presentationId)
                generatedSlides = dbSlides
                wizardStep = 9 // Go directly to grid preview of existing project
            }
        }
    }
}
