package com.example.polka.feature.stats

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography
import androidx.compose.material3.MaterialTheme

/** Экран «Статистика» (US 5.1) — по макету StatisticsScreen из Figma. */
@Composable
fun StatisticsScreen(
    viewModel: StatsViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(Modifier.fillMaxSize()) {
            Text(
                "Статистика",
                style = MaterialTheme.typography.headlineSmall,
                color = PolkaColors.ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
            )
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                StatCard(
                    value = state.stats.foundRecipes.toString(),
                    label = "рецептов\nнайдено",
                    modifier = Modifier.weight(1f),
                )
                StatCard(
                    value = state.stats.cookedRecipes.toString(),
                    label = "рецептов\nприготовлено",
                    modifier = Modifier.weight(1f),
                )
            }
            Text(
                "Нажмите «Приготовлено» в карточке рецепта, и счётчик вырастет.",
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 20.dp),
                color = PolkaColors.text,
                style = MaterialTheme.typography.bodyMedium,
                textAlign = TextAlign.Center,
            )
        }
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier
            .heightIn(min = 108.dp)
            .clip(RoundedCornerShape(PolkaDimens.cardRadius))
            .background(PolkaColors.white)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Text(
            value,
            color = PolkaColors.darkGreen,
            style = MaterialTheme.typography.headlineLarge,
        )
        Text(
            label,
            color = PolkaColors.text,
            style = MaterialTheme.typography.labelLarge,
            textAlign = TextAlign.Center,
            maxLines = 2,
        )
    }
}

