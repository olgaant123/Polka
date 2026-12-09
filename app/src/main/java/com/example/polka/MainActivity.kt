package com.example.polka

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.polka.core.ui.theme.PolkaTheme
import com.example.polka.feature.recipes.ResultsScreen
import com.example.polka.feature.search.PickScreen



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
}

@Composable
private fun PolkaNavRoot() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = Routes.PICK,
        modifier = Modifier.fillMaxSize().statusBarsPadding(),
    ) {
        composable(Routes.PICK) {
            PickScreen(onResults = { navController.navigate(Routes.RESULTS) })
        }
        composable(Routes.RESULTS) {
            ResultsScreen(onBack = { navController.popBackStack() })
        }
    }
}

