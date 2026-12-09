package com.example.polka.core.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

/** Палитра из макета Figma (PolkaScreens.kt) — единый источник темы приложения. */
object PolkaColors {
    val canvas = Color(0xFFF8FAF6)
    val ink = Color(0xFF191C1A)
    val text = Color(0xFF3F4941)
    val muted = Color(0xFF556257)
    val green = Color(0xFF2E7D4F)
    val darkGreen = Color(0xFF0B6438)
    val mint = Color(0xFFD8E6D8)
    val mintBadge = Color(0xFFDDEBDD)
    val border = Color(0xFFE2E8DF)
    val red = Color(0xFFAE0F19)
    val paleRed = Color(0xFFFFDAD6)
    val white = Color.White
}

object PolkaDimens {
    val pagePadding = 16.dp
    val cardRadius = 16.dp
    val buttonRadius = 12.dp
    val navHeight = 70.dp
}

val PolkaTypography = Typography(
    headlineSmall = Typography().headlineSmall.copy(
        fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp,
    ),
    titleLarge = Typography().titleLarge.copy(
        fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp,
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp,
    ),
    bodyMedium = Typography().bodyMedium.copy(
        fontSize = 14.sp, lineHeight = 20.sp,
    ),
    labelSmall = Typography().labelSmall.copy(
        fontSize = 11.sp, lineHeight = 14.sp,
    ),
)

@Composable
fun PolkaTheme(content: @Composable () -> Unit) {
    // Тема светлая и фиксированная: контраст из макета рассчитан на аудиторию 55+.
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PolkaColors.green,
            onPrimary = PolkaColors.white,
            secondary = PolkaColors.darkGreen,
            background = PolkaColors.canvas,
            surface = PolkaColors.white,
            onSurface = PolkaColors.ink,
        ),
        typography = PolkaTypography,
        content = content,
    )
}
