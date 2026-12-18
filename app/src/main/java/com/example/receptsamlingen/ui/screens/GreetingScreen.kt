
package com.example.receptsamlingen.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.receptsamlingen.R
import com.example.receptsamlingen.ui.theme.HappyMonkey
import com.example.receptsamlingen.ui.theme.Paprika
import kotlinx.coroutines.delay

@Composable
fun GreetingScreen(
    userName: String,
    hasVisited: Boolean,
    onFinished: () -> Unit
) {
    var visible by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        visible = true
        delay(2200)
        visible = false
        delay(500)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8EF)),
        contentAlignment = Alignment.Center
    ) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(),
            exit = fadeOut()
        ) {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Image(
                    painter = painterResource(R.drawable.recipe_logo_icon),
                    contentDescription = "Receptsamlingen",
                    modifier = Modifier.size(150.dp)
                )

                Spacer(modifier = Modifier.height(28.dp))

                Text(
                    text = if (hasVisited) {
                        "Välkommen tillbaka\n$userName!"
                    } else {
                        "Välkommen, $userName!"
                    },
                    fontFamily = Paprika,
                    fontSize = 25.sp,
                    lineHeight = 42.sp,
                    color = Color(0xFF354C3B),
                    textAlign = TextAlign.Center
                )
            }
        }
    }
}
