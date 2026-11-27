package com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aibuilt.nativeandroidappkotlinjetpackc.data.VideoRepository
import kotlinx.coroutines.flow.StateFlow

class HomeViewModel(private val repository: VideoRepository) : ViewModel() {
    private val feed = FeedLoader(viewModelScope)
    val state: StateFlow<FeedState> = feed.state

    init {
        feed.start { page -> repository.latest(page) }
    }

    fun refresh() = feed.refresh()

    fun loadMore() = feed.loadMore()

    companion object {
        fun factory(repository: VideoRepository) = viewModelFactory {
            initializer { HomeViewModel(repository) }
        }
    }
}
