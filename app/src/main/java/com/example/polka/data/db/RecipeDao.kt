package com.example.polka.data.db

import androidx.room.Dao
import androidx.room.Embedded
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

/** Связка «строка рецепта — ингредиент» с атрибутами количества и значимости. */
data class RecipeIngredientWithIngredient(
    @Embedded val link: RecipeIngredientEntity,
    @Relation(parentColumn = "ingredientId", entityColumn = "id")
    val ingredient: IngredientEntity,
)

/** Рецепт со списком ингредиентов, как он нужен домену. */
data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(
        parentColumn = "id",
        entityColumn = "recipeId",
        entity = RecipeIngredientEntity::class
    )
    val items: List<RecipeIngredientWithIngredient>,
)

@Dao
interface RecipeDao {

    @Transaction
    @Query("SELECT * FROM recipes ORDER BY name")
    fun observeAllWithIngredients(): Flow<List<RecipeWithIngredients>>

    @Query(
        "SELECT DISTINCT i.* FROM ingredients i " +
                "LEFT JOIN synonyms s ON s.canonicalId = i.id " +
                "WHERE i.name LIKE '%' || :query || '%' " +
                "   OR s.synonym LIKE '%' || :query || '%' " +
                "ORDER BY i.name LIMIT 8",
    )
    suspend fun searchIngredients(query: String): List<IngredientEntity>


    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredients(links: List<RecipeIngredientEntity>)

    @Query("SELECT * FROM ingredients WHERE name = :name LIMIT 1")
    suspend fun findIngredientByName(name: String): IngredientEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSynonyms(synonyms: List<SynonymEntity>)

}
