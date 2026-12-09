package com.example.polka.feature.shopping

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.ShoppingItem
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ShoppingUiState(
    val items: List<ShoppingItem> = emptyList(),
) {
    val total: Int get() = items.size
    val bought: Int get() = items.count { it.isChecked }
}

/** Экран «Список покупок» (US 4.2): чекбоксы, прогресс «Куплено X из Y», очистка. */
class ShoppingViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val shoppingRepository = container.shoppingRepository

    val uiState: StateFlow<ShoppingUiState> =
        shoppingRepository.items
            .map { ShoppingUiState(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ShoppingUiState())

    fun onCheckedChange(id: Long, checked: Boolean) {
        viewModelScope.launch { shoppingRepository.setChecked(id, checked) }
    }

    fun onClear() {
        viewModelScope.launch { shoppingRepository.clear() }
    }
}

