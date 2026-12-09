package com.example.polka.feature.search

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.normalizeName
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class PickUiState(
    val query: String = "",
    val suggestions: List<String> = emptyList(),
    val pantry: List<String> = emptyList(),
) {
    val canMatch: Boolean get() = pantry.isNotEmpty()
}

/**
 * Экран «Что есть дома?» (US 1.1): ввод с подсказками из справочника
 * ингредиентов и теги кладовой.
 */
class PickViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val recipeRepo = container.recipeRepository
    private val pantryRepo = container.pantryRepository

    private val query = MutableStateFlow("")
    private val suggestions = MutableStateFlow<List<String>>(emptyList())
    private val pantryNow = MutableStateFlow<Set<String>>(emptySet())
    private var searchJob: Job? = null

    init {
        // Поддерживаем снимок кладовой, чтобы не показывать уже добавленные продукты
        viewModelScope.launch { pantryRepo.pantry.collect { pantryNow.value = it } }
    }

    val uiState: StateFlow<PickUiState> =
        combine(query, suggestions, pantryRepo.pantry) { q, sugg, pantry ->
            PickUiState(
                query = q,
                suggestions = sugg,
                pantry = pantry.sorted(),
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), PickUiState())

    fun onQueryChange(value: String) {
        query.value = value
        searchJob?.cancel()
        if (value.isBlank()) {
            suggestions.value = emptyList()
            return
        }
        searchJob = viewModelScope.launch {
            delay(150) // лёгкий антидребезг ввода
            suggestions.value = recipeRepo
                .searchIngredients(normalizeName(value))
                .map { it.name }
                .filterNot { name -> name in pantryNow.value }
        }
    }

    /** Добавить продукт: из подсказки или как свободный ввод. */
    fun add(name: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            viewModelScope.launch { pantryRepo.add(clean) }
        }
        query.value = ""
        suggestions.value = emptyList()
    }

    fun remove(name: String) {
        viewModelScope.launch { pantryRepo.remove(name) }
    }

    fun clearPantry() {
        viewModelScope.launch { pantryRepo.clear() }
    }
}

