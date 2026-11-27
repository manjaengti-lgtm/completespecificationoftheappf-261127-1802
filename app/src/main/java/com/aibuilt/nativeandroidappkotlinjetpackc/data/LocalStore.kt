package com.aibuilt.nativeandroidappkotlinjetpackc.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.aibuilt.nativeandroidappkotlinjetpackc.model.HistoryEntry
import com.aibuilt.nativeandroidappkotlinjetpackc.model.Video
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "pornplayer_store")

data class AppSettings(
    val accentIndex: Int = 0,
    val darkTheme: Boolean = true
)

class LocalStore(private val context: Context) {

    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }
    private val videoList = ListSerializer(Video.serializer())
    private val historyList = ListSerializer(HistoryEntry.serializer())

    private val data: Flow<Preferences> = context.dataStore.data.catch { e ->
        if (e is IOException) emit(emptyPreferences()) else throw e
    }

    val favourites: Flow<List<Video>> = data.map { decodeVideos(it[FAVOURITES]) }

    val history: Flow<List<HistoryEntry>> =
        data.map { prefs -> decodeHistory(prefs[HISTORY]).sortedByDescending { it.openedAt } }

    val settings: Flow<AppSettings> = data.map {
        AppSettings(accentIndex = it[ACCENT] ?: 0, darkTheme = it[DARK] ?: true)
    }

    suspend fun toggleFavourite(video: Video) {
        context.dataStore.edit { prefs ->
            val current = decodeVideos(prefs[FAVOURITES])
            val next = if (current.any { it.url == video.url }) {
                current.filterNot { it.url == video.url }
            } else {
                listOf(video) + current
            }
            prefs[FAVOURITES] = json.encodeToString(videoList, next)
        }
    }

    suspend fun removeFavourite(video: Video) {
        context.dataStore.edit { prefs ->
            val next = decodeVideos(prefs[FAVOURITES]).filterNot { it.url == video.url }
            prefs[FAVOURITES] = json.encodeToString(videoList, next)
        }
    }

    suspend fun clearFavourites() {
        context.dataStore.edit { it.remove(FAVOURITES) }
    }

    suspend fun addHistory(video: Video) {
        context.dataStore.edit { prefs ->
            val current = decodeHistory(prefs[HISTORY]).filterNot { it.video.url == video.url }
            val next = (listOf(HistoryEntry(video, System.currentTimeMillis())) + current).take(MAX_HISTORY)
            prefs[HISTORY] = json.encodeToString(historyList, next)
        }
    }

    suspend fun clearHistory() {
        context.dataStore.edit { it.remove(HISTORY) }
    }

    suspend fun setAccent(index: Int) {
        context.dataStore.edit { it[ACCENT] = index }
    }

    suspend fun setDarkTheme(dark: Boolean) {
        context.dataStore.edit { it[DARK] = dark }
    }

    private fun decodeVideos(raw: String?): List<Video> =
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString(videoList, raw) }.getOrDefault(emptyList())

    private fun decodeHistory(raw: String?): List<HistoryEntry> =
        if (raw.isNullOrBlank()) emptyList()
        else runCatching { json.decodeFromString(historyList, raw) }.getOrDefault(emptyList())

    companion object {
        private const val MAX_HISTORY = 500
        private val FAVOURITES = stringPreferencesKey("favourites")
        private val HISTORY = stringPreferencesKey("history")
        private val ACCENT = intPreferencesKey("accent_index")
        private val DARK = booleanPreferencesKey("dark_theme")
    }
}
