package com.example.myapplication.data.favorites

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "favorites")

class FavoritesStore(private val context: Context) {
    private val KEY = stringSetPreferencesKey("favorite_movie_ids")

    val favoriteIds: Flow<Set<Int>> =
        context.dataStore.data.map { prefs ->
            prefs[KEY].orEmpty().mapNotNull { it.toIntOrNull() }.toSet()
        }

    suspend fun toggle(movieId: Int) {
        context.dataStore.edit { prefs ->
            val current = prefs[KEY].orEmpty().toMutableSet()
            val idStr = movieId.toString()
            if (current.contains(idStr)) current.remove(idStr) else current.add(idStr)
            prefs[KEY] = current
        }
    }
}