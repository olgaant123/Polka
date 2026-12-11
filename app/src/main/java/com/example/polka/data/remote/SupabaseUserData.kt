package com.example.polka.data.remote

import com.example.polka.domain.model.Stats
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.postgrest.*

/**
 * Спринт 3: все обращения к пользовательским таблицам Supabase
 * (profiles, favorites, shopping_items, user_stats — листинг 2 руководства).
 *
 * Функции — suspend, без своей обработки ошибок: вызывающие решают,
 * что критично (вход/регистрация — ошибка показывается на форме),
 * а что фоновое (синхронизация — ошибка тихо проглатывается).
 * Фильтр по user_id дублирует RLS-политики «только свои строки»
 * и одновременно задаёт user_id в вставляемых строках.
 */
class SupabaseUserData(private val postgrest: Postgrest) {

    // ----- Профиль (US 6.1) -----

    suspend fun fetchProfile(userId: String): String? =
        postgrest.from("profiles").select {
            filter { eq("id", userId) }
        }.decodeList<ProfileRow>().firstOrNull()?.display_name

    suspend fun upsertProfile(userId: String, displayName: String) {
        postgrest.from("profiles").upsert(ProfileRow(id = userId, display_name = displayName)) {
            onConflict = "id"
        }
    }


    // ----- Избранное (синхронизация US 6.3) -----

    suspend fun fetchFavorites(userId: String): List<String> =
        postgrest.from("favorites").select {
            filter { eq("user_id", userId) }
        }.decodeList<FavoriteRow>().map { it.recipe_id }

    suspend fun pushFavorite(userId: String, recipeId: Long) {
        postgrest.from("favorites").upsert(
            FavoriteRow(user_id = userId, recipe_id = recipeId.toString()),
        ) {
            onConflict = "user_id,recipe_id"
        }
    }


    suspend fun pushFavorites(userId: String, recipeIds: Collection<Long>) {
        // по одной строке: дубликаты поглощаются onConflict по первичному ключу
        recipeIds.forEach { pushFavorite(userId, it) }
    }

    suspend fun deleteFavorite(userId: String, recipeId: Long) {
        postgrest.from("favorites").delete {
            filter {
                eq("user_id", userId)
                eq("recipe_id", recipeId.toString())
            }
        }
    }

    // ----- Список покупок (синхронизация US 6.3) -----

    suspend fun fetchShopping(userId: String): List<ShoppingRow> =
        postgrest.from("shopping_items").select {
            filter { eq("user_id", userId) }
        }.decodeList<ShoppingRow>()

    suspend fun insertShoppingItem(userId: String, name: String, amount: String, checked: Boolean) {
        postgrest.from("shopping_items").insert(
            ShoppingRow(
                user_id = userId,
                name = name,
                amount = amount.ifBlank { null },
                checked = checked,
            )
        )
    }

    suspend fun updateShoppingChecked(userId: String, name: String, checked: Boolean) {
        postgrest.from("shopping_items").update({
            set("checked", checked)
        }) {
            filter {
                eq("user_id", userId)
                eq("name", name)
            }
        }
    }

    suspend fun clearShopping(userId: String) {
        postgrest.from("shopping_items").delete {
            filter { eq("user_id", userId) }
        }
    }

    // ----- Статистика (новая таблица user_stats, SQL в supabase/user_stats.sql) -----

    /** Счётчики аккаунта; у нового пользователя строки ещё нет — нули. */
    suspend fun fetchStats(userId: String): Stats =
        postgrest.from("user_stats").select {
            filter { eq("user_id", userId) }
        }.decodeList<UserStatsRow>().firstOrNull()?.let {
            Stats(foundRecipes = it.found_recipes, cookedRecipes = it.cooked_recipes)
        } ?: Stats()

    /** Полная перезапись счётчиков аккаунта (абсолютные значения, не дельты). */
    suspend fun pushStats(userId: String, found: Int, cooked: Int) {
        postgrest.from("user_stats").upsert(
            UserStatsRow(
                user_id = userId,
                found_recipes = found,
                cooked_recipes = cooked,
            )
        ) {
            onConflict = "user_id"
        }
    }
}
