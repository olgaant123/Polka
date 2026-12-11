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
    // Обновление «данные по аккаунтам»: favorites и shopping_items получили
    // колонку ownerId (разделы «гость»/аккаунт). Схема изменилась — версия 3.
    // До релиза MVP миграции не пишем (как и в спринте 2): база пересоздаётся
    // и наполняется из assets/recipes.json; пользовательские данные живущего
    // приложения перенесёт миграция DataStore (см. StatsRepositoryImpl.migrateLegacy
    // и PantryRepositoryImpl.migrateLegacy).
    version = 3,
    exportSchema = false,
)
abstract class PolkaDatabase : RoomDatabase() {
    abstract fun recipeDao(): RecipeDao
    abstract fun shoppingDao(): ShoppingDao
}
