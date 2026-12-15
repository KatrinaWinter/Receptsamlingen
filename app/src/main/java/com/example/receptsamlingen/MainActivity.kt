package com.example.receptsamlingen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.receptsamlingen.ui.theme.ReceptsamlingenTheme


class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            ReceptsamlingenTheme {
                val navController = rememberNavController()

                NavHost(
                    navController = navController,
                    startDestination = RecipeList
                ) {
                    composable<RecipeList> {
                        ReceptsamlingenScreen(
                            navController = navController
                        )
                    }

                    composable<RecipeDetail> { backStackEntry ->
                        val route = backStackEntry.toRoute<RecipeDetail>()

                        RecipeDetailScreen(
                            recipeId = route.recipeId,
                            onBack = {
                                navController.popBackStack()
                            }
                        )
                    }
                }
            }
        }
    }
}