package com.example.polka.feature.recipes

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.MatchedRecipe
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ResultsUiState(
    val onlyFast: Boolean = false,
    val total: Int = 0,
    val recipes: List<MatchedRecipe> = emptyList(),
)

/**
 * Экран «Можно приготовить» (US 2.1, 2.2): выдача подбора
 * с фильтром «До 30 минут»; размер выдачи уходит в статистику (US 5.1).
 *
 * Обновление после спринта 3: кладовая хранит продукты с количеством,
 * но подбор по-прежнему идёт по именам — перед Use Case список
 * сворачивается в набор имён.
 */
class ResultsViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val recipeRepo = container.recipeRepository
    private val matchRecipes = container.matchRecipes
    private val statsRepository = container.statsRepository

    private val onlyFast = MutableStateFlow(false)

    init {
        // Первый запуск: распаковываем стартовую базу рецептов из assets в Room.
        viewModelScope.launch { recipeRepo.ensureSeeded() }
    }

    val uiState: StateFlow<ResultsUiState> = combine(
        recipeRepo.recipes,
        container.pantryRepository.pantry,
        onlyFast,
    ) { recipes, pantryList, fast ->
        val pantryNames = pantryList.map { it.name }.toSet()
        val all = matchRecipes(recipes, pantryNames)
        // «Рецептов найдено» в статистике = размер последней выдачи подбора.
        viewModelScope.launch { statsRepository.setFound(all.size) }
        ResultsUiState(
            onlyFast = fast,
            total = all.size,
            recipes = if (fast) all.filter { it.recipe.minutes <= 30 } else all,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ResultsUiState())

    fun onOnlyFastChange(value: Boolean) {
        onlyFast.value = value
    }
}
