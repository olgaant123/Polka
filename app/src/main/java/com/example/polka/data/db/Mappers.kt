package com.example.polka.data.db

import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.RecipeIngredient

/** Перевод связки Room «рецепт — ингредиенты — шаги» в доменную модель. */
internal fun RecipeWithIngredients.toDomain(): Recipe = Recipe(
    id = recipe.id,
    name = recipe.name,
    imageUrl = recipe.imageUrl,
    minutes = recipe.minutes,
    servings = recipe.servings,
    ingredients = items.map { item ->
        RecipeIngredient(
            ingredient = Ingredient(item.ingredient.id, item.ingredient.name),
            amount = item.link.amount,
            isEssential = item.link.isEssential,
        )
    },
    steps = steps.sortedBy { it.stepNumber }.map { it.text },
)

