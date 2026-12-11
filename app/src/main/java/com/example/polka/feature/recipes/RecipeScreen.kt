package com.example.polka.feature.recipes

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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography
import androidx.compose.material3.MaterialTheme
import com.example.polka.core.ui.theme.RecipeImage
import com.example.polka.domain.model.normalizeName

/**
 * Карточка рецепта (US 3.1, спринт 2) — по макету RecipeScreen из Figma:
 * фото, «N мин · N порций», ингредиенты со статусами «есть дома» / «купить»,
 * шаги приготовления, избранное, «Приготовлено» и «В список покупок».
 */
@Composable
fun RecipeScreen(
    viewModel: RecipeViewModel = viewModel(),
    onBack: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(Modifier.fillMaxSize()) {
            // Верхняя строка: «К списку» + закладка избранного
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                TextButton(onClick = onBack, contentPadding = androidx.compose.foundation.layout.PaddingValues(0.dp)) {
                    Icon(
                        Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Назад",
                        modifier = Modifier.size(16.dp),
                    )
                    Spacer(Modifier.width(6.dp))
                    Text("К списку")
                }

            }

            val recipe = state.recipe
            if (recipe == null) {
                Box(Modifier.fillMaxWidth().weight(1f), contentAlignment = Alignment.Center) {
                    Text("Загрузка рецепта…", color = PolkaColors.muted, style = MaterialTheme.typography.bodyMedium)
                }
                return@Column
            }

            Column(
                Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = PolkaDimens.pagePadding),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                Column(
                    Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(PolkaDimens.cardRadius))
                        .background(PolkaColors.white),
                ) {
                    // Фото блюда; если картинки нет — «мятная» заглушка с иконкой
                    if (recipe.imageUrl != null) {
                        RecipeImage(
                            imageUrl = recipe.imageUrl,
                            contentDescription = recipe.name,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp),
                        )

                    } else {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(140.dp)
                                .background(PolkaColors.mint),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(
                                Icons.Default.Restaurant,
                                contentDescription = null,
                                tint = PolkaColors.green,
                                modifier = Modifier.size(48.dp),
                            )
                        }
                    }

                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                        Column {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    recipe.name,
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = PolkaColors.ink,
                                    modifier = Modifier.weight(1f),
                                )
                                IconButton(
                                    onClick = viewModel::onToggleFavorite,
                                    modifier = Modifier.size(48.dp),
                                ) {
                                    Icon(
                                        Icons.Default.Bookmark,
                                        contentDescription = if (state.isFavorite) "Убрать из избранного" else "В избранное",
                                        tint = if (state.isFavorite) PolkaColors.darkGreen else PolkaColors.text,
                                    )
                                }
                            }
                            Spacer(Modifier.height(4.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Schedule,
                                    contentDescription = null,
                                    tint = PolkaColors.green,
                                    modifier = Modifier.size(14.dp),
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    "${recipe.minutes} мин · ${recipe.servings} порц.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = PolkaColors.text,
                                )
                            }
                        }

                        HorizontalDivider(color = PolkaColors.border)

                        // Ингредиенты со статусами «есть дома» / «купить» (US 3.1)
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Text("Ингредиенты", style = MaterialTheme.typography.titleMedium, color = PolkaColors.ink)
                                Text(
                                    "${state.presentCount} из ${state.totalCount} есть",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = PolkaColors.text,
                                )
                            }
                            recipe.ingredients.forEach { item ->
                                val pantryItem = state.pantryItems.find { it.name == item.ingredient.name }
                                val atHome = pantryItem != null
                                val status = when {
                                    atHome && pantryItem!!.amount.isNotBlank() ->
                                        "✓ дома · у вас ${pantryItem.amount} ${pantryItem.unit}"
                                    atHome -> "✓ есть дома"
                                    else -> "× купить"
                                }
                                Row(
                                    Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        "${item.ingredient.name.replaceFirstChar { it.uppercase() }}, ${item.amount}",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = PolkaColors.text,
                                    )
                                    Text(
                                        status,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (atHome) PolkaColors.darkGreen else PolkaColors.red,
                                    )
                                }
                            }


                        }

                        // Шаги приготовления (US 3.1)
                        if (recipe.steps.isNotEmpty()) {
                            HorizontalDivider(color = PolkaColors.border)
                            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                                Text("Шаги приготовления", style = MaterialTheme.typography.titleMedium, color = PolkaColors.ink)
                                recipe.steps.forEachIndexed { index, step ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                        verticalAlignment = Alignment.Top,
                                    ) {
                                        Box(
                                            modifier = Modifier
                                                .size(24.dp)
                                                .clip(CircleShape)
                                                .background(PolkaColors.mint),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Text(
                                                "${index + 1}",
                                                color = PolkaColors.darkGreen,
                                                style = MaterialTheme.typography.labelSmall,
                                                textAlign = TextAlign.Center,
                                            )
                                        }
                                        Text(
                                            step,
                                            style = MaterialTheme.typography.bodyMedium,
                                            color = PolkaColors.text,
                                            modifier = Modifier.weight(1f),
                                        )
                                    }
                                }
                            }
                        }

                        // Кнопки действий (US 3.1, 4.2, 5.1)
                        Button(
                            onClick = viewModel::onCooked,
                            enabled = !state.cooked,
                            shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                            colors = ButtonDefaults.buttonColors(containerColor = PolkaColors.green),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(if (state.cooked) "Учтено в статистике ✓" else "✓ Приготовлено")
                        }
                        OutlinedButton(
                            onClick = viewModel::onAddMissingToShopping,
                            enabled = !state.addedToShopping && state.totalCount != state.presentCount,
                            shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp),
                        ) {
                            Text(
                                when {
                                    state.addedToShopping -> "Добавлено в список покупок ✓"
                                    state.totalCount == state.presentCount -> "Всё уже дома — покупать нечего"
                                    else -> "＋ Добавить недостающее в список покупок"
                                }
                            )
                        }
                    }
                }
                Spacer(Modifier.height(16.dp))
            }
        }
    }
}

