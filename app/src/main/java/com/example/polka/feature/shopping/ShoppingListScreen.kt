package com.example.polka.feature.shopping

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.material3.MaterialTheme
import androidx.compose.foundation.layout.widthIn
/** Склонение слова «товар»: 1 товар / 2 товара / 5 товаров. */
private fun itemWord(n: Int): String = when {
    n % 10 == 1 && n % 100 != 11 -> "товар"
    n % 10 in 2..4 && n % 100 !in 12..14 -> "товара"
    else -> "товаров"
}

/** Экран «Список покупок» (US 4.2) — по макету ShoppingListScreen из Figma. */
@Composable
fun ShoppingListScreen(
    viewModel: ShoppingViewModel = viewModel(),
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(Modifier.fillMaxSize()) {
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Text("Список покупок", style = MaterialTheme.typography.headlineSmall, color = PolkaColors.ink)
                if (state.total > 0) {
                    Text(
                        "${state.total} ${itemWord(state.total)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = PolkaColors.green,
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PolkaColors.mint)
                            .padding(horizontal = 10.dp, vertical = 3.dp),
                    )
                }
            }

            if (state.items.isEmpty()) {
                EmptyShopping(Modifier.weight(1f))
                return@Column
            }

            // Прогресс «Куплено X из Y» + очистка
            Row(
                Modifier
                    .fillMaxWidth()
                    .padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(PolkaColors.white)
                    .padding(12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween,
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Куплено ${state.bought} из ${state.total}", style = MaterialTheme.typography.titleMedium, color = PolkaColors.ink)
                    Text(
                        "Недостающие продукты из рецептов",
                        style = MaterialTheme.typography.labelLarge,
                        color = PolkaColors.muted,
                    )
                }
                TextButton(onClick = viewModel::onClear) {
                    Text("Очистить", style = MaterialTheme.typography.labelLarge, maxLines = 1)
                }
            }


            LazyColumn(
                Modifier.weight(1f),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(
                    start = PolkaDimens.pagePadding,
                    end = PolkaDimens.pagePadding,
                    top = 4.dp,
                    bottom = 24.dp,
                ),
            ) {
                items(state.items, key = { it.id }) { item ->
                    ShoppingRow(
                        name = item.name,
                        amount = item.amount,
                        checked = item.isChecked,
                        onCheckedChange = { viewModel.onCheckedChange(item.id, it) },
                    )
                    HorizontalDivider(color = PolkaColors.border)
                }
            }
        }
    }
}

@Composable
private fun ShoppingRow(
    name: String,
    amount: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .background(PolkaColors.white)
            .padding(horizontal = 16.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                modifier = Modifier.size(28.dp),
                colors = CheckboxDefaults.colors(checkedColor = PolkaColors.green),
            )
            Text(name.replaceFirstChar { it.uppercase() }, style = MaterialTheme.typography.bodyMedium, color = PolkaColors.ink)
        }
        Text(
            amount,
            style = MaterialTheme.typography.labelSmall,
            color = PolkaColors.muted,
            modifier = Modifier
                .clip(RoundedCornerShape(6.dp))
                .background(PolkaColors.mintBadge)
                .padding(horizontal = 8.dp, vertical = 2.dp),
        )
    }
}

@Composable
private fun EmptyShopping(modifier: Modifier = Modifier) {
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
                Icons.Default.ShoppingCart,
                contentDescription = null,
                tint = PolkaColors.darkGreen,
                modifier = Modifier.size(38.dp),
            )
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Ваш список покупок пуст.",
            style = MaterialTheme.typography.titleMedium,
            color = PolkaColors.muted,
        )
        Spacer(Modifier.height(5.dp))
        Text(
            "Добавляйте недостающие продукты из рецептов, чтобы не забыть купить их в магазине.",
            modifier = Modifier.widthIn(max = 280.dp),
            style = MaterialTheme.typography.bodyMedium,
            color = PolkaColors.muted,
            textAlign = TextAlign.Center,
        )

    }
}

