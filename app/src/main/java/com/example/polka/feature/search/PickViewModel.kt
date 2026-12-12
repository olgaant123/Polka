package com.example.polka.feature.search

import android.app.Application
import android.util.Log
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.PantryItem
import com.example.polka.domain.model.Units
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
    /** Кладовая: имя + количество + единица («яйцо · 3 шт»). */
    val pantry: List<PantryItem> = emptyList(),
) {
    val canMatch: Boolean get() = pantry.isNotEmpty()
}

/**
 * Экран «Что есть дома?» (US 1.1 + количество): ввод с подсказками
 * из справочника ингредиентов, количество и единица у каждого продукта,
 * теги кладовой с редактированием.
 */
class PickViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val recipeRepo = container.recipeRepository
    private val pantryRepo = container.pantryRepository

    init {
        viewModelScope.launch {
            try {
                recipeRepo.ensureSeeded()
            } catch (e: Exception) {
                Log.e("Sync", "Синхронизация с экрана ввода не удалась", e)
            }
        }
    }
    private val query = MutableStateFlow("")
    private val suggestions = MutableStateFlow<List<String>>(emptyList())
    private var searchJob: Job? = null

    val uiState: StateFlow<PickUiState> =
        combine(suggestions, pantryRepo.pantry) { sugg, pantry ->
            PickUiState(
                query = query.value,
                suggestions = sugg,
                pantry = pantry,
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
        }
    }

    /**
     * Добавить продукт со своим количеством и единицей — кнопка «＋».
     * Количество можно не указывать: подбор всё равно идёт по имени.
     */
    fun add(name: String, amount: String, unit: String) {
        val clean = name.trim()
        if (clean.isNotEmpty()) {
            viewModelScope.launch { pantryRepo.add(clean, amount, unit) }
        }
        query.value = ""
        suggestions.value = emptyList()
    }

    /** Быстрое добавление из подсказки: без количества (по умолчанию «шт»). */
    fun addSuggestion(name: String) {
        add(name, "", Units.default)
    }

    /** Изменить количество/единицу у продукта в кладовой. */
    fun update(name: String, amount: String, unit: String) {
        viewModelScope.launch { pantryRepo.update(name, amount, unit) }
    }

    fun remove(name: String) {
        viewModelScope.launch { pantryRepo.remove(name) }
    }

    fun clearPantry() {
        viewModelScope.launch { pantryRepo.clear() }
    }
}
