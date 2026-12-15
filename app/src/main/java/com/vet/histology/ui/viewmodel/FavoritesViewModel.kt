package com.vet.histology.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.vet.histology.data.datastore.PreferencesManager
import com.vet.histology.data.model.Slide
import com.vet.histology.data.repository.AtlasRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class FavoritesViewModel(
    private val atlasRepository: AtlasRepository,
    private val prefs: PreferencesManager
) : ViewModel() {

    private val _favorites = MutableStateFlow<List<Slide>>(emptyList())
    val favorites: StateFlow<List<Slide>> = _favorites.asStateFlow()

    init {
        loadFavorites()
    }

    fun loadFavorites() {
        viewModelScope.launch {
            prefs.progress.getFavoritesFlow().collect { favoriteIds ->
                val allSlides = atlasRepository.getAllSlides()
                _favorites.value = allSlides.filter { favoriteIds.contains(it.id) }
            }
        }
    }

    class Factory(
        private val atlasRepository: AtlasRepository,
        private val prefs: PreferencesManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return FavoritesViewModel(atlasRepository, prefs) as T
        }
    }
}