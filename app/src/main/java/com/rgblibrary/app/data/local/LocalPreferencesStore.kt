package com.rgblibrary.app.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rgblibrary.app.data.mock.SeedUserContent
import com.rgblibrary.app.domain.model.*
import kotlinx.coroutines.flow.first
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

private val Context.rgbDataStore: DataStore<Preferences> by preferencesDataStore(name = "rgb_library_store")

class LocalPreferencesStore(private val context: Context) {
    private val json = Json { ignoreUnknownKeys = true; encodeDefaults = true }

    private object Keys {
        val PREFS = stringPreferencesKey("preferences_v1")
        val FAVORITES = stringPreferencesKey("favorites_v1")
        val SHELVES = stringPreferencesKey("shelves_v1")
        val PROGRESS = stringPreferencesKey("progress_v1")
        val BOOKMARKS = stringPreferencesKey("bookmarks_v1")
        val NOTES = stringPreferencesKey("notes_v1")
        val REVIEWS = stringPreferencesKey("reviews_v1")
        val HELPFUL = stringPreferencesKey("helpful_reviews_v1")
        val SEARCH_HISTORY = stringPreferencesKey("search_history_v1")
        val ENTITLEMENT = stringPreferencesKey("entitlement_v1")
    }

    suspend fun loadPreferences(): AppPreferences = readJson(Keys.PREFS) ?: AppPreferences()
    suspend fun savePreferences(prefs: AppPreferences) = writeJson(Keys.PREFS, prefs)

    suspend fun loadFavorites(): List<String> = readJson(Keys.FAVORITES) ?: SeedUserContent.defaultFavorites
    suspend fun saveFavorites(ids: List<String>) = writeJson(Keys.FAVORITES, ids)

    suspend fun loadShelves(): List<Shelf> = readJson(Keys.SHELVES) ?: SeedUserContent.defaultShelves
    suspend fun saveShelves(shelves: List<Shelf>) = writeJson(Keys.SHELVES, shelves)

    suspend fun loadProgress(): List<Progress> = readJson(Keys.PROGRESS) ?: SeedUserContent.defaultProgress
    suspend fun saveProgress(list: List<Progress>) = writeJson(Keys.PROGRESS, list)

    suspend fun loadBookmarks(): List<Bookmark> = readJson(Keys.BOOKMARKS) ?: SeedUserContent.defaultBookmarks
    suspend fun saveBookmarks(list: List<Bookmark>) = writeJson(Keys.BOOKMARKS, list)

    suspend fun loadNotes(): List<Note> = readJson(Keys.NOTES) ?: SeedUserContent.defaultNotes
    suspend fun saveNotes(list: List<Note>) = writeJson(Keys.NOTES, list)

    suspend fun loadReviews(): List<Review> = readJson(Keys.REVIEWS) ?: SeedUserContent.defaultReviews
    suspend fun saveReviews(list: List<Review>) = writeJson(Keys.REVIEWS, list)

    suspend fun loadHelpfulIds(): List<String> = readJson(Keys.HELPFUL) ?: emptyList()
    suspend fun saveHelpfulIds(ids: List<String>) = writeJson(Keys.HELPFUL, ids)

    suspend fun loadSearchHistory(): List<String> = readJson(Keys.SEARCH_HISTORY) ?: emptyList()
    suspend fun saveSearchHistory(list: List<String>) = writeJson(Keys.SEARCH_HISTORY, list)

    suspend fun loadEntitlement(): Entitlement = readJson(Keys.ENTITLEMENT) ?: SeedUserContent.defaultEntitlement
    suspend fun saveEntitlement(ent: Entitlement) = writeJson(Keys.ENTITLEMENT, ent)

    suspend fun resetAll() {
        context.rgbDataStore.edit { it.clear() }
    }

    private suspend inline fun <reified T> readJson(key: Preferences.Key<String>): T? {
        val raw = context.rgbDataStore.data.first()[key] ?: return null
        return runCatching { json.decodeFromString<T>(raw) }.getOrNull()
    }

    private suspend inline fun <reified T> writeJson(key: Preferences.Key<String>, value: T) {
        val encoded = json.encodeToString(value)
        context.rgbDataStore.edit { it[key] = encoded }
    }
}
