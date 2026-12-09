package com.example.polka.feature.settings

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn

/**
 * Спринт 3: состояние настройки «Крупный шрифт» на уровне приложения.
 *
 * Живёт в MainActivity, а не в конкретном экране: тема должна знать
 * масштаб шрифтов до отрисовки любого экрана. Eagerly — чтобы значение
 * из DataStore уже ждало первый кадр (масштаб не «мигал» при старте).
 */
class SettingsViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container

    val largeText: StateFlow<Boolean> = container.settingsRepository.largeText
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)
}

