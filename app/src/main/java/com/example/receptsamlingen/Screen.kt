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
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.shrinkVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.ui.draw.clip
import coil.compose.AsyncImage
import androidx.compose.ui.layout.ContentScale
import coil.compose.AsyncImage
import androidx.compose.ui.draw.clip
import android.content.Intent
import android.net.Uri
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material3.HorizontalDivider


// kortets: fält och delete
@Composable
fun RecipeRow(
    name: String,
    minutes: Int,
    url: String,
    imageUrl: String,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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
            AsyncImage(
                model = imageUrl.takeIf { it.isNotBlank() },
                contentDescription = "Bild på $name",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop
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

                if (url.isNotBlank()) {
                    Text(
                        text = "Gå till recept ↗",
                        color = Color(0xFF78966F),
                        style = MaterialTheme.typography.bodySmall,
                        textDecoration = TextDecoration.Underline,
                        modifier = Modifier.clickable {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(url)
                            )
                            context.startActivity(intent)
                        }
                    )
                }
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
    var url by remember { mutableStateOf("") }
    var imageUrl by rememberSaveable { mutableStateOf("") }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var formMode by rememberSaveable { mutableStateOf<String?>(null) }

    var ingredients by rememberSaveable { mutableStateOf("") }
    var instructions by rememberSaveable { mutableStateOf("") }

    val cream = Color(0xFFFFF8EF)
    val sage = Color(0xFF71866A)
    val darkGreen = Color(0xFF354C3B)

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
            Text("🍃", fontSize = 36.sp)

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
                    color = sage
                )
            }
        }

        // Add recipe card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = Color.White
            ),
            elevation = CardDefaults.cardElevation(
                defaultElevation = 2.dp
            )
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {

                // Expand / collapse button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Lägg till ett recept ✨✨",
                            style = MaterialTheme.typography.titleLarge,
                            color = darkGreen,
                            fontWeight = FontWeight.SemiBold
                        )

                        Text(
                            text = "Spara ett nytt favoritrecept",
                            color = sage,
                            style = MaterialTheme.typography.bodySmall
                        )
                    }

                    IconButton(
                        onClick = {
                            isExpanded = !isExpanded
                            if (!isExpanded) {
                                formMode = null
                            }
                        }
                    ) {
                        Icon(
                            imageVector = if (isExpanded)
                                Icons.Default.Close
                            else
                                Icons.Default.Add,
                            contentDescription = if (isExpanded)
                                "Stäng formuläret"
                            else
                                "Lägg till recept",
                            tint = sage,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }

                // Expandable form

                AnimatedVisibility(
                    visible = isExpanded,
                    enter = expandVertically() + fadeIn(),
                    exit = shrinkVertically() + fadeOut()
                ) {
                    Column(
                        modifier = Modifier.animateContentSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        HorizontalDivider(color = cream)

                        AnimatedContent(
                            targetState = formMode,
                            transitionSpec = {
                                (fadeIn() + slideInVertically { it / 5 }) togetherWith
                                        (fadeOut() + slideOutVertically { -it / 5 })
                            },
                            label = "RecipeFormAnimation"
                        ) { mode ->

                            when (mode) {

                                // VAL AV INMATNINGSSÄTT
                                null -> {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        Row(
                                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            // Från webben
                                            Card(
                                                onClick = { formMode = "web" },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = cream
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement =
                                                        Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.Language,
                                                        contentDescription = null,
                                                        tint = sage,
                                                        modifier = Modifier.size(30.dp)
                                                    )

                                                    Text(
                                                        text = "Från webben",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = darkGreen
                                                    )

                                                    Text(
                                                        text = "Spara en länk till ett recept på nätet.",
                                                        color = sage,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }

                                            // Manuellt recept
                                            Card(
                                                onClick = { formMode = "manual" },
                                                modifier = Modifier.weight(1f),
                                                shape = RoundedCornerShape(16.dp),
                                                colors = CardDefaults.cardColors(
                                                    containerColor = cream
                                                )
                                            ) {
                                                Column(
                                                    modifier = Modifier.padding(12.dp),
                                                    verticalArrangement =
                                                        Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Default.MenuBook,
                                                        contentDescription = null,
                                                        tint = sage,
                                                        modifier = Modifier.size(30.dp)
                                                    )

                                                    Text(
                                                        text = "Manuellt recept",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = darkGreen
                                                    )

                                                    Text(
                                                        text = "Skriv in ingredienser och instruktioner själv.",
                                                        color = sage,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }
                                            }
                                        }
                                        Text(
                                            text = "Välj hur du vill lägga till ditt recept.",
                                            color = sage,
                                            style = MaterialTheme.typography.bodyMedium
                                        )
                                    }
                                }


                                // WEBBRECEPT
                                "web" -> {
                                    Column(
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        TextButton(
                                            onClick = { formMode = null }
                                        ) {
                                            Icon(
                                                Icons.Default.ArrowBack,
                                                contentDescription = null
                                            )
                                            Text("Tillbaka till valen")
                                        }

                                        Text(
                                            text = "Lägg till från webben",
                                            color = darkGreen,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        OutlinedTextField(
                                            value = name,
                                            onValueChange = { name = it },
                                            label = { Text("Receptnamn") },
                                            placeholder = { Text("T.ex. Pannkakor") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = minutes,
                                            onValueChange = { minutes = it },
                                            label = { Text("Tillagningstid (min)") },
                                            placeholder = { Text("T.ex. 30") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = url,
                                            onValueChange = { url = it },
                                            label = { Text("Webbadress") },
                                            placeholder = { Text("https://...") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = imageUrl,
                                            onValueChange = { imageUrl = it },
                                            label = { Text("Bildadress (URL)") },
                                            placeholder = {
                                                Text("Klistra in bildens webbadress")
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            shape = RoundedCornerShape(14.dp),
                                            singleLine = true
                                        )

                                        Button(
                                            onClick = {
                                                if (
                                                    recipeMinutes != null &&
                                                    recipeMinutes > 0 &&
                                                    name.isNotBlank() &&
                                                    url.isNotBlank()
                                                ) {
                                                    viewModel.addWebRecipe(
                                                        name,
                                                        recipeMinutes,
                                                        url,
                                                        imageUrl
                                                    )

                                                    name = ""
                                                    minutes = ""
                                                    url = ""
                                                    imageUrl = ""
                                                    formMode = null
                                                    isExpanded = false
                                                }
                                            },
                                            enabled = name.isNotBlank() &&
                                                    recipeMinutes != null &&
                                                    recipeMinutes > 0 &&
                                                    url.isNotBlank(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = sage
                                            )
                                        ) {
                                            Text("Spara recept")
                                        }
                                    }
                                }

                                // MANUELLT RECEPT
                                "manual" -> {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        TextButton(
                                            onClick = { formMode = null }
                                        ) {
                                            Icon(
                                                Icons.Default.ArrowBack,
                                                contentDescription = null
                                            )
                                            Text("Tillbaka till valen")
                                        }

                                        Text(
                                            text = "Skriv in ditt recept",
                                            color = darkGreen,
                                            style = MaterialTheme.typography.titleMedium
                                        )

                                        OutlinedTextField(
                                            value = name,
                                            onValueChange = { name = it },
                                            label = { Text("Receptnamn") },
                                            placeholder = { Text("T.ex. Mormors köttbullar") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = minutes,
                                            onValueChange = { minutes = it },
                                            label = { Text("Tillagningstid (min)") },
                                            placeholder = { Text("T.ex. 45") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = ingredients,
                                            onValueChange = { ingredients = it },
                                            label = { Text("Ingredienser") },
                                            placeholder = {
                                                Text("Skriv ingredienserna här...")
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 4,
                                            maxLines = 8,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = instructions,
                                            onValueChange = { instructions = it },
                                            label = { Text("Instruktioner") },
                                            placeholder = {
                                                Text("Beskriv hur receptet tillagas...")
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 5,
                                            maxLines = 10,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        OutlinedTextField(
                                            value = imageUrl,
                                            onValueChange = { imageUrl = it },
                                            label = { Text("Bildadress (valfritt)") },
                                            placeholder = {
                                                Text("Klistra in bildens webbadress")
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        Button(
                                            onClick = {
                                                if (
                                                    recipeMinutes != null &&
                                                    recipeMinutes > 0 &&
                                                    name.isNotBlank() &&
                                                    ingredients.isNotBlank() &&
                                                    instructions.isNotBlank()
                                                ) {
                                                    viewModel.addManualRecipe(
                                                        name,
                                                        recipeMinutes,
                                                        ingredients,
                                                        instructions,
                                                        imageUrl
                                                    )

                                                    name = ""
                                                    minutes = ""
                                                    ingredients = ""
                                                    instructions = ""
                                                    imageUrl = ""
                                                    formMode = null
                                                    isExpanded = false
                                                }
                                            },
                                            enabled = name.isNotBlank() &&
                                                    recipeMinutes != null &&
                                                    recipeMinutes > 0 &&
                                                    ingredients.isNotBlank() &&
                                                    instructions.isNotBlank(),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(50.dp),
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = sage
                                            )
                                        ) {
                                            Text("Spara recept")
                                        }
                                    }
                                }
                            }
                        }
                    }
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
                        color = sage
                    )
                }

                // Recipe list
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(
                        items = recipes,
                        key = { recipe -> recipe.id }
                    ) { recipe ->
                        RecipeRow(
                            name = recipe.name,
                            minutes = recipe.minutes,
                            url = recipe.url,
                            imageUrl = recipe.imageUrl,
                            onDelete = { viewModel.deleteRecipe(recipe) }
                        )
                    }
                }
            }
        }
