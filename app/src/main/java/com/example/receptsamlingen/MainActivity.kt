
package com.example.receptsamlingen

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.SideEffect
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import androidx.core.view.WindowInsetsControllerCompat
import com.example.receptsamlingen.ui.theme.ReceptsamlingenTheme

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            ReceptsamlingenTheme {
                val darkTheme = isSystemInDarkTheme()

                SideEffect {
                    WindowInsetsControllerCompat(
                        window,
                        window.decorView
                    ).apply {
                        isAppearanceLightStatusBars = !darkTheme
                        isAppearanceLightNavigationBars = !darkTheme
                    }
                }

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
