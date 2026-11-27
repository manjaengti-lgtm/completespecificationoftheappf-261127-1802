package com.aibuilt.nativeandroidappkotlinjetpackc.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.aibuilt.nativeandroidappkotlinjetpackc.data.VideoRepository
import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.Site
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class CategoriesViewModel(private val repository: VideoRepository) : ViewModel() {
    val sites: List<Site> = repository.sites

    private val feed = FeedLoader(viewModelScope)
    val state: StateFlow<FeedState> = feed.state

    private val _siteIndex = MutableStateFlow(0)
    val siteIndex: StateFlow<Int> = _siteIndex.asStateFlow()

    private val _category = MutableStateFlow<Category?>(null)
    val category: StateFlow<Category?> = _category.asStateFlow()

    fun selectSite(index: Int) {
        if (index !in sites.indices || index == _siteIndex.value) return
        _siteIndex.value = index
        _category.value = null
        feed.clear()
    }

    fun selectCategory(category: Category) {
        val site = sites[_siteIndex.value]
        _category.value = category
        feed.start { page -> repository.category(site, category, page) }
    }

    fun retry() = feed.refresh()

    fun loadMore() = feed.loadMore()

    companion object {
        fun factory(repository: VideoRepository) = viewModelFactory {
            initializer { CategoriesViewModel(repository) }
        }
    }
}
