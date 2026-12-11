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

/**
 * Типографика макета, построенная функцией — спринт 3 научил тему
 * масштабироваться (крупный шрифт для 55+): scale = 1.0f — обычный
 * размер, scale = 1.25f — увеличенный. `24.sp * scale` корректно
 * умножает TextUnit на число.
 */
private fun polkaTypography(scale: Float) = Typography(
    headlineSmall = Typography().headlineSmall.copy(
        fontWeight = FontWeight.Bold, fontSize = 24.sp * scale, lineHeight = 32.sp * scale,
    ),
    titleLarge = Typography().titleLarge.copy(
        fontWeight = FontWeight.Bold, fontSize = 18.sp * scale, lineHeight = 24.sp * scale,
    ),
    titleMedium = Typography().titleMedium.copy(
        fontWeight = FontWeight.SemiBold, fontSize = 16.sp * scale, lineHeight = 22.sp * scale,
    ),
    titleSmall = Typography().titleSmall.copy(          // ← новый
        fontWeight = FontWeight.SemiBold, fontSize = 14.sp * scale, lineHeight = 20.sp * scale,
    ),
    bodyLarge = Typography().bodyLarge.copy(            // ← новый
        fontSize = 16.sp * scale, lineHeight = 24.sp * scale,
    ),
    bodyMedium = Typography().bodyMedium.copy(
        fontSize = 14.sp * scale, lineHeight = 20.sp * scale,
    ),
    bodySmall = Typography().bodySmall.copy(            // ← новый
        fontSize = 12.sp * scale, lineHeight = 16.sp * scale,
    ),
    labelLarge = Typography().labelLarge.copy(          // ← ключевой: все кнопки
        fontWeight = FontWeight.Medium, fontSize = 14.sp * scale, lineHeight = 20.sp * scale,
    ),
    labelMedium = Typography().labelMedium.copy(        // ← новый
        fontWeight = FontWeight.Medium, fontSize = 12.sp * scale, lineHeight = 16.sp * scale,
    ),
    labelSmall = Typography().labelSmall.copy(
        fontSize = 11.sp * scale, lineHeight = 14.sp * scale,
    ),
    headlineLarge = Typography().headlineLarge.copy(
        fontSize = 36.sp * scale, lineHeight = 44.sp * scale,
    ),
)


/** Обычная типографика — экраны спринтов 1–2 ссылаются на этот объект. */
val PolkaTypography = polkaTypography(scale = 1.0f)

/** Крупная типографика для режима «Крупный шрифт» (55+). */
val PolkaTypographyLarge = polkaTypography(scale = 1.25f)

@Composable
fun PolkaTheme(
    largeText: Boolean = false,
    content: @Composable () -> Unit,
) {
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
        typography = if (largeText) PolkaTypographyLarge else PolkaTypography,
        content = content,
    )
}

