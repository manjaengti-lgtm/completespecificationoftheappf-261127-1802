package com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aibuilt.nativeandroidappkotlinjetpackc.data.VideoRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SearchViewModel(private val repository: VideoRepository) : ViewModel() {
    private val feed = FeedLoader(viewModelScope)
    val state: StateFlow<FeedState> = feed.state

    private val _query = MutableStateFlow("")
    val query: StateFlow<String> = _query.asStateFlow()

    private val _validation = MutableStateFlow<String?>(null)
    val validation: StateFlow<String?> = _validation.asStateFlow()

    private val _submitted = MutableStateFlow("")
    val submitted: StateFlow<String> = _submitted.asStateFlow()

    fun onQueryChange(value: String) {
        _query.value = value
        _validation.value = null
    }

    fun submit(): Boolean {
        val q = _query.value.trim()
        when {
            q.isEmpty() -> {
                _validation.value = "Type something to search for"
                return false
            }
            q.length < 2 -> {
                _validation.value = "Use at least 2 characters"
                return false
            }
        }
        _validation.value = null
        _submitted.value = q
        feed.start { page -> repository.search(q, page) }
        return true
    }

    fun clear() {
        _query.value = ""
        _submitted.value = ""
        _validation.value = null
        feed.clear()
    }

    fun retry() = feed.refresh()

    fun loadMore() = feed.loadMore()

    companion object {
        fun factory(repository: VideoRepository) = viewModelFactory {
            initializer { SearchViewModel(repository) }
        }
    }
}
