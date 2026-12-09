package com.example.polka.feature.stats

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.Stats
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

data class StatisticsUiState(
    val stats: Stats = Stats(),
)

/** Экран «Статистика» (US 5.1): найдено / приготовлено. */
class StatsViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container

    val uiState: StateFlow<StatisticsUiState> =
        container.statsRepository.stats
            .map { StatisticsUiState(it) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), StatisticsUiState())
}

