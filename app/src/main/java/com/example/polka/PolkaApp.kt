package com.example.polka

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.polka.data.db.PolkaDatabase
import com.example.polka.data.repository.FavoritesRepositoryImpl
import com.example.polka.data.repository.PantryRepositoryImpl
import com.example.polka.data.repository.RecipeRepositoryImpl
import com.example.polka.data.repository.ShoppingRepositoryImpl
import com.example.polka.data.repository.StatsRepositoryImpl
import com.example.polka.domain.repository.FavoritesRepository
import com.example.polka.domain.repository.PantryRepository
import com.example.polka.domain.repository.RecipeRepository
import com.example.polka.domain.repository.ShoppingRepository
import com.example.polka.domain.repository.StatsRepository
import com.example.polka.domain.usecase.AddMissingToShoppingList
import com.example.polka.domain.usecase.MatchRecipes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/**
 * Ручной контейнер зависимостей (без Hilt — подключим позже, по плану).
 * Все зависимости — одиночки на время жизни приложения.
 */
class AppContainer(context: Context) {
    val database: PolkaDatabase = Room.databaseBuilder(
        context.applicationContext,
        PolkaDatabase::class.java,
        "polka.db",
    )
        // Спринт 2 поднял версию схемы до 2 (+ steps, favorites, shopping_items).
        // До релиза MVP миграции не пишем: база пересоздаётся и заново
        // наполняется из assets/recipes.json, кладовая и статистика (DataStore)
        // переживают пересоздание без потерь.
        .fallbackToDestructiveMigration()
        .build()

    val recipeRepository: RecipeRepository =
        RecipeRepositoryImpl(context.applicationContext, database.recipeDao())

    val pantryRepository: PantryRepository =
        PantryRepositoryImpl(context.applicationContext)

    val favoritesRepository: FavoritesRepository =
        FavoritesRepositoryImpl(database.recipeDao())

    val shoppingRepository: ShoppingRepository =
        ShoppingRepositoryImpl(database.shoppingDao())

    val statsRepository: StatsRepository =
        StatsRepositoryImpl(context.applicationContext)

    val matchRecipes = MatchRecipes()

    val addMissingToShoppingList = AddMissingToShoppingList()
}

class PolkaApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            runCatching { container.recipeRepository.ensureSeeded() }
                .onFailure { Log.e("PolkaApp", "Seeding failed", it) }
        }
    }
}
