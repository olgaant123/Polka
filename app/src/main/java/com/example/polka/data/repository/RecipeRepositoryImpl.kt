package com.example.polka.data.repository

import android.content.Context
import com.example.polka.data.db.IngredientEntity
import com.example.polka.data.db.RecipeDao
import com.example.polka.data.db.RecipeEntity
import com.example.polka.data.db.RecipeIngredientEntity
import com.example.polka.data.db.RecipeStepEntity
import com.example.polka.data.db.toDomain
import com.example.polka.data.seed.RecipeSeedLoader
import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.normalizeName
import com.example.polka.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RecipeRepositoryImpl(
    context: Context,
    private val dao: RecipeDao,
) : RecipeRepository {

    private val assets = context.assets

    override val recipes: Flow<List<Recipe>> =
        dao.observeAllWithIngredients().map { list -> list.map { it.toDomain() } }

    override fun observeRecipe(id: Long): Flow<Recipe?> =
        dao.observeRecipeById(id).map { it?.toDomain() }

    override suspend fun searchIngredients(query: String): List<Ingredient> =
        dao.searchIngredients(normalizeName(query)).map { Ingredient(it.id, it.name) }

    /** Первый запуск: recipes.json из assets → Room (повторно не выполняется). */
    override suspend fun ensureSeeded() {
        if (dao.countRecipes() > 0) return
        val seed = RecipeSeedLoader.parse(assets)

        val ingredientIds = HashMap<String, Long>() // имя → id (справочник общий)
        val links = mutableListOf<RecipeIngredientEntity>()
        val steps = mutableListOf<RecipeStepEntity>()

        val recipeEntities = seed.recipes.map { r ->
            RecipeEntity(r.id, r.name, r.imageUrl, r.minutes, r.servings)
        }
        dao.insertRecipes(recipeEntities)

        seed.recipes.forEach { r ->
            r.ingredients.forEach { ing ->
                val key = normalizeName(ing.name)
                val id = ingredientIds.getOrPut(key) {
                    dao.insertIngredient(IngredientEntity(name = key))
                }
                links += RecipeIngredientEntity(r.id, id, ing.amount, ing.essential)
            }
            r.steps.forEachIndexed { index, text ->
                steps += RecipeStepEntity(r.id, index + 1, text)
            }
        }
        dao.insertRecipeIngredients(links)
        dao.insertSteps(steps)
    }
}

