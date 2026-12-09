package com.example.polka.data.repository

import com.example.polka.data.db.SynonymEntity

import android.content.Context
import com.example.polka.data.db.IngredientEntity
import com.example.polka.data.db.RecipeDao
import com.example.polka.data.db.RecipeEntity
import com.example.polka.data.db.RecipeIngredientEntity
import com.example.polka.data.db.RecipeWithIngredients
import com.example.polka.data.seed.RecipeSeed
import com.example.polka.data.seed.SynonymSeed
import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.RecipeIngredient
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

    override suspend fun searchIngredients(query: String): List<Ingredient> =
        dao.searchIngredients(normalizeName(query)).map { Ingredient(it.id, it.name) }

    /** Первый запуск: recipes.json из assets → Room (повторно не выполняется). */
    override suspend fun ensureSeeded() {
        if (dao.countRecipes() > 0) return
        val seed = RecipeSeed.parse(assets)

        val ingredientIds = HashMap<String, Long>() // имя → id (справочник общий)
        val links = mutableListOf<RecipeIngredientEntity>()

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
        }
        dao.insertRecipeIngredients(links)
        // Синонимы: каждому ищем канонический id по уже собранной карте справочника
        val synonymEntities = SynonymSeed.parse(assets).synonyms.mapNotNull { entry ->
            val canonicalId = ingredientIds[normalizeName(entry.canonical)]
            canonicalId?.let { SynonymEntity(synonym = normalizeName(entry.synonym), canonicalId = it) }
        }
        dao.insertSynonyms(synonymEntities)

    }

    private fun RecipeWithIngredients.toDomain(): Recipe =
        Recipe(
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
        )
}
