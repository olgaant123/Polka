package com.example.polka.data.db

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "recipes")
data class RecipeEntity(
    @PrimaryKey val id: Long,
    val name: String,
    val imageUrl: String?,
    val minutes: Int,
    val servings: Int,
)

@Entity(tableName = "ingredients")
data class IngredientEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String, // нормализованное имя («помидор»)
)

@Entity(
    tableName = "recipe_ingredients",
    primaryKeys = ["recipeId", "ingredientId"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
        ForeignKey(
            entity = IngredientEntity::class,
            parentColumns = ["id"],
            childColumns = ["ingredientId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["ingredientId"]),
    ],
)
data class RecipeIngredientEntity(
    val recipeId: Long,
    val ingredientId: Long,
    val amount: String,
    val isEssential: Boolean,
)

/** Шаги приготовления (спринт 2, US 3.1). */
@Entity(
    tableName = "steps",
    primaryKeys = ["recipeId", "stepNumber"],
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
    indices = [
        Index(value = ["recipeId"]),
    ],
)
data class RecipeStepEntity(
    val recipeId: Long,
    val stepNumber: Int,
    val text: String,
)

/** Избранное (спринт 2, US 4.1). */
@Entity(
    tableName = "favorites",
    foreignKeys = [
        ForeignKey(
            entity = RecipeEntity::class,
            parentColumns = ["id"],
            childColumns = ["recipeId"],
            onDelete = ForeignKey.CASCADE,
        ),
    ],
)
data class FavoriteEntity(
    @PrimaryKey val recipeId: Long,
    val addedAt: Long = System.currentTimeMillis(),
)

/** Позиция списка покупок (спринт 2, US 4.2). */
@Entity(
    tableName = "shopping_items",
    indices = [
        Index(value = ["name"], unique = true), // дубликаты по имени игнорируются при вставке
    ],
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,        // нормализованное
    val amount: String,
    val isChecked: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
)

