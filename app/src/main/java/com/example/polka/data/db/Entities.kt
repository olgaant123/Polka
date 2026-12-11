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

/**
 * Избранное (US 4.1; данные по разделам владельца).
 *
 * ownerId — идентификатор раздела данных: «guest» для гостевого режима
 * или UUID аккаунта Supabase. Одна и та же таблица хранит избранное
 * гостя и каждого аккаунта, входившего на этом устройстве, — переключение
 * между разделами происходит по ownerId без потери чужих строк.
 */
@Entity(
    tableName = "favorites",
    primaryKeys = ["ownerId", "recipeId"],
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
    val ownerId: String,     // "guest" или UUID пользователя
    val recipeId: Long,
    val addedAt: Long = System.currentTimeMillis(),
)

/**
 * Позиция списка покупок (US 4.2; данные по разделам владельца).
 *
 * Уникальность имени теперь в пределах раздела: «молоко» может быть
 * и в списке гостя, и в списке аккаунта — это две разные строки.
 */
@Entity(
    tableName = "shopping_items",
    indices = [
        Index(value = ["ownerId", "name"], unique = true), // дубликаты игнорируются при вставке
    ],
)
data class ShoppingItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val ownerId: String,     // "guest" или UUID пользователя
    val name: String,        // нормализованное
    val amount: String,
    val isChecked: Boolean = false,
    val addedAt: Long = System.currentTimeMillis(),
)
