package com.example.polka.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.polka.domain.model.normalizeName
import com.example.polka.domain.repository.PantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.pantryDataStore by preferencesDataStore(name = "pantry")

/** Хранилище набора «что есть дома» (US 1.1). */
class PantryRepositoryImpl(private val context: Context) : PantryRepository {

    private val key = stringSetPreferencesKey("items")

    override val pantry: Flow<Set<String>> =
        context.pantryDataStore.data.map { prefs -> prefs[key] ?: emptySet() }

    override suspend fun add(name: String) {
        context.pantryDataStore.edit { prefs ->
            prefs[key] = (prefs[key] ?: emptySet()) + normalizeName(name)
        }
    }

    override suspend fun remove(name: String) {
        context.pantryDataStore.edit { prefs ->
            prefs[key] = (prefs[key] ?: emptySet()) - normalizeName(name)
        }
    }

    override suspend fun clear() {
        context.pantryDataStore.edit { it[key] = emptySet() }
    }
}

