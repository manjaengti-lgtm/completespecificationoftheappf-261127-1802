package com.aibuilt.nativeandroidappkotlinjetpackc.data

import com.aibuilt.nativeandroidappkotlinjetpackc.data.sites.Site
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

class VideoRepository(val sites: List<Site>) {

    suspend fun latest(page: Int): List<Video> = fromAllSites { it.browse(page) }

    suspend fun search(query: String, page: Int): List<Video> = fromAllSites { it.search(query, page) }

    suspend fun category(site: Site, category: Category, page: Int): List<Video> =
        runCatching { site.category(category, page) }.getOrDefault(emptyList())

    private suspend fun fromAllSites(block: suspend (Site) -> List<Video>): List<Video> {
        val perSite = coroutineScope {
            sites.map { site ->
                async { runCatching { block(site) }.getOrDefault(emptyList()) }
            }.awaitAll()
        }
        return interleave(perSite)
    }

    private fun interleave(lists: List<List<Video>>): List<Video> {
        val out = mutableListOf<Video>()
        val max = lists.maxOfOrNull { it.size } ?: 0
        for (i in 0 until max) {
            for (list in lists) {
                if (i < list.size) out.add(list[i])
            }
        }
        return out.distinctBy { it.url }
    }
}
