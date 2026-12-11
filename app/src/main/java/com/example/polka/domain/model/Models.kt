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

/** Единицы измерения для ввода «сколько есть дома» (обновление после спринта 3). */
object Units {
    val all = listOf("шт", "г", "кг", "мл", "л")
    val default = "шт"
}

/**
 * Продукт кладовой с количеством и единицей: «яйцо · 3 шт».
 *
 * amount может быть пустым — пользователь не обязан указывать количество;
 * подбор рецептов по-прежнему идёт по имени, количество — справочная
 * информация (показывается в карточке рецепта как «у вас»).
 */
data class PantryItem(
    val name: String,     // нормализованное
    val amount: String,   // например «3» или «1,5»; пустое = не указано
    val unit: String,     // из Units.all
) {
    /** «яйцо · 3 шт» или просто «яйцо», если количество не указано. */
    val label: String
        get() = if (amount.isBlank()) name else "$name · $amount $unit"
}
