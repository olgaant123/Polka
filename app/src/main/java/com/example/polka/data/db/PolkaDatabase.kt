package com.example.polka.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [
        RecipeEntity::class,
        IngredientEntity::class,
        RecipeIngredientEntity::class,
        SynonymEntity::class,
    ],
    version = 2,
    exportSchema = false,
)
abstract class PolkaDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
}
