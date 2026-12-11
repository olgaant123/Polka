package com.example.polka.feature.recipes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography
import com.example.polka.domain.model.MatchedRecipe
import androidx.compose.material3.MaterialTheme
import com.example.polka.core.ui.theme.RecipeImage

import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.draw.clip

/** Склонение слова «ингредиент»: 1 ингредиент / 2 ингредиента / 5 ингредиентов. */
private fun ingredientWord(n: Int): String = when {
    n % 10 == 1 && n % 100 != 11 -> "ингредиент"
    n % 10 in 2..4 && n % 100 !in 12..14 -> "ингредиента"
    else -> "ингредиентов"
}

@Composable
fun ResultsScreen(
    viewModel: ResultsViewModel = viewModel(),
    onBack: () -> Unit,
    onRecipe: (recipeId: Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                IconButton(onClick = onBack) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        tint = PolkaColors.ink,
                    )
                }
                Text("Можно приготовить", style = MaterialTheme.typography.titleLarge, color = PolkaColors.ink)
            }

            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
            ) {
                FilterChip(
                    selected = state.onlyFast,
                    onClick = { viewModel.onOnlyFastChange(!state.onlyFast) },
                    label = { Text("До 30 минут") },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = PolkaColors.mint,
                        selectedLabelColor = PolkaColors.darkGreen,
                    ),
                )
                Spacer(Modifier.size(12.dp))
                if (state.total > 0) {
                    Text(
                        "найдено ${state.recipes.size} из ${state.total}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PolkaColors.muted,
                        modifier = Modifier.align(Alignment.CenterVertically),
                    )
                }
            }

            if (state.recipes.isEmpty()) {
                EmptyResults(state.onlyFast)
            } else {
                LazyColumn(
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(
                        start = PolkaDimens.pagePadding,
                        end = PolkaDimens.pagePadding,
                        top = 4.dp,
                        bottom = 24.dp,
                    ),
                ) {
                    items(state.recipes, key = { it.recipe.id }) { matched ->
                        RecipeCard(matched, onClick = { onRecipe(matched.recipe.id) })
                        Spacer(Modifier.height(10.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun RecipeCard(matched: MatchedRecipe, onClick: () -> Unit) {
    Card(
        colors = CardDefaults.cardColors(containerColor = PolkaColors.white),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = androidx.compose.foundation.shape.RoundedCornerShape(PolkaDimens.cardRadius),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            RecipeImage(
                imageUrl = matched.recipe.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(72.dp)
                    .clip(RoundedCornerShape(PolkaDimens.cardRadius)),
            )
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(matched.recipe.name, style = MaterialTheme.typography.titleMedium, color = PolkaColors.ink)
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Default.Schedule,
                        contentDescription = null,
                        tint = PolkaColors.green,
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.size(4.dp))
                    Text("${matched.recipe.minutes} мин", style = MaterialTheme.typography.labelSmall, color = PolkaColors.muted)
                    Spacer(Modifier.size(16.dp))
                    if (matched.missingCount > 0) {
                        Text(
                            "не хватает ${matched.missingCount} ${ingredientWord(matched.missingCount)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = PolkaColors.muted,
                        )
                    } else {
                        Text(
                            "всё уже дома!",
                            style = MaterialTheme.typography.labelSmall,
                            color = PolkaColors.darkGreen,
                        )
                    }
                }
                if (matched.missing.isNotEmpty()) {
                    Spacer(Modifier.height(4.dp))
                    Text(
                        "Докупить: " + matched.missing.joinToString { it.name },
                        style = MaterialTheme.typography.labelSmall,
                        color = PolkaColors.muted,
                    )
                }
            }
        }
    }
}


@Composable
private fun EmptyResults(onlyFast: Boolean) {
    Column(
        Modifier
            .fillMaxWidth()
            .padding(PolkaDimens.pagePadding),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.height(32.dp))
        Text(
            if (onlyFast) "По этому набору нет быстрых рецептов"
            else "По этому набору пока нет рецептов",
            style = MaterialTheme.typography.titleMedium,
            color = PolkaColors.ink,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Попробуйте добавить ещё продукты или снять фильтр «До 30 минут»",
            style = MaterialTheme.typography.bodyMedium,
            color = PolkaColors.muted,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
        )
    }
}

