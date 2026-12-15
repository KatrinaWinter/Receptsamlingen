package com.example.receptsamlingen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.Flow


// ViewModeln äger listan
class ReceptsamlingenViewModel(application: Application) :
    AndroidViewModel(application) {

    private val dao = RecipeDatabase.get(application).recipeDao()
    val recipes: StateFlow <List<Recipe>> = dao.getAll()
        .stateIn(
            viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    // Lägg till recept från webben
    fun addWebRecipe(
        name: String,
        minutes: Int,
        url: String,
        imageUrl: String,
        category: String
    ) {
        if (name.isBlank() || minutes <= 0 || url.isBlank()) return

        viewModelScope.launch {
            dao.insert(
                Recipe(
                    name = name.trim(),
                    minutes = minutes,
                    url = url.trim(),
                    imageUrl = imageUrl.trim(),
                    category = category
                )
            )
        }
    }

    // Lägg till manuellt recept
    fun addManualRecipe(
        name: String,
        minutes: Int,
        ingredients: String,
        instructions: String,
        imageUrl: String,
        category: String
    ) {
        if (
            name.isBlank() ||
            minutes <= 0 ||
            ingredients.isBlank() ||
            instructions.isBlank()
        ) return

        viewModelScope.launch {
            dao.insert(
                Recipe(
                    name = name.trim(),
                    minutes = minutes,
                    url = "",
                    imageUrl = imageUrl.trim(),
                    ingredients = ingredients.trim(),
                    instructions = instructions.trim(),
                    category = category
                )
            )
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            dao.delete(recipe)
        }
    }

    fun updateRecipe(recipe: Recipe) {
        viewModelScope.launch {
            dao.update(recipe)
        }
    }

    fun getRecipeById(recipeId: Int): Flow<Recipe?> {
        return dao.getById(recipeId)
    }

    fun toggleFavorite(recipe: Recipe) {
        viewModelScope.launch {
            dao.update(
                recipe.copy(isFavorite = !recipe.isFavorite)
            )
        }
    }
}