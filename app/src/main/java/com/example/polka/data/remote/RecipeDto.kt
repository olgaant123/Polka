// data/remote/RecipeDto.kt
package com.example.polka.data.remote

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class IngredientDto(
    val name: String,
    val amount: String,
    val essential: Boolean = true,
)

@Serializable
data class RecipeDto(
    val id: Long,
    val name: String,
    @SerialName("image_url") val imageUrl: String?,
    val minutes: Int,
    val servings: Int,
    val ingredients: List<IngredientDto>,
    val steps: List<String>,
)
