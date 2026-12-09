package com.example.polka.data.repository

import com.example.polka.data.db.FavoriteEntity
import com.example.polka.data.db.RecipeDao
import com.example.polka.data.db.toDomain
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.repository.FavoritesRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Избранное в Room (US 4.1). */
class FavoritesRepositoryImpl(
    private val dao: RecipeDao,
) : FavoritesRepository {

    override val favoriteRecipes: Flow<List<Recipe>> =
        dao.observeFavoriteRecipes().map { list -> list.map { it.toDomain() } }

    override fun isFavorite(id: Long): Flow<Boolean> = dao.observeIsFavorite(id)

    override suspend fun addFavorite(id: Long) {
        dao.addFavorite(FavoriteEntity(recipeId = id))
    }

    override suspend fun removeFavorite(id: Long) {
        dao.removeFavorite(id)
    }
}

