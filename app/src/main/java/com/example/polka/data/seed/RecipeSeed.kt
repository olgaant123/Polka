package com.example.polka.data.seed

import android.content.res.AssetManager
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json

/** Формат файла assets/recipes.json. */
@Serializable
data class RecipeSeedFile(val recipes: List<RecipeSeed>)

@Serializable
data class RecipeSeed(
    val id: Long,
    val name: String,
    val imageUrl: String? = null,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<IngredientSeed>,
    val steps: List<String> = emptyList(), // спринт 2, US 3.1
)

@Serializable
data class IngredientSeed(
    val name: String,
    val amount: String,
    val essential: Boolean = false,
)

object RecipeSeedLoader {

    private val json = Json { ignoreUnknownKeys = true }

    fun parse(assets: AssetManager): RecipeSeedFile =
        assets.open("recipes.json").bufferedReader().use { reader ->
            json.decodeFromString(RecipeSeedFile.serializer(), reader.readText())
        }
}


