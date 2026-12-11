package com.example.polka.data.remote

import kotlinx.serialization.Serializable

/**
 * Строки облачных таблиц Supabase (листинг 2 руководства по настройке
 * + таблица user_stats из обновления «данные по аккаунтам»).
 * @Serializable — kotlinx-serialization.
 *
 * Служебные колонки (created_at, updated_at) объявлены со значениями
 * по умолчанию: при вставке мы их не передаём, при чтении — принимаем.
 */
@Serializable
data class ProfileRow(
    val id: String? = null,
    val display_name: String,
    val created_at: String? = null,
)

@Serializable
data class FavoriteRow(
    val user_id: String? = null,
    val recipe_id: String,
    val created_at: String? = null,
)

@Serializable
data class ShoppingRow(
    val id: Long? = null,
    val user_id: String? = null,
    val name: String,
    val amount: String? = null,
    val checked: Boolean = false,
    val updated_at: String? = null,
)

/** Счётчики статистики аккаунта (таблица user_stats). */
@Serializable
data class UserStatsRow(
    val user_id: String? = null,
    val found_recipes: Int = 0,
    val cooked_recipes: Int = 0,
    val updated_at: String? = null,
)
