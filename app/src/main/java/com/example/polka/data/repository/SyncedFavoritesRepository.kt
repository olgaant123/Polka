package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow

/**
 * Избранное: локальный раздел — то, что видно на устройстве; облако —
 * копия раздела аккаунта (обновление «данные по аккаунтам»).
 *
 * Пока пользователь вошёл: запись идёт в его локальный раздел (UI
 * обновляется мгновенно, работает без сети) и зеркалится в Supabase;
 * неудача сети тихо игнорируется — при следующем входе облако всё равно
 * восторжествует только в части облачных данных.
 *
 * При входе в аккаунт (syncNow) действует ЗАМЕЩЕНИЕ, а не слияние:
 * локальный раздел аккаунта становится точной копией облачного списка.
 * Накопленное гостём в облако не попадает — у каждого владельца свои
 * данные. Гостевой раздел не стирается: после выхода из аккаунта
 * приложение вернётся к нему.
 */
class SyncedFavoritesRepository(
    private val local: FavoritesRepositoryImpl,   // локальный слой с разделами
    private val remote: SupabaseUserData,
    private val accountRepository: AccountRepository,
) : FavoritesRepository {

    override val favoriteRecipes: Flow<List<Recipe>> get() = local.favoriteRecipes

    override fun isFavorite(id: Long): Flow<Boolean> = local.isFavorite(id)

    override suspend fun addFavorite(id: Long) {
        local.addFavorite(id)
        val uid = accountRepository.currentUserId() ?: return // гость — только локально
        runCatching { remote.pushFavorite(uid, id) }
    }

    override suspend fun removeFavorite(id: Long) {
        local.removeFavorite(id)
        val uid = accountRepository.currentUserId() ?: return
        runCatching { remote.deleteFavorite(uid, id) }
    }

    /** Вызывается SyncCoordinator при входе/восстановлении сессии. */
    suspend fun syncNow(userId: String) {
        runCatching {
            val remoteIds = remote.fetchFavorites(userId).mapNotNull { it.toLongOrNull() }
            local.replaceForOwner(userId, remoteIds)
        }
    }
}
