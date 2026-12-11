package com.example.polka.feature.favorites

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography
import com.example.polka.domain.model.Recipe
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.widthIn
import com.example.polka.core.ui.theme.RecipeImage

/** Экран «Избранное» (US 4.1) — по макету FavoritesScreen из Figma. */
@Composable
fun FavoritesScreen(
    viewModel: FavoritesViewModel = viewModel(),
    onRecipe: (recipeId: Long) -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(Modifier.fillMaxSize()) {
            Text(
                "Избранное",
                style = MaterialTheme.typography.headlineSmall,
                color = PolkaColors.ink,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
            )

            if (state.recipes.isEmpty()) {
                EmptyFavorites(Modifier.weight(1f))
            } else {
                LazyColumn(
                    Modifier.weight(1f),
                    contentPadding = PaddingValues(
                        start = PolkaDimens.pagePadding,
                        end = PolkaDimens.pagePadding,
                        top = 4.dp,
                        bottom = 24.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                ) {
                    items(state.recipes, key = { it.id }) { recipe ->
                        FavoriteCard(
                            recipe = recipe,
                            onClick = { onRecipe(recipe.id) },
                            onRemove = { viewModel.onRemove(recipe.id) },
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FavoriteCard(
    recipe: Recipe,
    onClick: () -> Unit,
    onRemove: () -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(PolkaDimens.cardRadius))
            .background(PolkaColors.white)
            .clickable(onClick = onClick)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        RecipeImage(
            imageUrl = recipe.imageUrl,
            contentDescription = null,
            modifier = Modifier
                .size(72.dp)
                .clip(RoundedCornerShape(PolkaDimens.cardRadius)),
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(recipe.name, style = MaterialTheme.typography.titleMedium, color = PolkaColors.ink)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Default.Schedule,
                    contentDescription = null,
                    tint = PolkaColors.green,
                    modifier = Modifier.size(14.dp),
                )
                Spacer(Modifier.size(4.dp))
                Text(
                    "${recipe.minutes} мин · ${recipe.ingredients.size} ингр.",
                    style = MaterialTheme.typography.labelLarge,
                    color = PolkaColors.muted,
                    maxLines = 1,
                )
            }
        }
        IconButton(onClick = onRemove) {
            Icon(
                Icons.Default.Bookmark,
                contentDescription = "Убрать из избранного",
                tint = PolkaColors.darkGreen,
            )
        }
    }
}


@Composable
private fun EmptyFavorites(modifier: Modifier = Modifier) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
    ) {
        Box(
            Modifier
                .size(112.dp)
                .clip(CircleShape)
                .background(PolkaColors.mint),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                Icons.Default.Bookmark,
                contentDescription = null,
                tint = PolkaColors.green,
                modifier = Modifier.size(36.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "В избранном пока ничего нет.",
            style = MaterialTheme.typography.titleMedium,
            color = PolkaColors.muted,
        )
        Text(
            "Сохраняйте понравившиеся блюда, чтобы они всегда были под рукой.",
            modifier = Modifier.widthIn(max = 280.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = PolkaColors.muted,
            textAlign = TextAlign.Center,
        )
    }
}

