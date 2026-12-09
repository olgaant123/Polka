package com.example.polka.domain.usecase

import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.MatchedRecipe
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.normalizeName

/**
 * Ядро спринта 1: подбор рецептов по набору «что есть дома».
 *
 * Правило подбора (US 1.1, 2.1, 2.2):
 *  1. в выдачу попадают рецепты, у которых есть хотя бы одно совпадение с кладовой;
 *  2. сортировка — по числу недостающих ингредиентов: сначала те, где
 *     «почти всё есть», в конце — где совпал один продукт из многих;
 *  3. недостающие ингредиенты передаются в UI, чтобы показать «не хватает: …».
 */
class MatchRecipes {

    operator fun invoke(recipes: List<Recipe>, pantry: Set<String>, maxMinutes: Int? = null): List<MatchedRecipe> {
        val have = pantry.map(::normalizeName).toSet()
        if (have.isEmpty()) return emptyList()

        return recipes
            .asSequence()
            .filter { maxMinutes == null || it.minutes <= maxMinutes }
            .mapNotNull { recipe ->
                val present = recipe.ingredients.filter { it.ingredient.name in have }
                if (present.isEmpty()) return@mapNotNull null
                val missing = recipe.ingredients
                    .filter { it.ingredient.name !in have }
                    .map { it.ingredient }
                MatchedRecipe(recipe, missing, present.size)
            }
            .sortedBy { it.missingCount }
            .toList()
    }
}

