package com.example.polka.feature.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography

/**
 * Заглушка вкладки «Профиль»: вход, регистрация и гостевой режим
 * по плану реализуются в спринте 3 (Supabase Auth, US 6.1–6.3).
 */
@Composable
fun ProfileStubScreen() {
    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(
            Modifier
                .fillMaxWidth()
                .padding(PolkaDimens.pagePadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
        ) {
            Text(
                "Профиль",
                style = PolkaTypography.headlineSmall,
                color = PolkaColors.ink,
                textAlign = TextAlign.Center,
            )
            Text(
                "Вход и регистрация появятся в спринте 3\n(Supabase Auth: email, пароль, гостевой режим).\nСейчас приложение работает без аккаунта —\nрецепты, избранное и покупки хранятся\nна устройстве.",
                style = PolkaTypography.bodyMedium,
                color = PolkaColors.muted,
                textAlign = TextAlign.Center,
            )
        }
    }
}
