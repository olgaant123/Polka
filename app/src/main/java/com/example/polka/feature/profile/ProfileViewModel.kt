package com.example.polka.feature.profile

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.model.Account
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class ProfileUiState(
    /** null — гостевой режим. */
    val account: Account? = null,
    val largeText: Boolean = false,
)

/**
 * Спринт 3: вкладка «Профиль» (US 6.1–6.3) — карточка аккаунта,
 * настройка «Крупный шрифт» для 55+ и выход из аккаунта.
 */
class ProfileViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val accountRepository = container.accountRepository
    private val settingsRepository = container.settingsRepository

    val uiState: StateFlow<ProfileUiState> = combine(
        accountRepository.account,
        settingsRepository.largeText,
    ) { account, largeText ->
        ProfileUiState(account, largeText)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState())

    fun onToggleLargeText(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setLargeText(enabled) }
    }

    fun onSignOut() {
        viewModelScope.launch { accountRepository.signOut() }
    }
}

