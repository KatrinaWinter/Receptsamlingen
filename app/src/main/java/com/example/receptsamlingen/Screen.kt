package com.example.receptsamlingen

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.IconButton
import androidx.compose.ui.Alignment
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel


// kortets: fält och delete

@Composable
fun RecipeRow(
    name: String,
    minutes: Int,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🍽️",
                fontSize = 26.sp
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = name,
                    color = Color(0xFF354C3B),
                    fontWeight = FontWeight.SemiBold,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = "Tillagningstid: $minutes min",
                    color = Color(0xFF71866A),
                    style = MaterialTheme.typography.bodySmall
                )
            }

            IconButton(onClick = onDelete) {
                Text(
                    text = "🗑️",
                    fontSize = 20.sp
                )
            }
        }
    }
}




// Skärmen: fält, knapp och lista

@Composable
fun ReceptsamlingenScreen(
    viewModel: ReceptsamlingenViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }

    val cream = Color(0xFFFFF8EF)
    val sage = Color(0xFF71866A)
    val darkGreen = Color(0xFF354C3B)
    val orange = Color(0xFFE89A57)

    val recipeMinutes = minutes.toIntOrNull()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(cream)
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "🍃",
                fontSize = 36.sp
            )

            Spacer(modifier = Modifier.width(12.dp))

            Column {
                Text(
                    text = "Min receptbok",
                    style = MaterialTheme.typography.headlineMedium,
                    color = darkGreen,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Samla dina favoritrecept",
                    color = sage,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        // Add recipe card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 3.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Lägg till ett recept ✨",
                    style = MaterialTheme.typography.titleLarge,
                    color = darkGreen,
                    fontWeight = FontWeight.SemiBold
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Vad heter receptet?") },
                    placeholder = { Text("T.ex. Pannkakor") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = sage,
                        focusedLabelColor = sage
                    )
                )

                OutlinedTextField(
                    value = minutes,
                    onValueChange = { minutes = it },
                    label = { Text("Tillagningstid (min)") },
                    placeholder = { Text("T.ex. 30") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = sage,
                        focusedLabelColor = sage
                    )
                )

                Button(
                    onClick = {
                        if (recipeMinutes != null && name.isNotBlank()) {
                            viewModel.addRecipe(name, recipeMinutes)
                            name = ""
                            minutes = ""
                        }
                    },
                    enabled = name.isNotBlank() &&
                            recipeMinutes != null &&
                            recipeMinutes > 0,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = sage
                    )
                ) {
                    Text(
                        text = "＋  Spara recept",
                        fontSize = 16.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        // Recipe list heading
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Mina recept",
                style = MaterialTheme.typography.titleLarge,
                color = darkGreen,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = "${recipes.size} recept",
                color = sage,
                style = MaterialTheme.typography.bodyMedium
            )
        }

        // Recipe list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (recipes.isEmpty()) {
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = Color.White
                        )
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(28.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text("🥗", fontSize = 40.sp)

                            Spacer(modifier = Modifier.height(10.dp))

                            Text(
                                text = "Din receptbok är tom",
                                color = darkGreen,
                                fontWeight = FontWeight.SemiBold
                            )

                            Text(
                                text = "Lägg till ditt första favoritrecept!",
                                color = sage,
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                }
            } else {
                items(
                    items = recipes,
                    key = { recipe -> recipe.id }
                ) { recipe ->
                    RecipeRow(
                        name = recipe.name,
                        minutes = recipe.minutes,
                        onDelete = {
                            viewModel.deleteRecipe(recipe)
                        }
                    )
                }
            }
        }
    }
}
