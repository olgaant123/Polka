package com.example.polka

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage

private object PolkaColors {
    val canvas = Color(0xFFF8FAF6)
    val canvasAlt = Color(0xFFF3F7F1)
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

private object PolkaDimens {
    val pagePadding = 16.dp
    val cardRadius = 16.dp
    val buttonRadius = 12.dp
    val navHeight = 70.dp
}

private val PolkaTypography = Typography(
    headlineSmall = Typography().headlineSmall.copy(fontWeight = FontWeight.Bold, fontSize = 24.sp, lineHeight = 32.sp, color = PolkaColors.ink),
    titleLarge = Typography().titleLarge.copy(fontWeight = FontWeight.Bold, fontSize = 18.sp, lineHeight = 24.sp, color = PolkaColors.ink),
    titleMedium = Typography().titleMedium.copy(fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp, color = PolkaColors.ink),
    bodyMedium = Typography().bodyMedium.copy(fontSize = 14.sp, lineHeight = 20.sp, color = PolkaColors.text),
    labelSmall = Typography().labelSmall.copy(fontSize = 11.sp, lineHeight = 14.sp)
)

@Composable
fun PolkaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = lightColorScheme(
            primary = PolkaColors.green,
            onPrimary = PolkaColors.white,
            secondary = PolkaColors.darkGreen,
            background = PolkaColors.canvas,
            surface = PolkaColors.white,
            onSurface = PolkaColors.ink
        ),
        typography = PolkaTypography,
        content = content
    )
}

private enum class PolkaTab(val title: String) {
    PICK("Подбор"), FAVORITES("Избранное"), SHOPPING("Покупки"), STATS("Статистика"), PROFILE("Профиль")
}

@Composable
fun PolkaComposeMockups() {
    var tab by remember { mutableStateOf(PolkaTab.PICK) }
    var page by remember { mutableStateOf("main") }
    PolkaTheme {
        Surface(Modifier.fillMaxSize().statusBarsPadding(), color = PolkaColors.canvas) {
            when (page) {
                "recipe" -> RecipeScreen(onBack = { page = "main" })
                "ingredients" -> IngredientPickerScreen()
                "login" -> LoginScreen(onRegister = { page = "register" })
                "register" -> RegistrationScreen(onLogin = { page = "login" })
                else -> Scaffold(
                    containerColor = PolkaColors.canvas,
                    bottomBar = { PolkaBottomBar(selected = tab, onSelect = { tab = it }) }
                ) { inset ->
                    Column(Modifier.fillMaxSize().padding(inset)) {
                        PolkaHeader()
                        when (tab) {
                            PolkaTab.PICK -> PickScreen(onRecipe = { page = "recipe" })
                            PolkaTab.FAVORITES -> FavoritesScreen(onRecipe = { page = "recipe" })
                            PolkaTab.SHOPPING -> ShoppingListScreen()
                            PolkaTab.STATS -> StatisticsScreen()
                            PolkaTab.PROFILE -> ProfileScreen(onLogin = { page = "login" })
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PolkaHeader() {
    Row(
        Modifier.fillMaxWidth().height(46.dp).padding(horizontal = PolkaDimens.pagePadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            Modifier.clip(CircleShape).background(PolkaColors.mintBadge).padding(horizontal = 12.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("◢", color = PolkaColors.green, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Text("Полка", color = PolkaColors.green, fontSize = 18.sp, lineHeight = 24.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun PolkaBottomBar(selected: PolkaTab, onSelect: (PolkaTab) -> Unit) {
    NavigationBar(
        modifier = Modifier.height(PolkaDimens.navHeight),
        containerColor = PolkaColors.white,
        tonalElevation = 0.dp
    ) {
        PolkaTab.values().forEach { item ->
            val active = selected == item
            NavigationBarItem(
                selected = active,
                onClick = { onSelect(item) },
                icon = {
                    when (item) {
                        PolkaTab.PICK -> Icon(Icons.Default.Restaurant, null)
                        PolkaTab.FAVORITES -> Icon(Icons.Default.Bookmark, null)
                        PolkaTab.SHOPPING -> Icon(Icons.Default.ShoppingCart, null)
                        PolkaTab.STATS -> Icon(Icons.Default.BarChart, null)
                        PolkaTab.PROFILE -> Icon(Icons.Default.Person, null)
                    }
                },
                label = { Text(item.title, fontSize = 11.sp, maxLines = 1) },
                colors = NavigationBarItemDefaults.colors(
                    selectedIconColor = PolkaColors.darkGreen,
                    selectedTextColor = PolkaColors.darkGreen,
                    indicatorColor = PolkaColors.mint,
                    unselectedIconColor = PolkaColors.text,
                    unselectedTextColor = PolkaColors.text
                )
            )
        }
    }
}

@Composable
private fun ScreenTitle(title: String, modifier: Modifier = Modifier) {
    Text(title, modifier = modifier.fillMaxWidth(), style = MaterialTheme.typography.headlineSmall)
}

@Composable
fun PickScreen(onRecipe: () -> Unit = {}) {
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.padding(horizontal = PolkaDimens.pagePadding, vertical = 4.dp)) {
            ScreenTitle("Можно приготовить")
            Spacer(Modifier.height(10.dp))
            OutlinedButton(onClick = {}, shape = CircleShape, contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)) {
                Text("До 30 мин", color = PolkaColors.text, fontSize = 14.sp)
                Icon(Icons.Default.Add, null, tint = PolkaColors.green, modifier = Modifier.size(14.dp))
            }
        }
        LazyColumn(
            modifier = Modifier.weight(1f),
            contentPadding = PaddingValues(horizontal = 8.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            items(recipeCards) { recipe -> RecipeListCard(recipe, onRecipe) }
        }
    }
}

private data class RecipeCardData(val name: String, val time: String, val missing: String, val image: String)
private val recipeCards = listOf(
    RecipeCardData("Омлет с сыром", "10 мин", "не хватает ингредиентов: 2", "https://api.builder.io/api/v1/image/assets/TEMP/8c3e9b2ad26453ebc45940e2f93a01f4bfec5446?width=160"),
    RecipeCardData("Картофель с сыром в духовке", "40 мин", "не хватает ингредиентов: 2", "https://api.builder.io/api/v1/image/assets/TEMP/69a567a3162b1473d5de4acae6459294fa5e8a7c?width=160"),
    RecipeCardData("Драники", "20 мин", "не хватает ингредиентов: 2", "https://api.builder.io/api/v1/image/assets/TEMP/64cab083eb788d79dc4cd73fa5b6b404c8bdb164?width=160"),
    RecipeCardData("Сырники", "25 мин", "не хватает ингредиентов: 3", "https://api.builder.io/api/v1/image/assets/TEMP/f3cec889ca6dc88d2d27cf524068ac36a8124dcc?width=160")
)

@Composable
private fun RecipeListCard(recipe: RecipeCardData, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PolkaColors.white)
            .clickable(onClick = onClick).padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        AsyncImage(
            model = recipe.image,
            contentDescription = recipe.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.size(80.dp).clip(RoundedCornerShape(12.dp))
        )
        Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
            Text(recipe.name, fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color(0xFF111827), maxLines = 1, overflow = TextOverflow.Ellipsis)
            Row {
                Text("${recipe.time} · ", fontSize = 12.sp, color = Color(0xFF6B7280))
                Text(recipe.missing, fontSize = 12.sp, color = Color(0xFFEF4444), maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Icon(Icons.Default.ChevronRight, null, tint = Color(0xFFBFC9BE))
    }
}

@Composable
fun FavoritesScreen(empty: Boolean = false, onRecipe: () -> Unit = {}) {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Избранное", Modifier.padding(horizontal = PolkaDimens.pagePadding, vertical = 8.dp))
        if (empty) {
            EmptyState(
                modifier = Modifier.weight(1f),
                icon = { Icon(Icons.Default.Bookmark, null, tint = PolkaColors.green, modifier = Modifier.size(36.dp)) },
                title = null,
                description = "В избранном пока ничего нет.\nСохраняйте понравившиеся блюда,\nчтобы они всегда были под рукой."
            )
        } else {
            LazyColumn(
                Modifier.weight(1f),
                contentPadding = PaddingValues(horizontal = PolkaDimens.pagePadding, vertical = 4.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) { item { RecipeListCard(RecipeCardData("Омлет с сыром", "10 мин", "не хватает: 2", "https://api.builder.io/api/v1/image/assets/TEMP/8c3e9b2ad26453ebc45940e2f93a01f4bfec5446?width=160"), onRecipe) } }
        }
    }
}

@Composable
fun EmptyPickScreen() {
    EmptyState(
        modifier = Modifier.fillMaxSize(),
        icon = { Icon(Icons.Default.Restaurant, null, tint = PolkaColors.green, modifier = Modifier.size(36.dp)) },
        title = null,
        description = "Продукты ещё не добавлены.\nУкажите, что у вас есть в холодильнике,\nи мы подберём подходящие рецепты."
    )
}

@Composable
private fun EmptyState(
    modifier: Modifier = Modifier,
    icon: @Composable () -> Unit,
    title: String?,
    description: String
) {
    Column(
        modifier.fillMaxWidth().padding(horizontal = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Box(Modifier.size(112.dp).clip(CircleShape).background(PolkaColors.mint), Alignment.Center) { icon() }
        Spacer(Modifier.height(24.dp))
        if (title != null) {
            Text(title, color = PolkaColors.muted, fontSize = 16.sp, fontWeight = FontWeight.Medium, textAlign = TextAlign.Center)
            Spacer(Modifier.height(5.dp))
        }
        Text(description, modifier = Modifier.widthIn(max = 280.dp), color = PolkaColors.muted, fontSize = 14.sp, lineHeight = 22.75.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun StatisticsScreen() {
    Column(Modifier.fillMaxSize()) {
        ScreenTitle("Статистика", Modifier.padding(horizontal = PolkaDimens.pagePadding, vertical = 4.dp))
        Row(
            Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard("4", "рецептов найдено", Modifier.weight(1f))
            StatCard("1", "рецептов\nприготовлено", Modifier.weight(1f))
        }
        Text(
            "Нажмите «Приготовлено» в карточке рецепта, и\nсчетчик вырастет.",
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 20.dp),
            color = PolkaColors.text, fontSize = 12.sp, lineHeight = 19.5.sp, textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatCard(value: String, label: String, modifier: Modifier = Modifier) {
    Column(
        modifier.heightIn(min = 108.dp).clip(RoundedCornerShape(16.dp)).background(PolkaColors.white)
            .then(modifier).padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(value, color = PolkaColors.darkGreen, fontSize = 36.sp, lineHeight = 40.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(4.dp))
        Text(label, color = PolkaColors.text, fontSize = 12.sp, lineHeight = 15.sp, textAlign = TextAlign.Center)
    }
}

@Composable
fun ProfileScreen(onLogin: () -> Unit = {}) {
    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = PolkaDimens.pagePadding),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        ScreenTitle("Профиль", Modifier.padding(vertical = 4.dp))
        Row(
            Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PolkaColors.white).padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                Box(Modifier.size(56.dp).clip(CircleShape).background(PolkaColors.mint), Alignment.Center) {
                    Text("O", color = PolkaColors.darkGreen, fontSize = 24.sp, fontWeight = FontWeight.Bold)
                }
                Column {
                    Text("Olga", color = PolkaColors.ink, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    Text("olga@mail.ru", color = PolkaColors.text, fontSize = 14.sp)
                }
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Edit, "Редактировать профиль", tint = PolkaColors.text) }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(16.dp)).background(PolkaColors.mint.copy(alpha = .7f)).padding(15.dp)) {
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Icon(Icons.Default.Star, null, tint = PolkaColors.darkGreen)
                    Text("Полка Premium", color = PolkaColors.darkGreen, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                }
                Text("Акция", color = PolkaColors.darkGreen, fontSize = 11.sp, modifier = Modifier.clip(CircleShape).background(PolkaColors.white.copy(alpha = .8f)).padding(horizontal = 10.dp, vertical = 2.dp))
            }
            Spacer(Modifier.height(7.dp))
            Text("Расширенные фильтры и ввод продуктов по фото · 99 ₽ в месяц.", color = PolkaColors.text, fontSize = 14.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(10.dp))
            TextButton(onClick = {}, colors = ButtonDefaults.textButtonColors(containerColor = PolkaColors.white, contentColor = PolkaColors.darkGreen), shape = RoundedCornerShape(12.dp)) {
                Text("Узнать больше  →", fontWeight = FontWeight.SemiBold)
            }
        }
        Button(
            onClick = onLogin,
            modifier = Modifier.fillMaxWidth().padding(top = 6.dp).height(48.dp),
            shape = RoundedCornerShape(12.dp),
            colors = ButtonDefaults.buttonColors(containerColor = PolkaColors.paleRed.copy(alpha = .6f), contentColor = PolkaColors.red)
        ) {
            Icon(Icons.Default.Logout, null, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(8.dp))
            Text("Выйти из аккаунта", fontWeight = FontWeight.SemiBold)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun IngredientPickerScreen() {
    var input by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf(listOf("яйца", "сыр", "картофель")) }
    val frequent = listOf("молоко", "помидоры", "огурцы", "лук", "макароны", "творог")
    Column(Modifier.fillMaxSize()) {
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp)) {
            Text("Что есть дома?", style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.height(5.dp))
            Text("Добавьте продукты, а мы подберем, что из них приготовить.", color = Color(0xFF666666), fontSize = 14.sp, lineHeight = 19.sp)
            Spacer(Modifier.height(16.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                OutlinedTextField(input, { input = it }, modifier = Modifier.weight(1f).height(56.dp), placeholder = { Text("Например, яйца") }, shape = RoundedCornerShape(12.dp), singleLine = true)
                FilledIconButton(onClick = { if (input.isNotBlank()) { selected = selected + input.trim(); input = "" } }, modifier = Modifier.size(48.dp), shape = CircleShape) {
                    Icon(Icons.Default.Add, "Добавить продукт")
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Уже добавлено", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                selected.forEach { IngredientChip(it, true) { selected = selected - it } }
            }
            Spacer(Modifier.height(20.dp))
            Text("Часто добавляют", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                frequent.filterNot { it in selected }.forEach { IngredientChip(it, false) { selected = selected + it } }
            }
            Spacer(Modifier.height(30.dp))
            Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
                Text("Подобрать рецепты", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
            }
            Spacer(Modifier.height(16.dp))
        }
        PolkaBottomBar(PolkaTab.PICK) {}
    }
}

@Composable
private fun IngredientChip(label: String, selected: Boolean, onClick: () -> Unit) {
    AssistChip(
        onClick = onClick,
        label = { Text(label, fontSize = 14.sp) },
        trailingIcon = { Icon(if (selected) Icons.Default.Close else Icons.Default.Add, null, modifier = Modifier.size(14.dp)) },
        shape = CircleShape,
        border = BorderStroke(1.dp, if (selected) PolkaColors.green else Color(0xFFBFC9BE).copy(alpha = .7f)),
        colors = AssistChipDefaults.assistChipColors(
            containerColor = if (selected) PolkaColors.mintBadge else PolkaColors.white,
            labelColor = if (selected) PolkaColors.green else PolkaColors.ink,
            trailingIconContentColor = PolkaColors.green
        )
    )
}

@Composable
fun ShoppingListScreen(empty: Boolean = false) {
    if (empty) {
        Column(Modifier.fillMaxSize()) {
            ScreenTitle("Список покупок", Modifier.padding(horizontal = 16.dp, vertical = 8.dp))
            EmptyState(
                modifier = Modifier.weight(1f),
                icon = { Icon(Icons.Default.ShoppingCart, null, tint = PolkaColors.darkGreen, modifier = Modifier.size(38.dp)) },
                title = "Ваш список покупок пуст.",
                description = "Добавляйте недостающие продукты из\nрецептов, чтобы не забыть купить их в\nмагазине."
            )
        }
        return
    }
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 16.dp, vertical = 4.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
            ScreenTitle("Список покупок", Modifier.weight(1f))
            Text("3 товара", color = PolkaColors.green, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clip(CircleShape).background(PolkaColors.mint).padding(horizontal = 10.dp, vertical = 3.dp))
        }
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PolkaColors.white).padding(12.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            Column {
                Text("Куплено 1 из 3", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                Text("Для рецептов на ужин", color = Color(0xFF6F7A70), fontSize = 12.sp)
            }
            TextButton(onClick = {}) { Text("Очистить", fontSize = 12.sp) }
        }
        Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PolkaColors.white)) {
            ShoppingRow("молоко", "1 л", true)
            HorizontalDivider(color = PolkaColors.border)
            ShoppingRow("картофель", "1 кг", false)
            HorizontalDivider(color = PolkaColors.border)
            ShoppingRow("сахар", "1 кг", false)
        }
    }
}

@Composable
private fun ShoppingRow(name: String, amount: String, checked: Boolean) {
    Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 14.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(14.dp)) {
            Checkbox(checked = checked, onCheckedChange = {}, modifier = Modifier.size(20.dp), colors = CheckboxDefaults.colors(checkedColor = PolkaColors.green))
            Text(name, fontSize = 16.sp, color = PolkaColors.ink)
        }
        Text(amount, modifier = Modifier.clip(RoundedCornerShape(6.dp)).background(Color(0xFFF3F4F0)).padding(horizontal = 8.dp, vertical = 2.dp), color = Color(0xFF6F7A70), fontSize = 11.sp)
    }
}

@Composable
fun RecipeScreen(onBack: () -> Unit = {}) {
    Column(Modifier.fillMaxSize()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            TextButton(onClick = onBack, contentPadding = PaddingValues(0.dp)) {
                Icon(Icons.Default.ArrowBack, null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(6.dp))
                Text("К списку")
            }
            IconButton(onClick = {}) { Icon(Icons.Default.Star, "Поделиться", tint = PolkaColors.text) }
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(horizontal = 16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Column(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PolkaColors.white)) {
                AsyncImage(
                    model = "https://api.builder.io/api/v1/image/assets/TEMP/ddc590ade87717fff9179a88d62a81802f7a3f14?width=712",
                    contentDescription = "Омлет с сыром на чугунной сковороде",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxWidth().height(200.dp)
                )
                Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(16.dp)) {
                    Column {
                        Text("Омлет с сыром", fontSize = 18.sp, fontWeight = FontWeight.Bold)
                        Text("◷  10 мин  ·  1 порция", color = PolkaColors.text, fontSize = 14.sp)
                    }
                    HorizontalDivider(color = PolkaColors.border)
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Ингредиенты", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                            Text("2 из 4 есть", modifier = Modifier.clip(CircleShape).background(Color(0xFFEDEEEB)).padding(horizontal = 8.dp, vertical = 2.dp), fontSize = 11.sp)
                        }
                        listOf("Яйца" to true, "Молоко" to false, "Сыр" to true, "Соль" to false).forEach { (name, available) ->
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text(name, fontSize = 14.sp)
                                Text(if (available) "✓ в наличии" else "× отсутствует", color = if (available) PolkaColors.darkGreen else PolkaColors.red, fontSize = 11.sp)
                            }
                        }
                    }
                    HorizontalDivider(color = PolkaColors.border)
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text("Шаги приготовления", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
                        listOf("Взбейте яйца с молоком и солью.", "Вылейте на разогретую сковороду.", "Посыпьте сыром и накройте крышкой на несколько минут.").forEachIndexed { index, step ->
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.Top) {
                                Box(Modifier.size(24.dp).clip(CircleShape).background(PolkaColors.mint), Alignment.Center) {
                                    Text("${index + 1}", color = PolkaColors.darkGreen, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                                Text(step, modifier = Modifier.weight(1f), fontSize = 14.sp, lineHeight = 19.sp)
                            }
                        }
                    }
                    Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("✓  Приготовлено") }
                    OutlinedButton(onClick = {}, modifier = Modifier.fillMaxWidth().height(48.dp), shape = RoundedCornerShape(12.dp)) { Text("＋  Добавить продукты в список покупок") }
                }
            }
        }
        PolkaBottomBar(PolkaTab.PICK) {}
    }
}

@Composable
fun LoginScreen(onRegister: () -> Unit = {}) {
    AuthScreen(
        title = "С возвращением!",
        subtitle = "Войдите, чтобы сохранять рецепты и списки покупок.",
        isRegistration = false,
        onSwitch = onRegister
    )
}

@Composable
fun RegistrationScreen(onLogin: () -> Unit = {}) {
    AuthScreen(
        title = "Создайте аккаунт",
        subtitle = "Это бесплатно. Рецепты и покупки сохранятся на всех ваших устройствах.",
        isRegistration = true,
        onSwitch = onLogin
    )
}

@Composable
private fun AuthScreen(title: String, subtitle: String, isRegistration: Boolean, onSwitch: () -> Unit) {
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var showPassword by remember { mutableStateOf(false) }
    Column(
        Modifier.fillMaxSize().background(PolkaColors.canvasAlt).verticalScroll(rememberScrollState()).padding(horizontal = 32.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text("◢ Полка", modifier = Modifier.clip(CircleShape).background(PolkaColors.mint).padding(horizontal = 12.dp, vertical = 6.dp), color = PolkaColors.green, fontSize = 18.sp, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(32.dp))
        Text(title, fontSize = 24.sp, lineHeight = 32.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(8.dp))
        Text(subtitle, modifier = Modifier.widthIn(max = 290.dp), color = PolkaColors.text, fontSize = 14.sp, lineHeight = 20.sp, textAlign = TextAlign.Center)
        Spacer(Modifier.height(24.dp))
        Row(Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(PolkaColors.mintBadge).padding(4.dp)) {
            AuthTab("Вход", selected = !isRegistration, modifier = Modifier.weight(1f)) { if (isRegistration) onSwitch() }
            AuthTab("Регистрация", selected = isRegistration, modifier = Modifier.weight(1f)) { if (!isRegistration) onSwitch() }
        }
        Spacer(Modifier.height(24.dp))
        if (isRegistration) AuthField("Имя", name, { name = it }, "Как к вам обращаться")
        Spacer(Modifier.height(16.dp))
        AuthField("Электронная почта", email, { email = it }, "name@mail.ru")
        Spacer(Modifier.height(16.dp))
        AuthField("Пароль", password, { password = it }, if (isRegistration) "Не менее 6 символов" else "Не менее 6 символов", password = true, showPassword = showPassword, onTogglePassword = { showPassword = !showPassword })
        Spacer(Modifier.height(24.dp))
        Button(onClick = {}, modifier = Modifier.fillMaxWidth().height(50.dp), shape = RoundedCornerShape(12.dp)) {
            Text(if (isRegistration) "Зарегистрироваться" else "Войти", fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }
        if (!isRegistration) TextButton(onClick = {}) { Text("Продолжить без регистрации", color = PolkaColors.green) }
    }
}

@Composable
private fun AuthTab(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Surface(onClick = onClick, modifier = modifier, shape = RoundedCornerShape(8.dp), color = if (selected) PolkaColors.green else Color.Transparent) {
        Text(label, Modifier.padding(vertical = 8.dp), textAlign = TextAlign.Center, color = if (selected) PolkaColors.white else PolkaColors.green, fontSize = 14.sp, fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium)
    }
}

@Composable
private fun AuthField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    password: Boolean = false,
    showPassword: Boolean = false,
    onTogglePassword: () -> Unit = {}
) {
    Column(Modifier.fillMaxWidth(), verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(label, Modifier.padding(horizontal = 4.dp), color = Color(0xFF72796F), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            placeholder = { Text(placeholder, fontSize = 14.sp, color = Color(0xFF8E938B)) },
            singleLine = true,
            shape = RoundedCornerShape(12.dp),
            visualTransformation = if (password && !showPassword) PasswordVisualTransformation() else VisualTransformation.None,
            trailingIcon = if (password) ({
                IconButton(onClick = onTogglePassword) {
                    Icon(if (showPassword) Icons.Default.VisibilityOff else Icons.Default.Visibility, "Показать пароль", tint = Color(0xFF72796F))
                }
            }) else null
        )
    }
}

