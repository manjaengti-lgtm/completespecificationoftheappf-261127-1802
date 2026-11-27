package com.aibuilt.nativeandroidappkotlinjetpackc.data.sites

import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import org.jsoup.nodes.Element
import java.net.URLEncoder

interface Site {
    val name: String
    val baseUrl: String
    val categories: List<Category>

    suspend fun browse(page: Int): List<Video>

    suspend fun search(query: String, page: Int = 1): List<Video>

    suspend fun category(category: Category, page: Int): List<Video>
}

private val thumbAttributes = listOf("data-mediumthumb", "data-thumb_url", "data-src", "data-original", "src")

internal fun Element.findThumbnail(): String {
    val images = if (tagName().equals("img", ignoreCase = true)) listOf(this) else select("img")
    for (img in images) {
        for (attr in thumbAttributes) {
            if (!img.hasAttr(attr)) continue
            val url = img.absUrl(attr).replace("THUMBNUM", "1")
            if (url.startsWith("http") &&
                !url.endsWith(".gif", ignoreCase = true) &&
                !url.contains("blank", ignoreCase = true)
            ) return url
        }
    }
    return ""
}

internal fun List<Video>.cleaned(): List<Video> =
    filter { it.url.startsWith("http") && it.title.isNotBlank() }.distinctBy { it.url }

internal fun encodeQuery(query: String): String = URLEncoder.encode(query.trim(), "UTF-8")
