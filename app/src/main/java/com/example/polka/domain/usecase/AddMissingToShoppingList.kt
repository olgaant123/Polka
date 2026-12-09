package com.example.polka.domain.usecase

import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.ShoppingItem
import com.example.polka.domain.model.normalizeName

/**
 * Спринт 2, US 4.2: недостающие ингредиенты рецепта → список покупок.
 *
 * Берём продукты, которых нет в кладовой, вместе с количеством из рецепта;
 * сам список (уборку дубликатов, чекбоксы) ведёт ShoppingRepository.
 */
class AddMissingToShoppingList {

    operator fun invoke(recipe: Recipe, pantry: Set<String>): List<ShoppingItem> {
        val have = pantry.map(::normalizeName).toSet()
        return recipe.ingredients
            .filter { it.ingredient.name !in have }
            .map { item ->
                ShoppingItem(
                    id = 0, // id присвоит Room
                    name = item.ingredient.name,
                    amount = item.amount,
                    isChecked = false,
                )
            }
    }
}

