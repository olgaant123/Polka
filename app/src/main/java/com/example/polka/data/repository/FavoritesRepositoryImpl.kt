package com.example.polka.data.repository

import com.example.polka.data.db.FavoriteEntity
import com.example.polka.data.db.RecipeDao
import com.example.polka.data.db.toDomain
import com.example.polka.data.local.OwnerProvider
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map

/**
 * Избранное в Room (US 4.1; данные по разделам владельца).
 *
 * Все чтения и записи ограничены текущим разделом: гость видит и меняет
 * только гостевые строки, вошедший пользователь — только свои. При смене
 * владельца (вход/выход) поток favoriteRecipes пересчитывается сам —
 * список на экране меняется без перезапуска экрана.
 */
@OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
class FavoritesRepositoryImpl(
    private val dao: RecipeDao,
    private val ownerProvider: OwnerProvider,
) : FavoritesRepository {

    override val favoriteRecipes: Flow<List<Recipe>> =
        ownerProvider.owner.flatMapLatest { ownerId ->
            dao.observeFavoriteRecipes(ownerId).map { list -> list.map { it.toDomain() } }
        }

    override fun isFavorite(id: Long): Flow<Boolean> =
        ownerProvider.owner.flatMapLatest { ownerId ->
            dao.observeIsFavorite(id, ownerId)
        }

    override suspend fun addFavorite(id: Long) {
        dao.addFavorite(FavoriteEntity(ownerId = ownerProvider.current(), recipeId = id))
    }

    override suspend fun removeFavorite(id: Long) {
        dao.removeFavorite(id, ownerProvider.current())
    }

    /**
     * Полная замена раздела владельца (вызывается при входе в аккаунт):
     * старые строки раздела удаляются, вставляются пришедшие из облака.
     * Разделы других владельцев, включая гостевой, не затрагиваются.
     */
    suspend fun replaceForOwner(ownerId: String, recipeIds: List<Long>) {
        dao.clearFavorites(ownerId)
        dao.insertFavorites(recipeIds.map { FavoriteEntity(ownerId = ownerId, recipeId = it) })
    }
}
