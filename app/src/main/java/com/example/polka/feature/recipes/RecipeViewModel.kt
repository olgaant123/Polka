package com.example.polka.feature.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.Recipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class RecipeUiState(
    val recipe: Recipe? = null,
    val pantry: Set<String> = emptySet(),
    val isFavorite: Boolean = false,
    /** Уже добавили недостающие продукты в список покупок на этом экране. */
    val addedToShopping: Boolean = false,
    /** «Приготовлено» уже учтено в статистике на этом экране. */
    val cooked: Boolean = false,
) {
    val presentCount: Int
        get() = recipe?.ingredients?.count { it.ingredient.name in pantry } ?: 0

    val totalCount: Int get() = recipe?.ingredients?.size ?: 0
}

/**
 * Карточка рецепта (US 3.1): ингредиенты со статусами «есть дома» / «купить»,
 * шаги приготовления, избранное, кнопки «Приготовлено» и «В список покупок».
 */
class RecipeViewModel(
    app: Application,
    savedStateHandle: SavedStateHandle,
) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val recipeId: Long = savedStateHandle["id"] ?: 0L

    private val addedToShopping = MutableStateFlow(false)
    private val cooked = MutableStateFlow(false)

    val uiState: StateFlow<RecipeUiState> = combine(
        container.recipeRepository.observeRecipe(recipeId),
        container.pantryRepository.pantry,
        container.favoritesRepository.isFavorite(recipeId),
        addedToShopping,
        cooked,
    ) { recipe, pantry, favorite, added, cookedFlag ->
        RecipeUiState(
            recipe = recipe,
            pantry = pantry.map { it.trim().lowercase().replace("ё", "е") }.toSet(),
            isFavorite = favorite,
            addedToShopping = added,
            cooked = cookedFlag,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RecipeUiState())

    fun onToggleFavorite() {
        viewModelScope.launch {
            if (uiState.value.isFavorite) {
                container.favoritesRepository.removeFavorite(recipeId)
            } else {
                container.favoritesRepository.addFavorite(recipeId)
            }
        }
    }

    fun onAddMissingToShopping() {
        val recipe = uiState.value.recipe ?: return
        viewModelScope.launch {
            val missing = container.addMissingToShoppingList(recipe, uiState.value.pantry)
            container.shoppingRepository.add(missing)
            addedToShopping.value = true
        }
    }

    fun onCooked() {
        if (cooked.value) return
        viewModelScope.launch {
            container.statsRepository.incrementCooked()
            cooked.value = true
        }
    }
}

