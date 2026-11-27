package com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel

import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class FeedState(
    val videos: List<Video> = emptyList(),
    val loading: Boolean = false,
    val loadingMore: Boolean = false,
    val error: Boolean = false,
    val page: Int = 1,
    val endReached: Boolean = false,
    val started: Boolean = false
)

class FeedLoader(private val scope: CoroutineScope) {
    private val _state = MutableStateFlow(FeedState())
    val state: StateFlow<FeedState> = _state.asStateFlow()

    private var loader: (suspend (Int) -> List<Video>)? = null
    private var job: Job? = null

    fun start(newLoader: suspend (Int) -> List<Video>) {
        loader = newLoader
        job?.cancel()
        _state.value = FeedState(loading = true, started = true)
        launchFirstPage(newLoader)
    }

    fun refresh() {
        val current = loader ?: return
        job?.cancel()
        _state.update { it.copy(loading = true, loadingMore = false, error = false, started = true) }
        launchFirstPage(current)
    }

    private fun launchFirstPage(current: suspend (Int) -> List<Video>) {
        job = scope.launch {
            val result = current(1)
            _state.value = FeedState(
                videos = result,
                loading = false,
                error = result.isEmpty(),
                page = 1,
                endReached = result.isEmpty(),
                started = true
            )
        }
    }

    fun loadMore() {
        val current = loader ?: return
        val s = _state.value
        if (s.loading || s.loadingMore || s.endReached || s.videos.isEmpty()) return
        _state.update { it.copy(loadingMore = true) }
        val nextPage = s.page + 1
        job = scope.launch {
            val more = current(nextPage)
            _state.update { cur ->
                val merged = (cur.videos + more).distinctBy { it.url }
                cur.copy(
                    videos = merged,
                    page = nextPage,
                    loadingMore = false,
                    endReached = merged.size == cur.videos.size
                )
            }
        }
    }

    fun clear() {
        job?.cancel()
        loader = null
        _state.value = FeedState()
    }
}
