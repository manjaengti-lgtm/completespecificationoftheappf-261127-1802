package com.aibuilt.nativeandroidappkotlinjetpackc.data.sites

import com.aibuilt.nativeandroidappkotlinjetpackc.data.Http
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Category
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import org.jsoup.nodes.Document

class PornhubSite : Site {
    override val name: String = "Pornhub"
    override val baseUrl: String = "https://www.pornhub.com"

    private val cookies = "accessAgeDisclaimerPH=1; accessAgeDisclaimerUK=1; accessPH=1; age_verified=1; platform=pc"
    private val viewKeyRegex = Regex("viewkey=([A-Za-z0-9]+)")

    override val categories: List<Category> = listOf(
        Category("Amateur", "3", "amateur"),
        Category("Anal", "35", "anal"),
        Category("Asian", "1", "asian"),
        Category("Babe", "5", "babe"),
        Category("BBW", "6", "bbw"),
        Category("Big Ass", "4", "big ass"),
        Category("Big Tits", "8", "big tits"),
        Category("Blonde", "9", "blonde"),
        Category("Brunette", "11", "brunette"),
        Category("Ebony", "17", "ebony"),
        Category("Hentai", "36", "hentai"),
        Category("Latina", "26", "latina"),
        Category("Lesbian", "27", "lesbian"),
        Category("Mature", "28", "mature"),
        Category("MILF", "29", "milf"),
        Category("POV", "41", "pov"),
        Category("Redhead", "42", "redhead"),
        Category("Threesome", "65", "threesome")
    )

    override suspend fun browse(page: Int): List<Video> =
        parse(Http.document("$baseUrl/video?o=cm&page=$page", cookies))

    override suspend fun search(query: String, page: Int): List<Video> =
        parse(Http.document("$baseUrl/video/search?search=${encodeQuery(query)}&page=$page", cookies))

    override suspend fun category(category: Category, page: Int): List<Video> {
        val direct = runCatching {
            parse(Http.document("$baseUrl/video?c=${category.path}&page=$page", cookies))
        }.getOrDefault(emptyList())
        return direct.ifEmpty { search(category.keyword, page) }
    }

    private fun parse(doc: Document): List<Video> =
        doc.select("li.pcVideoListItem, li.videoBox, li.videoblock").mapNotNull { item ->
            val link = item.selectFirst("span.title a[href], a[href*=view_video.php]") ?: return@mapNotNull null
            val href = link.absUrl("href")
            val key = viewKeyRegex.find(href)?.groupValues?.get(1) ?: return@mapNotNull null
            val titleLink = item.selectFirst("span.title a")
            val title = (titleLink?.attr("title")?.ifBlank { titleLink.text() } ?: link.attr("title"))
                .ifBlank { item.selectFirst("img")?.attr("alt").orEmpty() }
                .trim()
            val duration = item.selectFirst("var.duration, .duration")?.text()?.trim().orEmpty()
            Video(
                url = "$baseUrl/view_video.php?viewkey=$key",
                title = title,
                thumbnail = item.findThumbnail(),
                duration = duration,
                site = name,
                embedUrl = "$baseUrl/embed/$key"
            )
        }.cleaned()
}
