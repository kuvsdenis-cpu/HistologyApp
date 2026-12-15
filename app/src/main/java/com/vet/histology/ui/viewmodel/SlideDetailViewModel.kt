package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.VetApplication
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.model.Slide
import com.vet.histology.utils.AchievementManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class SlideDetailViewModel(
    private val prefs: PreferencesManager
) : ViewModel() {

    private val atlasRepository = VetApplication.atlasRepository
    private val achievementManager = AchievementManager(prefs)

    private val _slide = MutableStateFlow<Slide?>(null)
    val slide: StateFlow<Slide?> = _slide

    private val _isFavorite = MutableStateFlow(false)
    val isFavorite: StateFlow<Boolean> = _isFavorite

    private val _note = MutableStateFlow("")
    val note: StateFlow<String> = _note

    fun loadSlide(slideId: String) {
        viewModelScope.launch {
            val foundSlide = atlasRepository.getSlideById(slideId)
            _slide.value = foundSlide
            if (foundSlide != null) {
                _isFavorite.value = prefs.progress.isFavorite(slideId)
                prefs.progress.markSlideViewed(slideId)
                _note.value = prefs.progress.getAllNotes()[slideId] ?: ""

                val viewedSlides = prefs.progress.getViewedSlidesFlow().first()
                val sections = atlasRepository.sections.value
                achievementManager.checkSlideViewed(viewedSlides, sections)
            }
        }
    }

    fun toggleFavorite() {
        val slideId = _slide.value?.id ?: return
        viewModelScope.launch {
            prefs.progress.toggleFavorite(slideId)
            _isFavorite.value = prefs.progress.isFavorite(slideId)
            val favorites = prefs.progress.getFavoritesFlow().first()
            achievementManager.checkFavorites(favorites)
        }
    }

    fun saveNote(noteText: String) {
        val slideId = _slide.value?.id ?: return
        viewModelScope.launch {
            prefs.progress.saveNote(slideId, noteText)
            _note.value = noteText
            if (noteText.isNotBlank()) {
                val allNotes = prefs.progress.getAllNotes()
                achievementManager.checkNotes(allNotes)
            }
        }
    }

    companion object {
        fun Factory(prefs: PreferencesManager): ViewModelProvider.Factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                return SlideDetailViewModel(prefs) as T
            }
        }
    }
}