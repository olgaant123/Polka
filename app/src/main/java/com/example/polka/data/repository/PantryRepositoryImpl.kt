package com.example.polka.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.polka.domain.model.PantryItem
import com.example.polka.domain.model.Units
import com.example.polka.domain.model.normalizeName
import com.example.polka.domain.repository.PantryRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable
import kotlinx.serialization.builtins.ListSerializer
import kotlinx.serialization.json.Json

private val Context.pantryDataStore by preferencesDataStore(name = "pantry")

/** Запись кладовой в DataStore (то же хранилище, что в спринтах 1–3). */
@Serializable
private data class PantryEntry(
    val name: String,
    val amount: String = "",
    val unit: String = Units.default,
)

/**
 * Кладовая «что есть дома» с количеством и единицей (обновление после спринта 3).
 *
 * Хранение — JSON-строка в том же файле DataStore «pantry»: список записей
 * [имя, количество, единица]. Старый формат (набор имён в ключе «items»)
 * мигрирует один раз при старте приложения: записи становятся продуктами
 * без количества, ничего у пользователя не теряется.
 *
 * Имя — ключ уникальности: повторный ввод того же продукта обновляет
 * его количество и единицу.
 */
class PantryRepositoryImpl(private val context: Context) : PantryRepository {

    private val jsonKey = stringPreferencesKey("items_json")
    private val legacyKey = stringSetPreferencesKey("items") // формат спринтов 1–3

    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(PantryEntry.serializer())

    override val pantry: Flow<List<PantryItem>> =
        context.pantryDataStore.data.map { prefs ->
            prefs[jsonKey]
                ?.let { raw ->
                    runCatching { json.decodeFromString(listSerializer, raw) }
                        .getOrDefault(emptyList())
                }
                .orEmpty()
                .map { PantryItem(it.name, it.amount, it.unit) }
                .sortedBy { it.name }
        }

    override suspend fun add(name: String, amount: String, unit: String) {
        val clean = normalizeName(name)
        if (clean.isEmpty()) return
        context.pantryDataStore.edit { prefs ->
            val entries = readEntries(prefs).filterNot { it.name == clean }
            prefs[jsonKey] = json.encodeToString(
                listSerializer,
                entries + PantryEntry(clean, amount.trim(), unit),
            )
        }
    }

    override suspend fun update(name: String, amount: String, unit: String) {
        val clean = normalizeName(name)
        context.pantryDataStore.edit { prefs ->
            val entries = readEntries(prefs).map {
                if (it.name == clean) PantryEntry(clean, amount.trim(), unit) else it
            }
            prefs[jsonKey] = json.encodeToString(listSerializer, entries)
        }
    }

    override suspend fun remove(name: String) {
        val clean = normalizeName(name)
        context.pantryDataStore.edit { prefs ->
            prefs[jsonKey] = json.encodeToString(
                listSerializer,
                readEntries(prefs).filterNot { it.name == clean },
            )
        }
    }

    override suspend fun clear() {
        context.pantryDataStore.edit { it[jsonKey] = "[]" }
    }

    /**
     * Один раз при старте приложения переносит старую кладовую (имена без
     * количества) в новый формат и удаляет старый ключ. Вызывается
     * из PolkaApp в скоупе приложения.
     */
    override suspend fun migrateLegacy() {
        context.pantryDataStore.edit { prefs ->
            val legacy = prefs[legacyKey]
            if (legacy != null) {
                val current = prefs[jsonKey]
                    ?.let { raw -> runCatching { json.decodeFromString(listSerializer, raw) }.getOrNull() }
                if (current == null || current.isEmpty()) {
                    // старые продукты переносятся без количества
                    val migrated = legacy
                        .filter { it.isNotBlank() }
                        .map { PantryEntry(normalizeName(it)) }
                    if (migrated.isNotEmpty()) {
                        prefs[jsonKey] = json.encodeToString(listSerializer, migrated)
                    }
                }
                prefs.remove(legacyKey)
            }
        }
    }

    private fun readEntries(prefs: androidx.datastore.preferences.core.Preferences): List<PantryEntry> =
        prefs[jsonKey]
            ?.let { raw -> runCatching { json.decodeFromString(listSerializer, raw) }.getOrDefault(emptyList()) }
            .orEmpty()
}
