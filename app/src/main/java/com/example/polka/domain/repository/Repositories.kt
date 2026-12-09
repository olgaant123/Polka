package com.example.polka.domain.repository

import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import kotlinx.coroutines.flow.Flow

/** Контракт источников данных рецептов (реализация — Room + assets/recipes.json). */
interface RecipeRepository {

    /** Поток всех рецептов с ингредиентами — база для подбора. */
    val recipes: Flow<List<Recipe>>

    /** Подсказки по вводимому продукту (первые 8 совпадений). */
    suspend fun searchIngredients(query: String): List<Ingredient>

    /** Однократная загрузка стартовой базы рецептов при первом запуске. */
    suspend fun ensureSeeded()
}

/** Контракт «что есть дома» (реализация — DataStore). */
interface PantryRepository {
    val pantry: Flow<Set<String>>

    suspend fun add(name: String)
    suspend fun remove(name: String)
    suspend fun clear()
}
