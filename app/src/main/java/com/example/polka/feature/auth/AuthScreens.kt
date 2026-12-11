package com.example.polka.feature.auth

import androidx.activity.ComponentActivity
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
//import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
//import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import androidx.activity.compose.LocalActivity
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.res.painterResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.R
import com.example.polka.core.ui.theme.PolkaTypography

/** Оттенки формы — из макета (PolkaScreens.kt, AuthField). */
private val FieldLabel = Color(0xFF72796F)
private val FieldPlaceholder = Color(0xFF8E938B)

/**
 * Спринт 3, US 6.2: вход по email (маршрут «login»).
 *
 * Экран по макету LoginScreen: вкладки «Вход/Регистрация», показ пароля,
 * гостевая кнопка «Продолжить без регистрации».
 * Типографика берётся из MaterialTheme — текст масштабируется
 * настройкой «Крупный шрифт» (US 3.2).
 */
@Composable
fun LoginScreen(
    onRegister: () -> Unit,
    onDone: () -> Unit,
    onGuest: () -> Unit,
    viewModel: AuthViewModel = activityAuthViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.succeeded) {
        if (state.succeeded) {
            onDone()
            viewModel.onDoneConsumed()
        }
    }

    AuthScreen(
        title = "С возвращением!",
        subtitle = "Войдите, чтобы сохранять рецепты и списки покупок.",
        state = state,
        onSwitchTab = { isRegistration ->
            viewModel.onTabChange(isRegistration)
            if (isRegistration) onRegister()
        },
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePassword = viewModel::onTogglePassword,
        onSubmit = viewModel::onSubmit,
        footer = {
            TextButton(onClick = onGuest) {
                Text(
                    "Продолжить без регистрации",
                    color = PolkaColors.green,
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.Medium,
                )
            }
        },
    )
}

/** Спринт 3, US 6.1: регистрация (маршрут «register»). */
@Composable
fun RegistrationScreen(
    onLogin: () -> Unit,
    onDone: () -> Unit,
    viewModel: AuthViewModel = activityAuthViewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    LaunchedEffect(state.succeeded) {
        if (state.succeeded) {
            onDone()
            viewModel.onDoneConsumed()
        }
    }

    AuthScreen(
        title = "Создайте аккаунт",
        subtitle = "Это бесплатно. Рецепты и покупки сохранятся на всех ваших устройствах.",
        state = state,
        onSwitchTab = { isRegistration ->
            viewModel.onTabChange(isRegistration)
            if (!isRegistration) onLogin()
        },
        onNameChange = viewModel::onNameChange,
        onEmailChange = viewModel::onEmailChange,
        onPasswordChange = viewModel::onPasswordChange,
        onTogglePassword = viewModel::onTogglePassword,
        onSubmit = viewModel::onSubmit,
        footer = {},
    )
}

/**
 * ViewModel одна на оба экрана и привязана к Activity: при переключении
 * вкладок введённые данные и ошибки сохраняются, как в исходном макете.
 */
@Composable
private fun activityAuthViewModel(): AuthViewModel {
    val activity = LocalActivity.current as? ComponentActivity
        ?: error("AuthViewModel: ComponentActivity не найдена в иерархии")
    return viewModel(viewModelStoreOwner = activity)
}


@Composable
private fun AuthScreen(
    title: String,
    subtitle: String,
    state: AuthUiState,
    onSwitchTab: (Boolean) -> Unit,
    onNameChange: (String) -> Unit,
    onEmailChange: (String) -> Unit,
    onPasswordChange: (String) -> Unit,
    onTogglePassword: () -> Unit,
    onSubmit: () -> Unit,
    footer: @Composable () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .background(PolkaColors.canvas)
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 32.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center,
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(PolkaColors.green.copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_polka),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Полка",
                    style = PolkaTypography.headlineSmall,
                    color = PolkaColors.darkGreen,
                )
            }
        }

        /*Text(
            "◢ Полка",
            modifier = Modifier
                .clip(CircleShape)
                .background(PolkaColors.mint)
                .padding(horizontal = 12.dp, vertical = 6.dp),
            color = PolkaColors.green,
            style = MaterialTheme.typography.titleLarge,
            fontWeight = FontWeight.SemiBold,
        )*/
        Spacer(Modifier.height(32.dp))
        Text(
            title,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            subtitle,
            modifier = Modifier.widthIn(max = 290.dp),
            color = PolkaColors.text,
            style = MaterialTheme.typography.bodyMedium,
            textAlign = TextAlign.Center,
        )
        Spacer(Modifier.height(24.dp))
        Row(
            Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(12.dp))
                .background(PolkaColors.mintBadge)
                .padding(4.dp),
        ) {
            AuthTab("Вход", selected = !state.isRegistration, modifier = Modifier.weight(1f)) {
                if (state.isRegistration) onSwitchTab(false)
            }
            AuthTab("Регистрация", selected = state.isRegistration, modifier = Modifier.weight(1f)) {
                if (!state.isRegistration) onSwitchTab(true)
            }
        }
        Spacer(Modifier.height(24.dp))
        if (state.isRegistration) {
            AuthField(
                label = "Имя",
                value = state.name,
                onValueChange = onNameChange,
                placeholder = "Как к вам обращаться",
                errorText = state.nameError,
            )
            Spacer(Modifier.height(16.dp))
        }
        AuthField(
            label = "Электронная почта",
            value = state.email,
            onValueChange = onEmailChange,
            placeholder = "name@mail.ru",
            errorText = state.emailError,
            keyboardType = KeyboardType.Email,
        )
        Spacer(Modifier.height(16.dp))
        AuthField(
            label = "Пароль",
            value = state.password,
            onValueChange = onPasswordChange,
            placeholder = "Не менее 6 символов",
            errorText = state.passwordError,
            keyboardType = KeyboardType.Password,
            password = true,
            showPassword = state.showPassword,
            onTogglePassword = onTogglePassword,
        )
        Spacer(Modifier.height(24.dp))
        Button(
            onClick = onSubmit,
            enabled = !state.inProgress,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            shape = RoundedCornerShape(12.dp),
        ) {
            if (state.inProgress) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = PolkaColors.white,
                )
                Spacer(Modifier.width(8.dp))
            }
            Text(
                if (state.isRegistration) "Зарегистрироваться" else "Войти",
                style = MaterialTheme.typography.titleMedium,
            )
        }
        state.serverError?.let { error ->
            Spacer(Modifier.height(12.dp))
            Text(
                error,
                color = PolkaColors.red,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
                modifier = Modifier.widthIn(max = 290.dp),
            )
        }
        footer()
        Spacer(Modifier.height(24.dp))
    }
}

@Composable
private fun AuthTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        modifier = modifier,
        shape = RoundedCornerShape(8.dp),
        color = if (selected) PolkaColors.green else Color.Transparent,
    ) {
        Text(
            label,
            Modifier.padding(vertical = 8.dp),
            textAlign = TextAlign.Center,
            color = if (selected) PolkaColors.white else PolkaColors.green,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium,
        )
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    errorText: String? = null,
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: () -> Unit = {},
    keyboardType: KeyboardType = KeyboardType.Text,
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            label,
            Modifier.padding(horizontal = 4.dp),
            color = FieldLabel,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium,
        )
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            placeholder = {
                Text(placeholder, color = FieldPlaceholder, style = MaterialTheme.typography.bodyMedium)
            },
            isError = errorText != null,
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            keyboardOptions = KeyboardOptions(keyboardType = keyboardType),
            visualTransformation = if (password && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            supportingText = if (errorText != null) {
                { Text(errorText, color = PolkaColors.red, style = MaterialTheme.typography.labelMedium) }
            } else {
                null
            },
            trailingIcon = if (password) ({
                IconButton(onClick = onTogglePassword) {
                    Icon(
                        if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility,
                        contentDescription = "Показать пароль",
                        tint = FieldLabel,
                    )
                }
            }) else {
                null
            },
        )
    }
}
