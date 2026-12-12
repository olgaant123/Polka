package com.example.polka.data.repository

import android.content.Context
import android.util.Log
import com.example.polka.data.db.IngredientEntity
import com.example.polka.data.db.RecipeDao
import com.example.polka.data.db.RecipeEntity
import com.example.polka.data.db.RecipeIngredientEntity
import com.example.polka.data.db.RecipeStepEntity
import com.example.polka.data.db.toDomain
import com.example.polka.data.remote.IngredientDto
import com.example.polka.data.remote.RecipeDto
import com.example.polka.data.seed.RecipeSeedLoader
import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.normalizeName
import com.example.polka.domain.repository.RecipeRepository
import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.postgrest.from
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import org.json.JSONObject
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock


class RecipeRepositoryImpl(
    context: Context,
    private val dao: RecipeDao,
    private val supabase: SupabaseClient,
) : RecipeRepository {

    private val syncMutex = Mutex()

    private val assets = context.assets

    /** Словарь синонимов: разговорное название → каноническое из справочника. */
    private val synonyms: Map<String, String> = loadSynonyms()

    private fun loadSynonyms(): Map<String, String> = try {
        val json = assets.open("synonyms.json").bufferedReader().use { it.readText() }
        val array = JSONObject(json).getJSONArray("synonyms")
        (0 until array.length()).associate {
            val entry = array.getJSONObject(it)
            entry.getString("synonym") to entry.getString("canonical")
        }
    } catch (e: Exception) {
        emptyMap() // файл не найден или битый — поиск работает без синонимов
    }

    override val recipes: Flow<List<Recipe>> =
        dao.observeAllWithIngredients().map { list -> list.map { it.toDomain() } }

    override fun observeRecipe(id: Long): Flow<Recipe?> =
        dao.observeRecipeById(id).map { it?.toDomain() }

    override suspend fun searchIngredients(query: String): List<Ingredient> {
        val q = normalizeName(query)
        val variants = buildList {
            add(q)                                        // как набрал пользователь
            synonyms[q]?.let { add(it) }                  // точное попадание в синоним
            if (q.length >= 3) {
                synonyms.entries
                    .filter { it.key.startsWith(q) }      // «карт» → «картошка» → «картофель»
                    .forEach { add(it.value) }
            }
        }.distinct()
        return variants
            .flatMap { dao.searchIngredients(it) }
            .distinctBy { it.id }
            .sortedBy { it.name }
            .take(8)
            .map { Ingredient(it.id, it.name) }
    }

    /**
     * Синхронизация справочника при запуске: Supabase — источник истины,
     * локальный recipes.json — запасной вариант, если облако недоступно
     * и база ещё пуста (первый запуск без сети).
     */
    override suspend fun ensureSeeded() = syncMutex.withLock {
        val remote: List<RecipeDto>? = try {
            supabase.from("recipes").select().decodeList<RecipeDto>()
        } catch (e: Exception) {
            Log.e("Sync", "Supabase недоступен", e)
            null
        }

        if (!remote.isNullOrEmpty()) {
            Log.d("Sync", "Получено рецептов: ${remote.size}, первый: ${remote.first().name}")
            insertAll(remote)
            return
        }

        // Облако недоступно — сеем из assets только если база пустая
        if (dao.countRecipes() == 0) {
            Log.d("Sync", "Сеем рецепты из assets/recipes.json")
            insertAll(seedFromAssets())
        }
    }

    /** Разбор локального recipes.json в тот же формат DTO, что приходит из облака. */
    private fun seedFromAssets(): List<RecipeDto> =
        RecipeSeedLoader.parse(assets).recipes.map { r ->
            RecipeDto(
                id = r.id,
                name = r.name,
                imageUrl = r.imageUrl,
                minutes = r.minutes,
                servings = r.servings,
                ingredients = r.ingredients.map { ing ->
                    IngredientDto(
                        name = ing.name,
                        amount = ing.amount,
                        essential = ing.essential
                    )
                },
                steps = r.steps,
            )
        }

    /** Запись списка рецептов в Room: рецепты, справочник ингредиентов, связки и шаги. */
    /** Полная замена локального справочника данными из источника. */
    private suspend fun insertAll(recipes: List<RecipeDto>) {
        if (recipes.isEmpty()) return

        dao.clearRecipeIngredients()
        dao.clearSteps()
        dao.clearIngredients()
        dao.clearRecipes()

        val ingredientIds = HashMap<String, Long>()
        val links = mutableListOf<RecipeIngredientEntity>()
        val steps = mutableListOf<RecipeStepEntity>()

        val recipeEntities = recipes.map { r ->
            RecipeEntity(r.id, r.name, r.imageUrl, r.minutes, r.servings)
        }
        dao.insertRecipes(recipeEntities)

        recipes.forEach { r ->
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
        Log.d("Sync", "Записано в Room: ${recipes.size} рецептов")
    }
}
