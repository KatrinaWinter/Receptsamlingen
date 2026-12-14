package com.example.receptsamlingen

import kotlinx.serialization.Serializable

@Serializable
data object RecipeList

@Serializable
data class RecipeDetail(
    val recipeId: Int
)