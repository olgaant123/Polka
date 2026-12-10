package com.example.polka.domain.repository

import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.model.Stats
import kotlinx.coroutines.flow.Flow

/** Контракт источников данных рецептов (реализация — Room + assets/recipes.json). */
interface RecipeRepository {

    /** Поток всех рецептов с ингредиентами — база для подбора. */
    val recipes: Flow<List<Recipe>>

    /** Поток одного рецепта по id (карточка рецепта, US 3.1); null, пока данных нет. */
    fun observeRecipe(id: Long): Flow<Recipe?>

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

/** Контракт избранного (US 4.1, реализация — Room). */
interface FavoritesRepository {

    /** Избранные рецепты, сначала новые. */
    val favoriteRecipes: Flow<List<Recipe>>

    /** Активна ли закладка у конкретного рецепта. */
    fun isFavorite(id: Long): Flow<Boolean>

    suspend fun addFavorite(id: Long)

    suspend fun removeFavorite(id: Long)
}

/** Контракт списка покупок (US 4.2, реализация — Room). */
interface ShoppingRepository {

    /** Позиции в порядке добавления. */
    val items: Flow<List<ShoppingItem>>

    /** Добавить позиции; дубликаты по имени игнорируются (количество не затирается). */
    suspend fun add(items: List<ShoppingItem>)

    suspend fun setChecked(id: Long, checked: Boolean)

    /** Очистить список полностью. */
    suspend fun clear()
}

/** Контракт счётчиков статистики (US 5.1, реализация — DataStore). */
interface StatsRepository {
    val stats: Flow<Stats>

    /** Зафиксировать размер последней выдачи подбора. */
    suspend fun setFound(count: Int)

    /** «Приготовлено» в карточке рецепта: +1. */
    suspend fun incrementCooked()
}
