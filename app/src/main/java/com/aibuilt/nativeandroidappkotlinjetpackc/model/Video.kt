package com.aibuilt.nativeandroidappkotlinjetpackc.model

import android.net.Uri
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

@Serializable
data class Video(
    val url: String,
    val title: String,
    val thumbnail: String = "",
    val duration: String = "",
    val site: String = "",
    val embedUrl: String = ""
)

@Serializable
data class HistoryEntry(
    val video: Video,
    val openedAt: Long
)

data class Category(
    val name: String,
    val path: String,
    val keyword: String
)

object VideoCodec {
    private val json = Json { ignoreUnknownKeys = true }

    fun encode(video: Video): String = Uri.encode(json.encodeToString(Video.serializer(), video))

    fun decode(raw: String?): Video? {
        if (raw.isNullOrBlank()) return null
        return runCatching { json.decodeFromString(Video.serializer(), raw) }.getOrNull()
            ?: runCatching { json.decodeFromString(Video.serializer(), Uri.decode(raw)) }.getOrNull()
    }
}
