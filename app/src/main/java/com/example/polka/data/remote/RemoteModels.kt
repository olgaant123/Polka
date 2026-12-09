package com.example.polka.data.remote

import kotlinx.serialization.Serializable

/**
 * Спринт 3: строки облачных таблиц Supabase (листинг 2 руководства
 * по настройке). @Serializable — kotlinx-serialization.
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

