package com.example.polka.data.repository

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.polka.data.local.DataOwner
import com.example.polka.data.local.OwnerProvider
import com.example.polka.domain.model.Stats
import com.example.polka.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

private val Context.statsDataStore by preferencesDataStore(name = "stats")

/**
 * Счётчики статистики в DataStore (US 5.1; данные по разделам владельца).
 *
 * Раньше счётчики были одни на всё устройство. Теперь у каждого раздела
 * («guest» и каждого аккаунта) свои ключи: "found|<владелец>" и
 * "cooked|<владелец>". Гость и вошедший пользователь не видят счётчики
 * друг друга; при входе/выходе экран статистики переключается сам.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class StatsRepositoryImpl(
    private val context: Context,
    private val ownerProvider: OwnerProvider,
) : StatsRepository {

    private fun foundKey(ownerId: String) = intPreferencesKey("found|$ownerId")
    private fun cookedKey(ownerId: String) = intPreferencesKey("cooked|$ownerId")

    // Ключи формата спринтов 2–3 (одни счётчики на устройство) — для миграции.
    private val legacyFoundKey = intPreferencesKey("found_recipes")
    private val legacyCookedKey = intPreferencesKey("cooked_recipes")

    override val stats: Flow<Stats> = ownerProvider.owner.flatMapLatest { ownerId ->
        context.statsDataStore.data.map { prefs ->
            Stats(
                foundRecipes = prefs[foundKey(ownerId)] ?: 0,
                cookedRecipes = prefs[cookedKey(ownerId)] ?: 0,
            )
        }
    }

    override suspend fun setFound(count: Int) {
        val key = foundKey(ownerProvider.current())
        context.statsDataStore.edit { it[key] = count }
    }

    override suspend fun incrementCooked() {
        val key = cookedKey(ownerProvider.current())
        context.statsDataStore.edit { it[key] = (it[key] ?: 0) + 1 }
    }

    /**
     * Полная замена счётчиков раздела данными из облака (вход в аккаунт).
     * Гостевые счётчики остаются на месте и вернутся после выхода.
     */
    suspend fun replaceForOwner(ownerId: String, stats: Stats) {
        context.statsDataStore.edit {
            it[foundKey(ownerId)] = stats.foundRecipes
            it[cookedKey(ownerId)] = stats.cookedRecipes
        }
    }

    /**
     * Один раз при старте: старые общие счётчики устройства (спринты 2–3)
     * переходят в гостевой раздел, чтобы гость не «обнулился» после
     * обновления. Вызывается из PolkaApp в скоупе приложения.
     */
    suspend fun migrateLegacy() {
        context.statsDataStore.edit { prefs ->
            val legacyFound = prefs[legacyFoundKey]
            val legacyCooked = prefs[legacyCookedKey]
            if (legacyFound != null || legacyCooked != null) {
                val guestHasOwn = prefs[foundKey(DataOwner.GUEST)] != null ||
                    prefs[cookedKey(DataOwner.GUEST)] != null
                if (!guestHasOwn) {
                    prefs[foundKey(DataOwner.GUEST)] = legacyFound ?: 0
                    prefs[cookedKey(DataOwner.GUEST)] = legacyCooked ?: 0
                }
                prefs.remove(legacyFoundKey)
                prefs.remove(legacyCookedKey)
            }
        }
    }
}
