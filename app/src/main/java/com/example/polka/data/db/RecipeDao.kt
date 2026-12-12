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

/** Рецепт с ингредиентами и шагами, как он нужен домену. */
data class RecipeWithIngredients(
    @Embedded val recipe: RecipeEntity,
    @Relation(entity = RecipeIngredientEntity::class, parentColumn = "id", entityColumn = "recipeId")
    val items: List<RecipeIngredientWithIngredient>,
    @Relation(parentColumn = "id", entityColumn = "recipeId")
    val steps: List<RecipeStepEntity>,
)

@Dao
interface RecipeDao {

    // ---------- рецепты ----------


    @Transaction
    @Query("SELECT * FROM recipes ORDER BY minutes ASC, name COLLATE NOCASE")
    fun observeAllWithIngredients(): Flow<List<RecipeWithIngredients>>

    @Transaction
    @Query("SELECT * FROM recipes WHERE id = :id")
    fun observeRecipeById(id: Long): Flow<RecipeWithIngredients?>

    @Query("SELECT * FROM ingredients WHERE name LIKE '%' || :query || '%' ORDER BY name LIMIT 8")
    suspend fun searchIngredients(query: String): List<IngredientEntity>

    @Query("SELECT COUNT(*) FROM recipes")
    suspend fun countRecipes(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipes(recipes: List<RecipeEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIngredient(ingredient: IngredientEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecipeIngredients(links: List<RecipeIngredientEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSteps(steps: List<RecipeStepEntity>)

    // ---------- полная замена справочника при синхронизации ----------

    @Query("DELETE FROM recipe_ingredients")
    suspend fun clearRecipeIngredients()

    @Query("DELETE FROM steps")
    suspend fun clearSteps()

    @Query("DELETE FROM ingredients")
    suspend fun clearIngredients()

    @Query("DELETE FROM recipes")
    suspend fun clearRecipes()

    // ---------- избранное (US 4.1; разделы по владельцу) ----------

    @Transaction
    @Query(
        "SELECT r.* FROM recipes r " +
            "INNER JOIN favorites f ON f.recipeId = r.id AND f.ownerId = :ownerId " +
            "ORDER BY f.addedAt DESC"
    )
    fun observeFavoriteRecipes(ownerId: String): Flow<List<RecipeWithIngredients>>

    @Query("SELECT EXISTS(SELECT 1 FROM favorites WHERE recipeId = :id AND ownerId = :ownerId)")
    fun observeIsFavorite(id: Long, ownerId: String): Flow<Boolean>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun addFavorite(favorite: FavoriteEntity)

    @Query("DELETE FROM favorites WHERE recipeId = :id AND ownerId = :ownerId")
    suspend fun removeFavorite(id: Long, ownerId: String)

    /** Очистка одного раздела (вход: облако замещает локальные данные аккаунта). */
    @Query("DELETE FROM favorites WHERE ownerId = :ownerId")
    suspend fun clearFavorites(ownerId: String)

    /** Массовая вставка раздела после очистки при входе в аккаунт. */
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertFavorites(favorites: List<FavoriteEntity>)
}
