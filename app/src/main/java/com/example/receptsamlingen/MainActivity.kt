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
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import com.example.receptsamlingen.data.UserPreferences
import com.example.receptsamlingen.ui.screens.WelcomeScreen
import com.example.receptsamlingen.ui.screens.NameScreen
import com.example.receptsamlingen.ui.screens.GreetingScreen
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.first
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch


@kotlinx.serialization.Serializable
data object Welcome

@kotlinx.serialization.Serializable
data object Name

@kotlinx.serialization.Serializable
data class Greeting(
    val userName: String,
    val hasVisited: Boolean
)

@Composable
fun AppStart(
    userPreferences: UserPreferences
) {
    var userName by remember { mutableStateOf<String?>(null) }
    var isLoaded by remember { mutableStateOf(false) }
    var hasVisited by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        userName = userPreferences.userName.first()
        hasVisited = userPreferences.hasVisited.first()
        isLoaded = true
    }

    if (!isLoaded) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator(
                color = Color(0xFF71866A)
            )
        }
    } else {
        val navController = rememberNavController()

        val startDestination = if (userName.isNullOrBlank()) {
            Welcome
        } else {
            Greeting(userName!!, hasVisited)
        }
        val scope = rememberCoroutineScope()

        NavHost(
            navController = navController,
            startDestination = startDestination
        ) {
            composable<Welcome> {
                WelcomeScreen(
                    onGetStarted = {
                        navController.navigate(Name)
                    }
                )
            }

            composable<Name> {
                NameScreen(
                    onSaveName = { name ->
                        scope.launch {
                            userPreferences.saveUserName(name)
                            userName = name

                            navController.navigate(Greeting(name, false)){
                                popUpTo<Welcome> { inclusive = true }
                            }
                        }
                    },
                    onBack = {
                        navController.popBackStack()
                    }
                )
            }

            composable<Greeting> { backStackEntry ->
                val route = backStackEntry.toRoute<Greeting>()

                GreetingScreen(
                    userName = route.userName,
                    hasVisited = route.hasVisited,
                    onFinished = {
                        scope.launch {
                            userPreferences.saveVisited()

                            navController.navigate(RecipeList) {
                                popUpTo(0) { inclusive = true }
                            }
                        }
                    }
                )
            }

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

                val userPreferences = remember {
                    UserPreferences(applicationContext)
                }

                AppStart(
                    userPreferences = userPreferences
                )
            }
        }
    }
}
