package com.example.receptsamlingen

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.draw.clip
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.Alignment
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.background
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith

@Composable
fun RecipeDetailScreen(
    recipeId: Int,
    onBack: () -> Unit,
    viewModel: ReceptsamlingenViewModel = viewModel()
) {
    val recipe by viewModel.getRecipeById(recipeId)
        .collectAsStateWithLifecycle(initialValue = null)
    var isEditing by remember { mutableStateOf(false) }

    var name by remember(recipe?.id) {
        mutableStateOf(recipe?.name.orEmpty())
    }

    var minutes by remember(recipe?.id) {
        mutableStateOf(recipe?.minutes?.toString().orEmpty())
    }

    var ingredients by remember(recipe?.id) {
        mutableStateOf(recipe?.ingredients.orEmpty())
    }

    var instructions by remember(recipe?.id) {
        mutableStateOf(recipe?.instructions.orEmpty())
    }

    var imageUrl by remember(recipe?.id) {
        mutableStateOf(recipe?.imageUrl.orEmpty())
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8EF))
            .verticalScroll(rememberScrollState())
            .safeDrawingPadding()
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {

        TextButton(onClick = onBack) {
            Text("← Tillbaka till recepten")
        }

        if (recipe != null) {
            if (recipe!!.imageUrl.isNotBlank()) {
                AsyncImage(
                    model = recipe!!.imageUrl,
                    contentDescription = "Bild på ${recipe!!.name}",
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(220.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color(0xFFE7EDE3)),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("\uD83D\uDCDC", fontSize = 42.sp)
                        Text(
                            text = "Ingen bild tillagd",
                            color = Color(0xFF71866A)
                        )
                    }
                }
            }

            AnimatedContent(
                targetState = isEditing,
                transitionSpec = {
                    (expandVertically(
                        expandFrom = Alignment.Top
                    ) + fadeIn()) togetherWith
                            (shrinkVertically(
                                shrinkTowards = Alignment.Top
                            ) + fadeOut())
                },
                contentAlignment = Alignment.TopStart,
                label = "RecipeEditAnimation"
            ) { editing ->

                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {

                    if (editing) {

                        Text(
                            text = "Redigera recept",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF354C3B)
                        )

                        OutlinedTextField(
                            value = name,
                            onValueChange = { name = it },
                            label = { Text("Receptnamn") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = minutes,
                            onValueChange = { minutes = it },
                            label = { Text("Tillagningstid (min)") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        OutlinedTextField(
                            value = ingredients,
                            onValueChange = { ingredients = it },
                            label = { Text("Ingredienser") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 4
                        )

                        OutlinedTextField(
                            value = instructions,
                            onValueChange = { instructions = it },
                            label = { Text("Instruktioner") },
                            modifier = Modifier.fillMaxWidth(),
                            minLines = 5
                        )

                        OutlinedTextField(
                            value = imageUrl,
                            onValueChange = { imageUrl = it },
                            label = { Text("Bildadress") },
                            modifier = Modifier.fillMaxWidth()
                        )

                        Button(
                            onClick = {
                                val newMinutes = minutes.toIntOrNull()

                                if (name.isNotBlank() &&
                                    newMinutes != null &&
                                    newMinutes > 0
                                ) {
                                    viewModel.updateRecipe(
                                        recipe!!.copy(
                                            name = name.trim(),
                                            minutes = newMinutes,
                                            ingredients = ingredients.trim(),
                                            instructions = instructions.trim(),
                                            imageUrl = imageUrl.trim()
                                        )
                                    )

                                    isEditing = false
                                }
                            },
                            enabled = name.isNotBlank() &&
                                    minutes.toIntOrNull()?.let { it > 0 } == true,
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF71866A),
                                contentColor = Color.White
                            )
                        ) {
                            Text("Spara ändringar")
                        }

                        TextButton(
                            onClick = {
                                name = recipe!!.name
                                minutes = recipe!!.minutes.toString()
                                ingredients = recipe!!.ingredients
                                instructions = recipe!!.instructions
                                imageUrl = recipe!!.imageUrl
                                isEditing = false
                            }
                        ) {
                            Text("Avbryt")
                        }

                    } else {

                        Text(
                            text = recipe!!.name,
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color(0xFF354C3B)
                        )

                        Text(
                            text = "Tillagningstid: ${recipe!!.minutes} min",
                            color = Color(0xFF71866A)
                        )

                        HorizontalDivider()

                        Text(
                            text = "Ingredienser",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF354C3B)
                        )

                        Text(text = recipe!!.ingredients.ifBlank {
                            "Ingredienser finns i originalreceptet på webben."
                        })

                        HorizontalDivider()

                        Text(
                            text = "Gör så här",
                            style = MaterialTheme.typography.titleLarge,
                            color = Color(0xFF354C3B)
                        )

                        Text(text = recipe!!.instructions.ifBlank {
                            "Instruktionerna finns i originalreceptet på webben."
                        })

                        Button(
                            onClick = { isEditing = true },
                            modifier = Modifier.fillMaxWidth(),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = Color(0xFF71866A),
                                contentColor = Color.White
                            )
                        ) {
                            Text("✏️ Redigera recept")
                        }
                    }
                }
            }


        } else {
            Text("Hämtar recept...")
        }
    }
}



/* IconButton(onClick = onDelete) {
    Text(
        text = "🗑️",
        fontSize = 20.sp
    )
}*/