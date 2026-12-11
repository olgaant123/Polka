package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.Stats
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.StatsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Статистика «данные по аккаунтам»: локальные счётчики раздела владельца —
 * то, что видно на экране статистики; облако хранит счётчики аккаунта
 * (таблица user_stats) и переживает переустановку приложения.
 *
 * Пока пользователь вошёл: каждый пересчёт (выдача подбора, «приготовлено»)
 * пишется в его локальный раздел и сразу выгружается абсолютными значениями
 * в облако; сеть недоступна — просто останемся локальными, при входе
 * облако всё равно заместит локальный раздел.
 *
 * При входе в аккаунт (syncNow) — ЗАМЕЩЕНИЕ: счётчики аккаунта становятся
 * облачными. Гостевые счётчики не переносятся в аккаунт, не пропадают
 * и вернутся после выхода. У нового аккаунта в облаке нулей ещё нет —
 * раздел начнётся с нулей.
 */
class SyncedStatsRepository(
    private val local: StatsRepositoryImpl,       // локальный слой с разделами
    private val remote: SupabaseUserData,
    private val accountRepository: AccountRepository,
) : StatsRepository {

    override val stats: Flow<Stats> get() = local.stats

    override suspend fun setFound(count: Int) {
        local.setFound(count)
        pushCurrent()
    }

    override suspend fun incrementCooked() {
        local.incrementCooked()
        pushCurrent()
    }

    /** Вызывается SyncCoordinator при входе/восстановлении сессии. */
    suspend fun syncNow(userId: String) {
        runCatching {
            val cloud = remote.fetchStats(userId)
            local.replaceForOwner(userId, cloud)
        }
    }

    /**
     * Выгрузка текущих счётчиков раздела в облако (абсолютные значения,
     * upsert — строка user_stats просто перезаписывается).
     */
    private suspend fun pushCurrent() {
        val uid = accountRepository.currentUserId() ?: return // гость — только локально
        val current = local.stats.first()
        runCatching {
            remote.pushStats(uid, current.foundRecipes, current.cookedRecipes)
        }
    }
}
