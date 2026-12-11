package com.example.polka

import android.app.Application
import android.content.Context
import androidx.room.Room
import com.example.polka.data.SupabaseClient
import com.example.polka.data.local.OwnerProvider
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
import com.example.polka.data.repository.SyncedStatsRepository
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
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import com.example.polka.data.db.PolkaDatabase
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.auth.auth


/**
 * Ручной контейнер зависимостей (без Hilt — по плану). Все зависимости —
 * одиночки на время жизни приложения.
 *
 * Обновление «данные по аккаунтам»: избранное, покупки и статистика
 * живут в разделах владельца («guest» / UUID аккаунта). OwnerProvider —
 * единая точка, определяющая активный раздел; обёртки Synced* держат
 * разделы аккаунта зеркальными в Supabase и замещают локальные данные
 * облачными при входе.
 */
class AppContainer(context: Context) {

    /** Скоуп приложения для фоновых задач (синхронизация с облаком). */
    val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: PolkaDatabase = Room.databaseBuilder(
        context.applicationContext,
        PolkaDatabase::class.java,
        "polka.db",
    )
        // Обновление подняло версию схемы до 3: favorites и shopping_items
        // получили колонку ownerId (разделы данных). До релиза MVP миграции
        // не пишем: база пересоздаётся и наполняется из assets/recipes.json;
        // статистика и кладовая (DataStore) переживают пересоздание,
        // их старые форматы переносит разовая миграция в PolkaApp.onCreate.
        .fallbackToDestructiveMigration()
        .build()

    val recipeRepository: RecipeRepository =
        RecipeRepositoryImpl(context.applicationContext, database.recipeDao(), SupabaseClient.client)


    val pantryRepository: PantryRepository =
        PantryRepositoryImpl(context.applicationContext)

    // ----- Спринт 3: аккаунт и настройки -----

    private val remoteData = SupabaseUserData(SupabaseClient.client.postgrest)

    val accountRepository: AccountRepository =
        AccountRepositoryImpl(SupabaseClient.client.auth, remoteData)

    val settingsRepository: SettingsRepository =
        SettingsRepositoryImpl(context.applicationContext)

    // ----- Обновление «данные по аккаунтам»: владелец активного раздела -----

    /** «guest» или UUID вошедшего — переключает все разделовые данные. */
    val ownerProvider = OwnerProvider(accountRepository)

    // ----- Локальные репозитории с разделами по владельцу -----

    /** Внутренний слой статистики: миграция старых ключей — из PolkaApp. */
    internal val localStats: StatsRepositoryImpl =
        StatsRepositoryImpl(context.applicationContext, ownerProvider)

    private val localFavorites: FavoritesRepositoryImpl =
        FavoritesRepositoryImpl(database.recipeDao(), ownerProvider)

    private val localShopping: ShoppingRepositoryImpl =
        ShoppingRepositoryImpl(database.shoppingDao(), ownerProvider)

    // ----- Обёртки: разделы аккаунта зеркалятся в Supabase -----

    /** Избранное: локальный раздел + облачное зеркало аккаунта. */
    val favoritesRepository: FavoritesRepository =
        SyncedFavoritesRepository(localFavorites, remoteData, accountRepository)

    /** Покупки: локальный раздел + облачное зеркало аккаунта. */
    val shoppingRepository: ShoppingRepository =
        SyncedShoppingRepository(localShopping, remoteData, accountRepository)

    /** Статистика: счётчики раздела + облачная копия аккаунта (user_stats). */
    val statsRepository: StatsRepository =
        SyncedStatsRepository(localStats, remoteData, accountRepository)

    val matchRecipes = MatchRecipes()

    val addMissingToShoppingList = AddMissingToShoppingList()

    /** Вход/восстановление сессии → облачные данные аккаунта замещают локальные. */
    val syncCoordinator = SyncCoordinator(
        scope = applicationScope,
        account = accountRepository.account,
        favorites = favoritesRepository as SyncedFavoritesRepository,
        shopping = shoppingRepository as SyncedShoppingRepository,
        stats = statsRepository as SyncedStatsRepository,
    )
}

class PolkaApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        // Разовые миграции при первом запуске после обновления:
        // 1) старая кладовая (имена без количества) — в новый формат;
        // 2) общие счётчики статистики — в гостевой раздел.
        container.applicationScope.launch {
            container.pantryRepository.migrateLegacy()
            container.localStats.migrateLegacy()
        }
    }
}
