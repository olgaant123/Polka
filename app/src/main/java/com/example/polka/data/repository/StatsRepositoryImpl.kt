package com.example.polka.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.polka.domain.model.Stats
import com.example.polka.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.statsDataStore by preferencesDataStore(name = "stats")

/** Счётчики статистики в DataStore (US 5.1). */
class StatsRepositoryImpl(private val context: Context) : StatsRepository {

    private val foundKey = intPreferencesKey("found_recipes")
    private val cookedKey = intPreferencesKey("cooked_recipes")

    override val stats: Flow<Stats> = context.statsDataStore.data.map { prefs ->
        Stats(
            foundRecipes = prefs[foundKey] ?: 0,
            cookedRecipes = prefs[cookedKey] ?: 0,
        )
    }

    override suspend fun setFound(count: Int) {
        context.statsDataStore.edit { it[foundKey] = count }
    }

    override suspend fun incrementCooked() {
        context.statsDataStore.edit { it[cookedKey] = (it[cookedKey] ?: 0) + 1 }
    }
}

