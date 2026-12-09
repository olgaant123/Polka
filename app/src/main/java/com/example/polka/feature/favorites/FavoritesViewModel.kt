package com.example.polka.feature.favorites

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.Recipe
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class FavoritesUiState(
    val recipes: List<Recipe> = emptyList(),
)

/** Экран «Избранное» (US 4.1): список сохранённых рецептов. */
class FavoritesViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val favoritesRepository = container.favoritesRepository

    val uiState: StateFlow<FavoritesUiState> =
        favoritesRepository.favoriteRecipes
            .map { FavoritesUiState(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), FavoritesUiState())

    fun onRemove(recipeId: Long) {
        viewModelScope.launch { favoritesRepository.removeFavorite(recipeId) }
    }
}

