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
)

/** Рецепт, попавший в выдачу подбора. */
data class MatchedRecipe(
    val recipe: Recipe,
    val missing: List<Ingredient>,
    val presentCount: Int,
) {
    val missingCount: Int get() = missing.size
}
