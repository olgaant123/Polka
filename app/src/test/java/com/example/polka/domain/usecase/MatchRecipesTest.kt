package com.example.polka.domain.usecase

import com.example.polka.domain.model.Ingredient
import com.example.polka.domain.model.Recipe
import com.example.polka.domain.model.RecipeIngredient
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class MatchRecipesTest {

    private val matchRecipes = MatchRecipes()

    private var nextId = 1L
    private fun ing(name: String) = Ingredient(nextId++, name)

    /** recipe(1, 15, "яйцо" to true, "молоко" to false) */
    private fun recipe(id: Long, minutes: Int, vararg ingredients: Pair<String, Boolean>) =
        Recipe(
            id = id,
            name = "Рецепт $id",
            imageUrl = null,
            minutes = minutes,
            servings = 1,
            ingredients = ingredients.map { (name, essential) ->
                RecipeIngredient(ingredient = ing(name), amount = "1", isEssential = essential)
            },
        )

    @Test
    fun `пустая кладовая - пустая выдача`() {
        val recipes = listOf(recipe(1, 15, "яйцо" to true))
        assertTrue(matchRecipes(recipes, emptySet()).isEmpty())
    }

    @Test
    fun `частичное совпадение - рецепт попадает с недостающими`() {
        val recipes = listOf(
            recipe(1, 15, "яйцо" to true, "помидор" to true, "молоко" to false),
        )
        val result = matchRecipes(recipes, setOf("яйцо"))

        assertEquals(1, result.size)
        assertEquals(listOf("помидор", "молоко"), result[0].missing.map { it.name })
        assertEquals(1, result[0].presentCount)
    }

    @Test
    fun `нет ни одного совпадения - рецепт отсечён`() {
        val recipes = listOf(
            recipe(1, 15, "яйцо" to true, "помидор" to true),
        )
        assertTrue(matchRecipes(recipes, setOf("огурец")).isEmpty())
    }

    @Test
    fun `недостающие essential не мешают выдаче и попадают в missing`() {
        val recipes = listOf(
            recipe(1, 10, "яйцо" to true, "хлеб" to true),
        )
        val result = matchRecipes(recipes, setOf("яйцо"))

        assertEquals(1, result.size)
        assertEquals(listOf("хлеб"), result[0].missing.map { it.name })
    }

    @Test
    fun `нормализация кладовой - регистр и лишние пробелы не важны`() {
        val recipes = listOf(recipe(1, 15, "яйцо" to true))
        val result = matchRecipes(recipes, setOf("  ЯЙЦО "))
        assertEquals(1, result.size)
    }

    @Test
    fun `фильтр по времени - длинный рецепт отсекается`() {
        val recipes = listOf(
            recipe(1, 15, "яйцо" to true),
            recipe(2, 60, "яйцо" to true),
        )
        val result = matchRecipes(recipes, setOf("яйцо"), maxMinutes = 30)
        assertEquals(listOf(1L), result.map { it.recipe.id })
    }

    @Test
    fun `сортировка - сначала рецепты с меньшим числом недостающих`() {
        val recipes = listOf(
            recipe(1, 20, "яйцо" to true, "хлеб" to true, "масло" to true),
            recipe(2, 15, "яйцо" to true, "молоко" to false),
            recipe(3, 40, "яйцо" to true, "творог" to true, "мука" to true, "сахар" to true),
        )
        val result = matchRecipes(recipes, setOf("яйцо"))
        assertEquals(listOf(2L, 1L, 3L), result.map { it.recipe.id })
    }
}
