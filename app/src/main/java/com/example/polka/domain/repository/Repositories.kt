package com.example.polka.domain.repository

import com.example.polka.domain.model.Account
import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.PantryItem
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

/**
 * Контракт «что есть дома» (реализация — DataStore).
 * Обновление после спринта 3: продукты хранятся с количеством и единицей.
 */
interface PantryRepository {

    /** Кладовая: имя + количество + единица; отсортировано по имени. */
    val pantry: Flow<List<PantryItem>>

    /** Добавить продукт; при совпадении имени количество обновляется. */
    suspend fun add(name: String, amount: String, unit: String)

    /** Изменить количество/единицу у уже добавленного продукта. */
    suspend fun update(name: String, amount: String, unit: String)

    suspend fun remove(name: String)

    suspend fun clear()

    /** Разовая миграция старой кладовой (только имена) — из спринтов 1–3. */
    suspend fun migrateLegacy()
}

/**
 * Контракт избранного (US 4.1; обновление «данные по аккаунтам»:
 * у каждого владельца — гостя и аккаунта — свой список, при входе
 * локальный раздел замещается облачным).
 */
interface FavoritesRepository {

    /** Избранные рецепты текущего владельца, сначала новые. */
    val favoriteRecipes: Flow<List<Recipe>>

    /** Активна ли закладка у конкретного рецепта для текущего владельца. */
    fun isFavorite(id: Long): Flow<Boolean>

    suspend fun addFavorite(id: Long)

    suspend fun removeFavorite(id: Long)
}

/**
 * Контракт списка покупок (US 4.2; обновление «данные по аккаунтам»:
 * свой список у каждого владельца, при входе локальный раздел
 * замещается облачным).
 */
interface ShoppingRepository {

    /** Позиции текущего владельца в порядке добавления. */
    val items: Flow<List<ShoppingItem>>

    /** Добавить позиции; дубликаты по имени игнорируются (количество не затирается). */
    suspend fun add(items: List<ShoppingItem>)

    suspend fun setChecked(id: Long, checked: Boolean)

    /** Очистить список текущего владельца. */
    suspend fun clear()
}

/**
 * Контракт счётчиков статистики (US 5.1; обновление «данные по аккаунтам»:
 * счётчики у каждого владельца свои, у аккаунта — ещё и облачная копия
 * в таблице user_stats; при входе локальные замещаются облачными).
 */
interface StatsRepository {
    val stats: Flow<Stats>

    /** Зафиксировать размер последней выдачи подбора. */
    suspend fun setFound(count: Int)

    /** «Приготовлено» в карточке рецепта: +1. */
    suspend fun incrementCooked()
}

/**
 * Контракт аккаунта (спринт 3, US 6.1–6.3): вход и регистрация по email
 * через Supabase Auth, гостевой режим — просто отсутствие аккаунта.
 */
interface AccountRepository {

    /** Текущий аккаунт или null (гость); обновляется при входе/выходе/старте приложения. */
    val account: Flow<Account?>

    suspend fun signIn(email: String, password: String): Result<Unit>

    suspend fun signUp(email: String, password: String, displayName: String): Result<Unit>

    suspend fun signOut()

    /** UUID вошедшего пользователя или null (гость) — нужен слою синхронизации. */
    suspend fun currentUserId(): String?
}

/** Контракт настроек интерфейса (спринт 3, укрупнение шрифтов для 55+). */
interface SettingsRepository {

    /** Включён ли крупный шрифт. */
    val largeText: Flow<Boolean>

    suspend fun setLargeText(enabled: Boolean)
}
