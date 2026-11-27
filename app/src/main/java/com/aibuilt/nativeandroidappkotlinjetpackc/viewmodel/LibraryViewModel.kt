package com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aibuilt.nativeandroidappkotlinjetpackc.data.AppSettings
import com.aibuilt.nativeandroidappkotlinjetpackc.data.LocalStore
import com.aibuilt.nativeandroidappkotlinjetpackc.model.HistoryEntry
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class LibraryViewModel(private val store: LocalStore) : ViewModel() {

    val favourites: StateFlow<List<Video>> =
        store.favourites.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val favouriteUrls: StateFlow<Set<String>> =
        store.favourites.map { list -> list.map { it.url }.toSet() }
            .stateIn(viewModelScope, SharingStarted.Eagerly, emptySet())

    val history: StateFlow<List<HistoryEntry>> =
        store.history.stateIn(viewModelScope, SharingStarted.Eagerly, emptyList())

    val settings: StateFlow<AppSettings> =
        store.settings.stateIn(viewModelScope, SharingStarted.Eagerly, AppSettings())

    fun toggleFavourite(video: Video) {
        viewModelScope.launch { store.toggleFavourite(video) }
    }

    fun removeFavourite(video: Video) {
        viewModelScope.launch { store.removeFavourite(video) }
    }

    fun clearFavourites() {
        viewModelScope.launch { store.clearFavourites() }
    }

    fun recordHistory(video: Video) {
        viewModelScope.launch { store.addHistory(video) }
    }

    fun clearHistory() {
        viewModelScope.launch { store.clearHistory() }
    }

    fun setAccent(index: Int) {
        viewModelScope.launch { store.setAccent(index) }
    }

    fun setDarkTheme(dark: Boolean) {
        viewModelScope.launch { store.setDarkTheme(dark) }
    }

    companion object {
        fun factory(store: LocalStore) = viewModelFactory {
            initializer { LibraryViewModel(store) }
        }
    }
}
