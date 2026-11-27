package com.aibuilt.nativeandroidappkotlinjetpackc.data.sites

import com.aibuilt.nativeandroidappkotlinjetpackc.data.Http
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import org.jsoup.nodes.Document

class XVideosSite : Site {
    override val name: String = "XVideos"
    override val baseUrl: String = "https://www.xvideos.com"

    override val categories: List<Category> = listOf(
        "Amateur", "Anal", "Asian", "BBW", "Big Ass", "Big Tits", "Blonde", "Brunette", "Creampie",
        "Ebony", "Indian", "Latina", "Lesbian", "Mature", "MILF", "POV", "Redhead", "Threesome"
    ).map { Category(it, it.lowercase(), it.lowercase()) }

    override suspend fun browse(page: Int): List<Video> =
        parse(Http.document("$baseUrl/new/$page"))

    override suspend fun search(query: String, page: Int): List<Video> =
        parse(Http.document("$baseUrl/?k=${encodeQuery(query)}&p=${(page - 1).coerceAtLeast(0)}"))

    override suspend fun category(category: Category, page: Int): List<Video> =
        search(category.keyword, page)

    private fun parse(doc: Document): List<Video> =
        doc.select("div.thumb-block").mapNotNull { item ->
            val link = item.selectFirst("p.title a[href]")
                ?: item.selectFirst("div.thumb a[href]")
                ?: return@mapNotNull null
            val url = link.absUrl("href").substringBefore("#")
            if (!url.contains("/video")) return@mapNotNull null
            val title = link.attr("title").ifBlank { link.ownText() }.trim()
            val duration = item.selectFirst("span.duration")?.text()?.trim().orEmpty()
            val id = item.attr("data-id").ifBlank {
                item.selectFirst("img[data-videoid]")?.attr("data-videoid").orEmpty()
            }
            Video(
                url = url,
                title = title,
                thumbnail = item.findThumbnail(),
                duration = duration,
                site = name,
                embedUrl = if (id.isNotBlank()) "$baseUrl/embedframe/$id" else ""
            )
        }.cleaned()
}
