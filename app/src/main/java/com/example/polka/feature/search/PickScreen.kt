package com.example.polka.feature.search

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography

/**
 * Экран «Что есть дома?» — US 1.1: поле ввода с подсказками,
 * теги добавленных продуктов, кнопка подбора.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PickScreen(
    viewModel: PickViewModel = viewModel(),
    onResults: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PolkaDimens.pagePadding),
        ) {
            Text("Полка", style = PolkaTypography.headlineSmall, color = PolkaColors.ink)
            Spacer(Modifier.height(4.dp))
            Text(
                "Что есть дома? Добавьте продукты — подберём рецепты.",
                style = PolkaTypography.bodyMedium,
                color = PolkaColors.muted,
            )
            Spacer(Modifier.height(16.dp))

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text("Начните вводить продукт, например «яйцо»") },
                singleLine = true,
                shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                modifier = Modifier.fillMaxWidth(),
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Close, contentDescription = "Очистить")
                        }
                    }
                },
            )

            // Подсказки из справочника ингредиентов
            state.suggestions.forEach { name ->
                SuggestionRow(name, onAdd = { viewModel.add(name) })
            }

            if (state.pantry.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Уже добавлено",
                    style = PolkaTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PolkaColors.muted,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.pantry.forEach { name ->
                        PantryChip(name = name, onRemove = { viewModel.remove(name) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text(
                    "Очистить всё",
                    style = PolkaTypography.labelSmall,
                    color = PolkaColors.red,
                    modifier = Modifier
                        .clickable { viewModel.clearPantry() }
                        .padding(4.dp),
                )
            } else {
                Spacer(Modifier.height(24.dp))
                EmptyHint()
            }

            Spacer(Modifier.height(24.dp))
            Button(
                onClick = onResults,
                enabled = state.canMatch,
                shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp), // крупная кнопка — аудитория 55+
            ) {
                Text("Подобрать рецепты", style = PolkaTypography.titleMedium)
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun SuggestionRow(name: String, onAdd: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clickable(onClick = onAdd)
            .padding(vertical = 10.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            Icons.Default.Add,
            contentDescription = null,
            tint = PolkaColors.green,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.padding(4.dp))
        Text(
            name.replaceFirstChar { it.uppercase() },
            style = PolkaTypography.bodyMedium,
            color = PolkaColors.text,
        )
    }
}

@Composable
private fun PantryChip(name: String, onRemove: () -> Unit) {
    Surface(
        color = PolkaColors.mint,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                name.replaceFirstChar { it.uppercase() },
                style = PolkaTypography.bodyMedium,
                color = PolkaColors.ink,
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Убрать $name",
                    tint = PolkaColors.muted,
                    modifier = Modifier.size(16.dp),
                )
            }
        }
    }
}

@Composable
private fun EmptyHint() {
    Column(
        Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Icon(
            Icons.Default.Restaurant,
            contentDescription = null,
            tint = PolkaColors.border,
            modifier = Modifier.size(56.dp),
        )
        Spacer(Modifier.height(12.dp))
        Text(
            "Добавьте продукты — и мы найдём,\nчто можно приготовить",
            style = PolkaTypography.bodyMedium,
            color = PolkaColors.muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

