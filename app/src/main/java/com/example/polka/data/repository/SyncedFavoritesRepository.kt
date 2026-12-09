package com.example.polka.data.repository

import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

/**
 * Спринт 3, US 6.3: избранное — локально Room, зеркально в Supabase.
 *
 * Принцип «локальная база — источник истины»: запись сначала в Room (UI
 * обновляется мгновенно и работает без сети), затем — попытка отправить
 * в облако; её неудача тихо игнорируется. При входе выполняется двустороннее
 * слияние (union): в облако уходит всё локальное, на устройство — то,
 * чего не было локально.
 */
class SyncedFavoritesRepository(
    private val local: FavoritesRepository,       // FavoritesRepositoryImpl из спринта 2
    private val remote: SupabaseUserData,
    private val accountRepository: AccountRepository,
) : FavoritesRepository {

    override val favoriteRecipes: Flow<List<Recipe>> get() = local.favoriteRecipes

    override fun isFavorite(id: Long): Flow<Boolean> = local.isFavorite(id)

    override suspend fun addFavorite(id: Long) {
        local.addFavorite(id)
        pushToCloud(id)
    }

    override suspend fun removeFavorite(id: Long) {
        local.removeFavorite(id)
        val uid = accountRepository.currentUserId() ?: return // гость — только локально
        runCatching { remote.deleteFavorite(uid, id) }
    }

    /** Вызывается SyncCoordinator при входе/восстановлении сессии. */
    suspend fun syncNow(userId: String) {
        runCatching {
            val remoteIds = remote.fetchFavorites(userId).mapNotNull { it.toLongOrNull() }.toSet()
            val localIds = local.favoriteRecipes.first().map { it.id }.toSet()

            // с облака на устройство: то, чего нет локально
            (remoteIds - localIds).forEach { local.addFavorite(it) }

            // с устройства в облако: всё локальное
            remote.pushFavorites(userId, localIds)
        }
    }

    private suspend fun pushToCloud(id: Long) {
        val uid = accountRepository.currentUserId() ?: return
        runCatching { remote.pushFavorite(uid, id) }
    }
}

