package com.example.polka.data.repository

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.preferencesDataStore
import com.example.polka.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.settingsDataStore by preferencesDataStore(name = "settings")

/** Спринт 3: настройки интерфейса в DataStore (файл «settings» — рядом с «pantry» и «stats»). */
class SettingsRepositoryImpl(private val context: Context) : SettingsRepository {

    private val largeTextKey = booleanPreferencesKey("large_text")

    override val largeText: Flow<Boolean> =
        context.settingsDataStore.data.map { it[largeTextKey] ?: false }

    override suspend fun setLargeText(enabled: Boolean) {
        context.settingsDataStore.edit { it[largeTextKey] = enabled }
    }
}

