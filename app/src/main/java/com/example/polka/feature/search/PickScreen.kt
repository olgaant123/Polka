package com.example.polka.feature.search

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.polka.R
import com.example.polka.core.ui.theme.PolkaColors
import com.example.polka.core.ui.theme.PolkaDimens
import com.example.polka.core.ui.theme.PolkaTypography
import com.example.polka.domain.model.PantryItem
import com.example.polka.domain.model.ProductUnits

/**
 * Экран «Что есть дома?» — US 1.1 + количество + категории продуктов:
 * чипы единиц подстраиваются под введённый продукт («молоко» → мл/л,
 * «яйцо» → шт, «мука» → г/кг). Неизвестный продукт — все единицы.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PickScreen(
    viewModel: PickViewModel = viewModel(),
    onResults: () -> Unit,
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    // Текст поля — локальное состояние: синхронно с пальцем,
    // без асинхронного круга через ViewModel
    var text by remember { mutableStateOf("") }

    // локальное состояние ввода: количество и единица выбранной строки
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf(ProductUnits.defaultFor("")) }
    // продукт, чьё количество редактируем в диалоге
    var editing by remember { mutableStateOf<PantryItem?>(null) }

    // Единицы, предложенные по категории введённого продукта.
    val suggestedUnits = ProductUnits.unitsFor(text)

    // Продукт сменился (в т.ч. допечатан до узнаваемого слова) — если
    // выбранная единица не подходит категории, переходим на его выбор
    // по умолчанию: «молоко» не меряют штуками.
    LaunchedEffect(suggestedUnits) {
        if (unit !in suggestedUnits) unit = suggestedUnits.first()
    }

    Surface(Modifier.fillMaxSize(), color = PolkaColors.canvas) {
        Column(
            Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(PolkaDimens.pagePadding),
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(PolkaColors.green.copy(alpha = 0.15f))
                    .padding(horizontal = 16.dp, vertical = 8.dp),
            ) {
                Image(
                    painter = painterResource(R.drawable.logo_polka),
                    contentDescription = null,
                    modifier = Modifier.size(28.dp),
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    "Полка",
                    style = PolkaTypography.headlineSmall,
                    color = PolkaColors.darkGreen,
                )
            }
            Spacer(Modifier.height(14.dp))
            Text(
                "Что есть дома? Добавьте продукты с количеством — подберём рецепты.",
                style = PolkaTypography.bodyMedium,
                color = PolkaColors.muted,
            )
            Spacer(Modifier.height(16.dp))

            // Продукт + количество
            Row(verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(
                    value = text,
                    onValueChange = { v ->
                        text = v
                        viewModel.onQueryChange(v)
                    },
                    placeholder = { Text("Введите продукт") },
                    singleLine = true,
                    shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                    modifier = Modifier
                        .weight(1f)
                        .padding(end = 8.dp),
                )
                OutlinedTextField(
                    value = amount,
                    onValueChange = { v -> amount = v.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                    placeholder = { Text("кол-во") },
                    singleLine = true,
                    shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.width(88.dp),
                )
                Spacer(Modifier.width(8.dp))
                FilledIconButton(
                    onClick = {
                        viewModel.add(text, amount, unit)
                        text = ""
                        amount = ""
                        unit = ProductUnits.defaultFor("")
                    },
                    modifier = Modifier.size(48.dp),
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Добавить продукт")
                }
            }

            // Единицы для категории продукта: подсказка заголовком
            Spacer(Modifier.height(10.dp))
            if (suggestedUnits.size < com.example.polka.domain.model.Units.all.size) {
                Text(
                    "Обычно для этого продукта:",
                    style = PolkaTypography.labelSmall,
                    color = PolkaColors.muted,
                )
                Spacer(Modifier.height(6.dp))
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                suggestedUnits.forEach { u ->
                    UnitChip(u, selected = u == unit, onClick = { unit = u })
                }
            }

            // Подсказки из справочника ингредиентов
            state.suggestions.forEach { name ->
                SuggestionRow(name, onAdd = {
                    text = name
                    unit = ProductUnits.defaultFor(name)
                    viewModel.onQueryChange(name)
                })
            }

            if (state.pantry.isNotEmpty()) {
                Spacer(Modifier.height(16.dp))
                Text(
                    "Уже добавлено — тап по продукту, чтобы изменить количество",
                    style = PolkaTypography.labelSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = PolkaColors.muted,
                )
                Spacer(Modifier.height(8.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    state.pantry.forEach { item ->
                        PantryChip(
                            item = item,
                            onEdit = { editing = item },
                            onRemove = { viewModel.remove(item.name) },
                        )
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

    // Диалог редактирования количества/единицы продукта кладовой
    editing?.let { item ->
        EditPantryItemDialog(
            item = item,
            onSave = { newAmount, newUnit ->
                viewModel.update(item.name, newAmount, newUnit)
                editing = null
            },
            onRemove = {
                viewModel.remove(item.name)
                editing = null
            },
            onDismiss = { editing = null },
        )
    }
}

/** Чип выбора единицы измерения. */
@Composable
private fun UnitChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        color = if (selected) PolkaColors.mint else PolkaColors.white,
        shape = RoundedCornerShape(50),
        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            if (selected) PolkaColors.green else PolkaColors.border,
        ),
    ) {
        Text(
            label,
            style = PolkaTypography.bodyMedium,
            color = if (selected) PolkaColors.darkGreen else PolkaColors.text,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp),
        )
    }
}

/** Диалог «сколько у вас этого продукта»: количество + единица. */
@Composable
private fun EditPantryItemDialog(
    item: PantryItem,
    onSave: (String, String) -> Unit,
    onRemove: () -> Unit,
    onDismiss: () -> Unit,
) {
    var amount by remember(item) { mutableStateOf(item.amount) }
    var unit by remember(item) { mutableStateOf(item.unit) }

    // Единицы диалога: предложенные по категории + сохранённая,
    // если она не входит (исторические записи не ломаем).
    val unitOptions = remember(item) {
        val suggested = ProductUnits.unitsFor(item.name)
        if (item.unit in suggested) suggested else suggested + item.unit
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(24.dp),
        tonalElevation = 6.dp,
        title = {
            Text(
                item.name.replaceFirstChar { it.uppercase() },
                style = PolkaTypography.titleMedium,
                color = PolkaColors.ink,
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = amount,
                    onValueChange = { v -> amount = v.filter { c -> c.isDigit() || c == ',' || c == '.' } },
                    placeholder = { Text("Сколько у вас, например 3") },
                    singleLine = true,
                    shape = RoundedCornerShape(PolkaDimens.buttonRadius),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    modifier = Modifier.fillMaxWidth(),
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                ) {
                    unitOptions.forEach { u ->
                        UnitChip(u, selected = u == unit, onClick = { unit = u })
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(amount, unit) }) { Text("Сохранить") }
        },
        dismissButton = {
            TextButton(onClick = onRemove) {
                Text("Убрать из кладовой", color = PolkaColors.red, fontSize = 14.sp)
            }
        },
    )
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

/** Тег продукта с количеством: тап — редактировать, крестик — убрать. */
@Composable
private fun PantryChip(item: PantryItem, onEdit: () -> Unit, onRemove: () -> Unit) {
    Surface(
        onClick = onEdit,
        color = PolkaColors.mint,
        shape = RoundedCornerShape(50),
    ) {
        Row(
            Modifier.padding(start = 12.dp, end = 4.dp, top = 4.dp, bottom = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                item.label.replaceFirstChar { it.uppercase() },
                style = PolkaTypography.bodyMedium,
                color = PolkaColors.ink,
            )
            IconButton(onClick = onRemove, modifier = Modifier.size(28.dp)) {
                Icon(
                    Icons.Default.Close,
                    contentDescription = "Убрать ${item.name}",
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
