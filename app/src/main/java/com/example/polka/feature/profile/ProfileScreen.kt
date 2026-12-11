package com.example.polka.feature.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens

/**
 * Спринт 3: вкладка «Профиль» вместо заглушки ProfileStubScreen.
 *
 * Для гостя — приглашение войти и пояснение, что данные хранятся
 * на устройстве; для вошедшего — карточка аккаунта, настройка крупного
 * шрифта и кнопка выхода (по макету ProfileScreen из PolkaScreens.kt).
 * Блок «Полка Premium» из макета отложен до MVP+ (монетизация вне спринта).
 */
@Composable
fun ProfileScreen(
    onLogin: () -> Unit,
    viewModel: ProfileViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsState()

    Column(
        Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(PolkaDimens.pagePadding),
        verticalArrangement = Arrangement.spacedBy(10.dp),
    ) {
        Text("Профиль", style = MaterialTheme.typography.headlineSmall, color = PolkaColors.ink)

        when (val account = state.account) {
            null -> GuestCard(onLogin = onLogin)
            else -> AccountCard(account)
        }

        LargeTextCard(
            enabled = state.largeText,
            onToggle = viewModel::onToggleLargeText,
        )

        if (state.account != null) {
            Button(
                onClick = viewModel::onSignOut,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 6.dp)
                    .height(48.dp),
                shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                colors = ButtonDefaults.buttonColors(
                    containerColor = PolkaColors.paleRed.copy(alpha = 0.6f),
                    contentColor = PolkaColors.red,
                ),
            ) {
                Icon(Icons.Default.Logout, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.size(8.dp))
                Text("Выйти из аккаунта", style = MaterialTheme.typography.titleMedium)
            }
        }
        Spacer(Modifier.height(8.dp))
    }
}

/** Гостевой режим (US 6.3): всё локально, вход — по желанию. */
@Composable
private fun GuestCard(onLogin: () -> Unit) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PolkaDimens.cardRadius))
            .background(PolkaColors.white)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(PolkaColors.mint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Default.Person, contentDescription = null, tint = PolkaColors.darkGreen)
        }
        Spacer(Modifier.height(8.dp))
        Text(
            "Вы в гостевом режиме",
            style = MaterialTheme.typography.titleLarge,
            color = PolkaColors.ink,
        )
        Spacer(Modifier.height(4.dp))
        Text(
            "Рецепты, избранное и покупки хранятся на устройстве. Войдите — и они появятся на всех ваших устройствах.",
            style = MaterialTheme.typography.bodyMedium,
            color = PolkaColors.text,
            textAlign = TextAlign.Center,
        )

        Spacer(Modifier.height(12.dp))
        Button(onClick = onLogin, modifier = Modifier.fillMaxWidth().height(48.dp)) {
            Text("Войти или зарегистрироваться", fontWeight = FontWeight.SemiBold)
        }
    }
}

/** Карточка вошедшего (по макету): аватар-инициал, имя, почта. */
@Composable
private fun AccountCard(account: com.example.polka.domain.model.Account) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PolkaDimens.cardRadius))
            .background(PolkaColors.white)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(56.dp)
                .clip(CircleShape)
                .background(PolkaColors.mint),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                account.displayName.take(1).uppercase(),
                color = PolkaColors.darkGreen,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
            )
        }
        Spacer(Modifier.size(16.dp))
        Column {
            Text(account.displayName, style = MaterialTheme.typography.titleLarge, color = PolkaColors.ink)
            Text(account.email, style = MaterialTheme.typography.bodyMedium, color = PolkaColors.text)
        }
    }
}

/** Настройка 55+: укрупнение шрифтов всего интерфейса. */
/** Настройка 55+: укрупнение шрифтов всего интерфейса. */
@Composable
private fun LargeTextCard(enabled: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PolkaDimens.cardRadius))
            .background(PolkaColors.mint.copy(alpha = 0.7f))
            .padding(16.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Column(Modifier.weight(1f)) {
            Text(
                "Крупный шрифт",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = PolkaColors.darkGreen,
            )
            Text(
                "Шрифты и подписи на всех экранах станут больше — удобно для глаз.",
                style = MaterialTheme.typography.bodyMedium,
                color = PolkaColors.text,
            )
        }
        Switch(
            checked = enabled,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(
                checkedThumbColor = PolkaColors.white,
                checkedTrackColor = PolkaColors.green,
            ),
        )
    }
}

