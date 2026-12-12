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
import com.example.polka.data.local.OwnerProvider
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import com.example.polka.data.local.DataOwner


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
class PantryRepositoryImpl(
    private val context: Context,
    private val ownerProvider: OwnerProvider,
) : PantryRepository {

    // Ключ теперь свой у каждого владельца: «items_json_guest»,
    // «items_json_<UUID аккаунта>». Старый общий ключ мигрирует в гостевой.
    private fun jsonKeyFor(owner: String) = stringPreferencesKey("items_json_$owner")
    private val legacyKey = stringSetPreferencesKey("items") // формат спринтов 1–3
    private val sharedLegacyJsonKey = stringPreferencesKey("items_json") // общий ключ до разделения

    private val json = Json { ignoreUnknownKeys = true }
    private val listSerializer = ListSerializer(PantryEntry.serializer())

    @OptIn(ExperimentalCoroutinesApi::class)
    override val pantry: Flow<List<PantryItem>> =
        ownerProvider.owner.flatMapLatest { owner ->
            context.pantryDataStore.data.map { prefs ->
                readEntries(prefs, owner)
                    .map { PantryItem(it.name, it.amount, it.unit) }
                    .sortedBy { it.name }
            }
        }

    override suspend fun add(name: String, amount: String, unit: String) {
        val clean = normalizeName(name)
        if (clean.isEmpty()) return
        val owner = ownerProvider.current()
        context.pantryDataStore.edit { prefs ->
            val entries = readEntries(prefs, owner).filterNot { it.name == clean }
            prefs[jsonKeyFor(owner)] = json.encodeToString(
                listSerializer,
                entries + PantryEntry(clean, amount.trim(), unit),
            )
        }
    }

    override suspend fun update(name: String, amount: String, unit: String) {
        val clean = normalizeName(name)
        val owner = ownerProvider.current()
        context.pantryDataStore.edit { prefs ->
            val entries = readEntries(prefs, owner).map {
                if (it.name == clean) PantryEntry(clean, amount.trim(), unit) else it
            }
            prefs[jsonKeyFor(owner)] = json.encodeToString(listSerializer, entries)
        }
    }

    override suspend fun remove(name: String) {
        val clean = normalizeName(name)
        val owner = ownerProvider.current()
        context.pantryDataStore.edit { prefs ->
            prefs[jsonKeyFor(owner)] = json.encodeToString(
                listSerializer,
                readEntries(prefs, owner).filterNot { it.name == clean },
            )
        }
    }

    override suspend fun clear() {
        val owner = ownerProvider.current()
        context.pantryDataStore.edit { it[jsonKeyFor(owner)] = "[]" }
    }

    /**
     * Один раз при старте приложения: старая кладовая (имена без количества
     * и/или общий ключ до разделения по владельцам) переносится в гостевой
     * раздел. Вызывается из PolkaApp в скоупе приложения.
     */
    override suspend fun migrateLegacy() {
        context.pantryDataStore.edit { prefs ->
            val guestKey = jsonKeyFor(DataOwner.GUEST)

            // 1) Старейший формат: набор имён в ключе «items».
            val legacy = prefs[legacyKey]
            if (legacy != null) {
                val migrated = legacy
                    .filter { it.isNotBlank() }
                    .map { PantryEntry(normalizeName(it)) }
                val existing = readEntries(prefs, DataOwner.GUEST)
                if (migrated.isNotEmpty() && existing.isEmpty()) {
                    prefs[guestKey] = json.encodeToString(listSerializer, migrated)
                }
                prefs.remove(legacyKey)
            }

            // 2) Общий ключ «items_json» до введения разделов — в гостевой раздел.
            val shared = prefs[sharedLegacyJsonKey]
            if (shared != null) {
                val sharedEntries = runCatching {
                    json.decodeFromString(listSerializer, shared)
                }.getOrNull().orEmpty()
                val existing = readEntries(prefs, DataOwner.GUEST)
                if (sharedEntries.isNotEmpty() && existing.isEmpty()) {
                    prefs[guestKey] = json.encodeToString(listSerializer, sharedEntries)
                }
                prefs.remove(sharedLegacyJsonKey)
            }
        }
    }

    private fun readEntries(
        prefs: androidx.datastore.preferences.core.Preferences,
        owner: String,
    ): List<PantryEntry> =
        prefs[jsonKeyFor(owner)]
            ?.let { raw -> runCatching { json.decodeFromString(listSerializer, raw) }.getOrDefault(emptyList()) }
            .orEmpty()
}
