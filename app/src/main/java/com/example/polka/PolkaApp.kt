package com.example.polka

import android.app.Application
import android.content.Context
import android.util.Log
import androidx.room.Room
import com.example.polka.data.db.PolkaDatabase
import com.example.polka.data.repository.PantryRepositoryImpl
import com.example.polka.data.repository.RecipeRepositoryImpl
import com.example.polka.domain.repository.PantryRepository
import com.example.polka.domain.repository.RecipeRepository
import com.example.polka.domain.usecase.MatchRecipes
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** Ручной контейнер зависимостей (без Hilt — подключим позже, по плану). */
class AppContainer(context: Context) {
    val database: PolkaDatabase = Room.databaseBuilder(
        context.applicationContext,
        PolkaDatabase::class.java,
        "polka.db",
    ).build()

    val recipeRepository: RecipeRepository =
        RecipeRepositoryImpl(context.applicationContext, database.recipeDao())

    val pantryRepository: PantryRepository =
        PantryRepositoryImpl(context.applicationContext)

    val matchRecipes = MatchRecipes()
}

class PolkaApp : Application() {
    lateinit var container: AppContainer
        private set

    // Область, живущая столько же, сколько приложение
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        appScope.launch {
            runCatching { container.recipeRepository.ensureSeeded() }
                .onFailure { Log.e("PolkaApp", "Seeding failed", it) }
        }
    }
}
