package com.example.polka

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.polka.data.SupabaseClient
import com.example.polka.data.remote.SupabaseUserData
import com.example.polka.data.repository.AccountRepositoryImpl
import com.example.polka.data.repository.FavoritesRepositoryImpl
import com.example.polka.data.repository.PantryRepositoryImpl
import com.example.polka.data.repository.RecipeRepositoryImpl
import com.example.polka.data.repository.SettingsRepositoryImpl
import com.example.polka.data.repository.ShoppingRepositoryImpl
import com.example.polka.data.repository.StatsRepositoryImpl
import com.example.polka.data.repository.SyncedFavoritesRepository
import com.example.polka.data.repository.SyncedShoppingRepository
import com.example.polka.data.sync.SyncCoordinator
import com.example.polka.domain.repository.AccountRepository
import com.example.polka.domain.repository.FavoritesRepository
import com.example.polka.domain.repository.PantryRepository
import com.example.polka.domain.repository.RecipeRepository
import com.example.polka.domain.repository.SettingsRepository
import com.example.polka.domain.repository.ShoppingRepository
import com.example.polka.domain.repository.StatsRepository
import com.example.polka.domain.usecase.AddMissingToShoppingList
import com.example.polka.domain.usecase.MatchRecipes
import io.github.jan.supabase.auth.*
import io.github.jan.supabase.postgrest.*
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import com.example.polka.data.db.PolkaDatabase


/**
 * Ручной контейнер зависимостей (без Hilt — по плану). Все зависимости —
 * одиночки на время жизни приложения.
 *
 * Спринт 3 добавил Supabase: аккаунт (auth-kt), настройки и обёртки
 * синхронизации избранного/покупок над локальными репозиториями.
 * Схема Room не изменилась (версия 2 остаётся) — миграций нет.
 */
class AppContainer(context: Context) {

    /** Скоуп приложения для фоновых задач (синхронизация с облаком). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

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

    val statsRepository: StatsRepository =
        StatsRepositoryImpl(context.applicationContext)

    // ----- Спринт 3: аккаунт и настройки -----

    private val remoteData = SupabaseUserData(SupabaseClient.client.postgrest)

    val accountRepository: AccountRepository =
        AccountRepositoryImpl(SupabaseClient.client.auth, remoteData)

    val settingsRepository: SettingsRepository =
        SettingsRepositoryImpl(context.applicationContext)

    // ----- Спринт 3: локальные репозитории под обёртками синхронизации -----

    private val localFavorites: FavoritesRepository =
        FavoritesRepositoryImpl(database.recipeDao())

    private val localShopping: ShoppingRepository =
        ShoppingRepositoryImpl(database.shoppingDao())

    /** Избранное: Room — источник истины, Supabase — зеркало. */
    val favoritesRepository: FavoritesRepository =
        SyncedFavoritesRepository(localFavorites, remoteData, accountRepository)

    /** Покупки: Room — источник истины, Supabase — зеркало. */
    val shoppingRepository: ShoppingRepository =
        SyncedShoppingRepository(localShopping, remoteData, accountRepository)

    val matchRecipes = MatchRecipes()

    val addMissingToShoppingList = AddMissingToShoppingList()

    /** Вход/восстановление сессии → слияние избранного и покупок с облаком. */
    val syncCoordinator = SyncCoordinator(
        scope = applicationScope,
        account = accountRepository.account,
        favorites = favoritesRepository as SyncedFavoritesRepository,
        shopping = shoppingRepository as SyncedShoppingRepository,
    )
}

class PolkaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}

