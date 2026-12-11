package com.example.polka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaTheme
import com.example.polka.feature.auth.LoginScreen
import com.example.polka.feature.auth.RegistrationScreen
import com.example.polka.feature.favorites.FavoritesScreen
import com.example.polka.feature.profile.ProfileScreen
import com.example.polka.feature.recipes.RecipeScreen
import com.example.polka.feature.recipes.ResultsScreen
import com.example.polka.feature.search.PickScreen
import com.example.polka.feature.settings.SettingsViewModel
import com.example.polka.feature.shopping.ShoppingListScreen
import com.example.polka.feature.stats.StatisticsScreen
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut


/**
 * Спринт 3: корневая навигация — 5 вкладок нижнего бара из макета плюс
 * маршруты выдачи, карточки рецепта `recipe/{id}`, входа `login` и
 * регистрации `register` (экраны авторизации — без нижнего бара).
 *
 * Тема строится с учётом настройки «Крупный шрифт» (55+): значение
 * читается до отрисовки любого экрана. Ярлыки нижнего бара растут
 * щадяще (1.1x), чтобы длинные слова вроде «Статистика» влезали в строку.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val settings: SettingsViewModel = viewModel()
            val largeText by settings.largeText.collectAsState()
            PolkaTheme(largeText = largeText) {
                PolkaNavRoot(largeText = largeText)
            }
        }
    }
}

private object Routes {
    const val GATE = "gate"      // стартовая развилка
    const val PICK = "pick"
    const val RESULTS = "results"
    const val RECIPE = "recipe/{id}"
    const val FAVORITES = "favorites"
    const val SHOPPING = "shopping"
    const val STATS = "stats"
    const val PROFILE = "profile"
    const val LOGIN = "login"
    const val REGISTER = "register"

    fun recipe(id: Long) = "recipe/$id"
}

/** Вкладки нижней навигации — как в макете (PolkaBottomBar). */
private data class Tab(
    val route: String,
    val label: String,
    val icon: androidx.compose.ui.graphics.vector.ImageVector,
)

private val tabs = listOf(
    Tab(Routes.PICK, "Подбор", Icons.Default.Restaurant),
    Tab(Routes.FAVORITES, "Избранное", Icons.Default.Bookmark),
    Tab(Routes.SHOPPING, "Покупки", Icons.Default.ShoppingCart),
    Tab(Routes.STATS, "Статистика", Icons.Default.BarChart),
    Tab(Routes.PROFILE, "Профиль", Icons.Default.Person),
)

@Composable
private fun PolkaNavRoot(largeText: Boolean) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route } ||
            currentRoute == Routes.RESULTS ||
            currentRoute == Routes.RECIPE


    Scaffold(
        containerColor = PolkaColors.canvas,
        bottomBar = {
            if (showBottomBar) {
                PolkaBottomBar(
                    selected = currentRoute,
                    largeText = largeText,
                    onSelect = { navController.navigateToTab(it) },
                )
            }
        },
    ) { padding ->

        NavHost(
            navController = navController,
            startDestination = Routes.PICK,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            enterTransition = { fadeIn(tween(120)) },
            exitTransition = { fadeOut(tween(90)) },
            popEnterTransition = { fadeIn(tween(120)) },
            popExitTransition = { fadeOut(tween(90)) },
        ) {
            composable(Routes.PICK) {
                PickScreen(onResults = { navController.navigate(Routes.RESULTS) })
            }
            composable(Routes.RESULTS) {
                ResultsScreen(
                    onBack = { navController.popBackStack() },
                    onRecipe = { id -> navController.navigate(Routes.recipe(id)) },
                )
            }
            composable(
                route = Routes.RECIPE,
                arguments = listOf(navArgument("id") { type = NavType.LongType }),
            ) {
                RecipeScreen(onBack = { navController.popBackStack() })
            }
            composable(Routes.FAVORITES) {
                FavoritesScreen(onRecipe = { id -> navController.navigate(Routes.recipe(id)) })
            }
            composable(Routes.SHOPPING) {
                ShoppingListScreen()
            }
            composable(Routes.STATS) {
                StatisticsScreen()
            }
            composable(Routes.PROFILE) {
                ProfileScreen(onLogin = { navController.navigate(Routes.LOGIN) })
            }
            composable(Routes.LOGIN) {
                LoginScreen(
                    onRegister = {
                        navController.navigate(Routes.REGISTER) {
                            popUpTo(Routes.LOGIN) { inclusive = true }
                        }
                    },
                    onDone = { navController.popBackStack(Routes.PROFILE, inclusive = false) },
                    onGuest = { navController.popBackStack() },
                )
            }
            composable(Routes.REGISTER) {
                RegistrationScreen(
                    onLogin = {
                        navController.navigate(Routes.LOGIN) {
                            popUpTo(Routes.REGISTER) { inclusive = true }
                        }
                    },
                    onDone = { navController.popBackStack(Routes.PROFILE, inclusive = false) },
                )
            }
        }
    }
}

/** Переход между вкладками: один экземпляр, сохранение состояния списка. */
private fun NavHostController.navigateToTab(route: String) {
    navigate(route) {
        popUpTo(Routes.PICK) { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
}

@Composable
private fun PolkaBottomBar(
    selected: String?,
    largeText: Boolean,
    onSelect: (String) -> Unit,
) {
    // Щадящий масштаб только для ярлыков панели: при крупном шрифте
    // ярлык растёт на 1.1 вместо общего коэффициента темы, поэтому
    // «Статистика» влезает в одну строку без переноса и обрезания.
    val barScale = if (largeText) 1.2f else 1f
    val labelStyle = MaterialTheme.typography.labelSmall.copy(
        fontSize = 11.sp * barScale, // 11.sp — базовый labelSmall в Material 3
    )
    NavigationBar(
        containerColor = PolkaColors.white,
        tonalElevation = 0.dp,
    ) {
        tabs.forEach { tab ->
            val active = selected == tab.route
            NavigationBarItem(
                selected = active,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = {
                    Text(tab.label, style = labelStyle, maxLines = 1)
                },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PolkaColors.darkGreen,
                    selectedTextColor = PolkaColors.darkGreen,
                    indicatorColor = PolkaColors.mint,
                    unselectedIconColor = PolkaColors.text,
                    unselectedTextColor = PolkaColors.text,
                ),
            )
        }
    }
}
