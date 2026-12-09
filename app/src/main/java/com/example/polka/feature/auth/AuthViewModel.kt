package com.example.polka.feature.auth

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.polka.PolkaApp
import com.example.polka.domain.usecase.ValidateCredentials
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.io.IOException

data class AuthUiState(
    val isRegistration: Boolean = false,
    val name: String = "",
    val email: String = "",
    val password: String = "",
    val showPassword: Boolean = false,
    /** Форма уже отправлялась — показываем ошибки полей по ходу правок. */
    val attempted: Boolean = false,
    val nameError: String? = null,
    val emailError: String? = null,
    val passwordError: String? = null,
    /** Ошибка от сервера (Supabase) в понятной формулировке. */
    val serverError: String? = null,
    val inProgress: Boolean = false,
    /** Вход/регистрация прошли — экран закрывается. */
    val succeeded: Boolean = false,
)

/**
 * Спринт 3, US 6.1–6.2: состояние формы входа и регистрации.
 *
 * UDF: поля формы — обычные значения в StateFlow, события — onNameChange/
 * onTabChange/onSubmit. ViewModel одна на оба экрана (login/register),
 * поэтому при переключении вкладок введённые данные не теряются.
 */
class AuthViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as PolkaApp).container
    private val accountRepository = container.accountRepository

    private val _uiState = MutableStateFlow(AuthUiState())
    val uiState: StateFlow<AuthUiState> = _uiState.asStateFlow()

    fun onTabChange(isRegistration: Boolean) {
        _uiState.update {
            it.copy(isRegistration = isRegistration, attempted = false, serverError = null)
        }
    }

    fun onNameChange(value: String) {
        _uiState.update { withRevalidation(it.copy(name = value)) }
    }

    fun onEmailChange(value: String) {
        _uiState.update { withRevalidation(it.copy(email = value)) }
    }

    fun onPasswordChange(value: String) {
        _uiState.update { withRevalidation(it.copy(password = value)) }
    }

    fun onTogglePassword() {
        _uiState.update { it.copy(showPassword = !it.showPassword) }
    }

    /** Экран закрылся после успешного входа — сбрасываем флаг для следующего раза. */
    fun onDoneConsumed() {
        _uiState.update { it.copy(succeeded = false, password = "", serverError = null, attempted = false) }
    }

    fun onSubmit() {
        val s = _uiState.value
        if (s.inProgress) return

        val nameError = if (s.isRegistration) ValidateCredentials.nameError(s.name) else null
        val emailError = ValidateCredentials.emailError(s.email)
        val passwordError = ValidateCredentials.passwordError(s.password)

        _uiState.update {
            it.copy(
                attempted = true,
                nameError = nameError,
                emailError = emailError,
                passwordError = passwordError,
                serverError = null,
            )
        }
        if (nameError != null || emailError != null || passwordError != null) return

        _uiState.update { it.copy(inProgress = true) }
        viewModelScope.launch {
            val result = if (s.isRegistration) {
                accountRepository.signUp(s.email.trim(), s.password, s.name.trim())
            } else {
                accountRepository.signIn(s.email.trim(), s.password)
            }
            result.fold(
                onSuccess = { _uiState.update { it.copy(inProgress = false, succeeded = true) } },
                onFailure = { e ->
                    _uiState.update { it.copy(inProgress = false, serverError = friendlyError(e)) }
                },
            )
        }
    }

    /** После первой отправки ошибки пересчитываются по мере правки полей. */
    private fun withRevalidation(state: AuthUiState): AuthUiState =
        if (state.attempted) {
            state.copy(
                nameError = if (state.isRegistration) ValidateCredentials.nameError(state.name) else null,
                emailError = ValidateCredentials.emailError(state.email),
                passwordError = ValidateCredentials.passwordError(state.password),
                serverError = null,
            )
        } else {
            state
        }

    /** Перевод типовых сообщений Supabase на человеческий язык. */
    private fun friendlyError(e: Throwable): String {
        val message = e.message ?: return "Что-то пошло не так. Попробуйте ещё раз."
        return when {
            e is IOException -> "Нет соединения с сервером. Проверьте интернет и попробуйте снова."
            message.contains("Invalid login credentials", ignoreCase = true) ->
                "Неверная почта или пароль."
            message.contains("already registered", ignoreCase = true) ||
                message.contains("already exists", ignoreCase = true) ->
                "Аккаунт с такой почтой уже существует. Войдите на вкладке «Вход»."
            message.contains("at least 6", ignoreCase = true) ->
                "Пароль должен быть не короче 6 символов."
            message.contains("not confirmed", ignoreCase = true) ||
                message.contains("confirm", ignoreCase = true) ->
                "Аккаунт создан. Подтвердите адрес почты в письме и войдите."
            message.contains("invalid", ignoreCase = true) ->
                "Проверьте адрес почты: например, name@mail.ru."
            else -> message
        }
    }
}

