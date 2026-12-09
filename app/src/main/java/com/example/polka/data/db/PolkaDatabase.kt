package com.example.polka.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        RecipeStepEntity::class,
        FavoriteEntity::class,
        ShoppingItemEntity::class,
    ],
    version = 2, // спринт 2: + steps, favorites, shopping_items
    exportSchema = false,
)
abstract class PolkaDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun shoppingDao(): ShoppingDao
}

