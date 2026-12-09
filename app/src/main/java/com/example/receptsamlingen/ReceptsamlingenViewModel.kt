package com.example.receptsamlingen

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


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

    fun addRecipe(
        name: String,
        minutes: Int,
        url: String,
        imageUrl: String) {
        if (name.isBlank() || minutes <= 0 || url.isBlank()) return

        viewModelScope.launch {
            dao.insert(
                Recipe(
                    name = name.trim(),
                    minutes = minutes,
                    url = url.trim(),
                    imageUrl = imageUrl.trim()
                )
            )
        }
    }

    fun deleteRecipe(recipe: Recipe) {
        viewModelScope.launch {
            dao.delete(recipe)
        }
    }
}