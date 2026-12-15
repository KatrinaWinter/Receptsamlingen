package com.example.receptsamlingen

data class ImportedRecipe(
    val name: String,
    val imageUrl: String,
    val minutes: Int,
    val isTimeEstimateOver: Boolean = false,
    val sourceUrl: String
)