package com.example.polka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTheme
import com.example.polka.core.ui.theme.PolkaTypography
import com.example.polka.feature.favorites.FavoritesScreen
import com.example.polka.feature.profile.ProfileStubScreen
import com.example.polka.feature.recipes.RecipeScreen
import com.example.polka.feature.recipes.ResultsScreen
import com.example.polka.feature.search.PickScreen
import com.example.polka.feature.shopping.ShoppingListScreen
import com.example.polka.feature.stats.StatisticsScreen

/**
 * Спринт 2: корневая навигация — 5 вкладок нижнего бара из макета
 * (Подбор, Избранное, Покупки, Статистика, Профиль) плюс маршруты
 * выдачи «Можно приготовить» и карточки рецепта `recipe/{id}`.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            PolkaTheme {
                PolkaNavRoot()
            }
        }
    }
}

private object Routes {
    const val PICK = "pick"
    const val RESULTS = "results"
    const val RECIPE = "recipe/{id}"
    const val FAVORITES = "favorites"
    const val SHOPPING = "shopping"
    const val STATS = "stats"
    const val PROFILE = "profile"

    fun recipe(id: Long) = "recipe/$id"
}

/** Вкладки нижней навигации — как в макете (PolkaBottomBar). */
private data class Tab(val route: String, val label: String, val icon: androidx.compose.ui.graphics.vector.ImageVector)

private val tabs = listOf(
    Tab(Routes.PICK, "Подбор", Icons.Default.Restaurant),
    Tab(Routes.FAVORITES, "Избранное", Icons.Default.Bookmark),
    Tab(Routes.SHOPPING, "Покупки", Icons.Default.ShoppingCart),
    Tab(Routes.STATS, "Статистика", Icons.Default.BarChart),
    Tab(Routes.PROFILE, "Профиль", Icons.Default.Person),
)

@Composable
private fun PolkaNavRoot() {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute in tabs.map { it.route }

    Scaffold(
        containerColor = PolkaColors.canvas,
        bottomBar = {
            if (showBottomBar) {
                PolkaBottomBar(
                    selected = currentRoute,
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
                ProfileStubScreen()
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
private fun PolkaBottomBar(selected: String?, onSelect: (String) -> Unit) {
    NavigationBar(
        modifier = Modifier.height(PolkaDimens.navHeight),
        containerColor = PolkaColors.white,
        tonalElevation = 0.dp,
    ) {
        tabs.forEach { tab ->
            val active = selected == tab.route
            NavigationBarItem(
                selected = active,
                onClick = { onSelect(tab.route) },
                icon = { Icon(tab.icon, contentDescription = null) },
                label = { Text(tab.label, style = PolkaTypography.labelSmall, maxLines = 1) },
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
