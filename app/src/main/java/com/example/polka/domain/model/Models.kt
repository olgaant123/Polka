package com.example.polka.domain.model

/** Нормализация имени продукта: нижний регистр, без краевых пробелов, «ё» → «е». */
fun normalizeName(raw: String): String =
    raw.trim().lowercase().replace("ё", "е")

data class Ingredient(val id: Long, val name: String) // name — нормализованное

data class RecipeIngredient(
    val ingredient: Ingredient,
    val amount: String,
    val isEssential: Boolean,
)

data class Recipe(
    val id: Long,
    val name: String,
    val imageUrl: String?,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<RecipeIngredient>,
    /** Шаги приготовления — порядок совпадает с порядком в базе (нумерация с 1). */
    val steps: List<String> = emptyList(),
)

/** Рецепт, попавший в выдачу подбора. */
data class MatchedRecipe(
    val recipe: Recipe,
    val missing: List<Ingredient>,
    val presentCount: Int,
) {
    val missingCount: Int get() = missing.size
}

/** Позиция списка покупок (US 4.2). */
data class ShoppingItem(
    val id: Long,
    val name: String,     // нормализованное
    val amount: String,
    val isChecked: Boolean,
)

/** Счётчики статистики (US 5.1). */
data class Stats(
    val foundRecipes: Int = 0,
    val cookedRecipes: Int = 0,
)

/** Аккаунт вошедшего пользователя (спринт 3, US 6.1); null = гостевой режим. */
data class Account(
    val id: String,        // UUID пользователя Supabase
    val email: String,
    val displayName: String,
)

