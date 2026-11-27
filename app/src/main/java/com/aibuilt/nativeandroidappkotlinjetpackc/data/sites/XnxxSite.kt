package com.aibuilt.nativeandroidappkotlinjetpackc.data.sites

import com.aibuilt.nativeandroidappkotlinjetpackc.data.Http
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import org.jsoup.nodes.Document

class XnxxSite : Site {
    override val name: String = "XNXX"
    override val baseUrl: String = "https://www.xnxx.com"

    private val durationRegex = Regex("""(\d+\s*(?:h|min|sec)(?:\s*\d+\s*(?:min|sec))?)""")

    override val categories: List<Category> = listOf(
        "Amateur", "Anal", "Asian", "BBW", "Big Ass", "Big Tits", "Blonde", "Brunette", "Creampie",
        "Ebony", "Indian", "Latina", "Lesbian", "Mature", "MILF", "POV", "Redhead", "Threesome"
    ).map { Category(it, it.lowercase(), it.lowercase()) }

    override suspend fun browse(page: Int): List<Video> {
        val url = if (page <= 1) "$baseUrl/todays-selection" else "$baseUrl/todays-selection/${page - 1}"
        val result = runCatching { parse(Http.document(url)) }.getOrDefault(emptyList())
        return if (result.isEmpty() && page <= 1) parse(Http.document("$baseUrl/")) else result
    }

    override suspend fun search(query: String, page: Int): List<Video> {
        val q = encodeQuery(query)
        val url = if (page <= 1) "$baseUrl/search/$q" else "$baseUrl/search/$q/${page - 1}"
        return parse(Http.document(url))
    }

    override suspend fun category(category: Category, page: Int): List<Video> =
        search(category.keyword, page)

    private fun parse(doc: Document): List<Video> =
        doc.select("div.thumb-block").mapNotNull { item ->
            val link = item.selectFirst("div.thumb-under a[href*=/video-]")
                ?: item.selectFirst("div.thumb a[href*=/video-]")
                ?: return@mapNotNull null
            val url = link.absUrl("href").replace("/THUMBNUM/", "/1/")
            if (!url.contains("/video-")) return@mapNotNull null
            val title = link.attr("title").ifBlank { link.text() }.trim()
            val meta = item.selectFirst("p.metadata")?.ownText().orEmpty()
            val duration = durationRegex.find(meta)?.value?.trim().orEmpty()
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
