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
import android.content.Intent
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.ui.res.painterResource
import androidx.compose.foundation.Image
import androidx.compose.ui.res.painterResource
import com.example.receptsamlingen.ui.theme.HappyMonkey
import com.example.receptsamlingen.ui.theme.LightSage
import androidx.compose.foundation.clickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import com.example.receptsamlingen.ui.theme.Paprika
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape


@Composable
fun RecipeDetailScreen(
    recipeId: Int,
    onBack: () -> Unit,
    viewModel: ReceptsamlingenViewModel = viewModel()
) {
    val recipe by viewModel.getRecipeById(recipeId)
        .collectAsStateWithLifecycle(initialValue = null)
    val context = LocalContext.current

    var isEditing by remember { mutableStateOf(false) }
    var showDeleteDialog by remember {
        mutableStateOf(false)
    }

    var showCategoryDialog by remember {
        mutableStateOf(false)
    }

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
    var category by remember(recipe?.id) {
        mutableStateOf(recipe?.category ?: "Övrigt")
    }

    val imagePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            imageUrl = uri.toString()

            context.contentResolver.takePersistableUriPermission(
                uri,
                android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
    }
    val darkTheme = isSystemInDarkTheme()

    val cream = MaterialTheme.colorScheme.background
    val sage = MaterialTheme.colorScheme.primary
    val darkGreen = MaterialTheme.colorScheme.onBackground
    val cardColor = if (darkTheme) {
        MaterialTheme.colorScheme.surface
    } else {
        Color.White
    }
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(cream)
            .safeDrawingPadding()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 20.dp,
                    end = 20.dp,
                    top = 76.dp,
                    bottom = 20.dp
                ),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            if (recipe != null) {
                if (recipe!!.imageUrl.isBlank()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(cardColor)
                            .padding(12.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Image(
                            painter = painterResource(R.drawable.recipe_placeholder),
                            contentDescription = "Standardbild för recept",
                            modifier = Modifier.fillMaxSize(),
                            contentScale = ContentScale.Fit
                        )
                    }
                } else {
                    AsyncImage(
                        model = recipe!!.imageUrl,
                        contentDescription = "Bild på ${recipe!!.name}",
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(220.dp)
                            .clip(RoundedCornerShape(18.dp)),
                        contentScale = ContentScale.Crop
                    )
                }

                if (recipe!!.url.isNotBlank()) {
                    Button(
                        onClick = {
                            val intent = Intent(
                                Intent.ACTION_VIEW,
                                Uri.parse(recipe!!.url)
                            )
                            context.startActivity(intent)
                        },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(25.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (darkTheme) {
                                Color(0xFF52694E)
                            } else {
                                Color(0xFFE8EEE3)
                            },
                            contentColor = if (darkTheme) {
                                Color(0xFFFFF8EF)
                            } else {
                                Color(0xFF52694E)
                            }
                        )
                    ) {
                        Text("\uD83D\uDD17 Gå till receptet")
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
                                fontFamily = Paprika,
                                fontSize = 23.sp,
                                color = darkGreen
                            )

                            OutlinedTextField(
                                value = name,
                                onValueChange = { name = it },
                                label = {
                                    Text(
                                        "Receptnamn",
                                        fontFamily = HappyMonkey,
                                        fontSize = 13.sp,
                                        color = sage
                                    )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = HappyMonkey,
                                    color = darkGreen
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            OutlinedTextField(
                                value = minutes,
                                onValueChange = { minutes = it },
                                label = { Text("Tillagningstid (min)",
                                    fontFamily = HappyMonkey,
                                    fontSize = 13.sp,
                                    color = sage
                                )
                                },
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = HappyMonkey,
                                    color = darkGreen
                                ),
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(14.dp)
                            )

                            CategoryDropdown(
                                selectedCategory = category,
                                onCategorySelected = { category = it }
                            )

                            OutlinedTextField(
                                value = ingredients,
                                onValueChange = { ingredients = it },
                                label = { Text("Ingredienser",
                                    fontFamily = HappyMonkey,
                                    fontSize = 13.sp,
                                    color = sage)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = HappyMonkey,
                                    color = darkGreen
                                ),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 4
                            )

                            OutlinedTextField(
                                value = instructions,
                                onValueChange = { instructions = it },
                                label = { Text("Instruktioner",
                                    fontFamily = HappyMonkey,
                                    fontSize = 13.sp,
                                    color = sage)
                                },
                                modifier = Modifier.fillMaxWidth(),
                                textStyle = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = HappyMonkey,
                                    color = darkGreen
                                ),
                                shape = RoundedCornerShape(14.dp),
                                minLines = 5
                            )

                            RecipeImagePicker(
                                imageUrl = imageUrl,
                                onImageSelected = { imageUrl = it },
                                onChooseImage = {
                                    imagePicker.launch(
                                        PickVisualMediaRequest(
                                            ActivityResultContracts.PickVisualMedia.ImageOnly
                                        )
                                    )
                                }
                            )

                            Button(
                                onClick = {
                                    val newMinutes = minutes.toIntOrNull()

                                    if (name.isNotBlank() &&
                                        newMinutes != null &&
                                        newMinutes >= 0
                                    ) {
                                        viewModel.updateRecipe(
                                            recipe!!.copy(
                                                name = name.trim(),
                                                minutes = newMinutes,
                                                ingredients = ingredients.trim(),
                                                instructions = instructions.trim(),
                                                imageUrl = imageUrl.trim(),
                                                category = category
                                            )
                                        )

                                        isEditing = false
                                    }
                                },
                                enabled = name.isNotBlank() &&
                                        minutes.toIntOrNull()?.let { it >= 0 } == true,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(50.dp),
                                shape = RoundedCornerShape(25.dp),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = sage,
                                    contentColor = Color.White
                                )
                            ) {
                                Text(
                                    "Spara ändringar",
                                    fontFamily = HappyMonkey,
                                    fontSize = 15.sp
                                )
                            }

                            TextButton(
                                onClick = {
                                    name = recipe!!.name
                                    minutes = recipe!!.minutes.toString()
                                    ingredients = recipe!!.ingredients
                                    instructions = recipe!!.instructions
                                    imageUrl = recipe!!.imageUrl
                                    category = recipe!!.category
                                    isEditing = false
                                }
                            ) {
                                Text(
                                    "Avbryt",
                                    fontFamily = HappyMonkey,
                                    color = sage,
                                    fontSize = 14.sp
                                )
                            }

                        } else {

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = recipe!!.name,
                                    fontFamily = HappyMonkey,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.Bold,
                                    lineHeight = 29.sp,
                                    color = darkGreen,
                                    modifier = Modifier.weight(1f)
                                )

                                IconButton(
                                    onClick = {
                                        viewModel.toggleFavorite(recipe!!)
                                    }
                                ) {
                                    Icon(
                                        imageVector = if (recipe!!.isFavorite) {
                                            Icons.Default.Star
                                        } else {
                                            Icons.Default.StarBorder
                                        },
                                        contentDescription = if (recipe!!.isFavorite) {
                                            "Ta bort favorit"
                                        } else {
                                            "Lägg till favorit"
                                        },
                                        tint = Color(0xFFE0A52B)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = if (recipe!!.minutes > 0) {
                                        "Tillagningstid: ${recipe!!.minutes} min"
                                    } else {
                                        "Tid saknas"
                                    },
                                    color = sage,
                                    fontFamily = HappyMonkey,
                                    fontSize = 13.sp
                                )

                                Surface(
                                    modifier = Modifier.clickable {
                                        showCategoryDialog = true
                                    },
                                    shape = RoundedCornerShape(20.dp),
                                    color = if (darkTheme) {
                                        Color(0xFF52694E)
                                    } else {
                                        Color(0xFFE8EEE3)
                                    }
                                ) {
                                    Text(
                                        text = recipe!!.category,
                                        color = if (darkTheme) {
                                            Color(0xFFFFF8EF)
                                        } else {
                                            Color(0xFF52694E)
                                        },
                                        fontFamily = HappyMonkey,
                                        fontSize = 11.sp,
                                        modifier = Modifier.padding(
                                            horizontal = 12.dp,
                                            vertical = 6.dp
                                        )
                                    )
                                }
                            }


                            HorizontalDivider()

                            Text(
                                text = "Ingredienser",
                                style = MaterialTheme.typography.titleLarge,
                                color = darkGreen
                            )

                            Text(text = recipe!!.ingredients.ifBlank {
                                "Ingredienser finns i originalreceptet på webben."
                            },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = HappyMonkey)

                            HorizontalDivider()

                            Text(
                                text = "Gör så här",
                                style = MaterialTheme.typography.titleLarge,
                                color = darkGreen
                            )

                            Text(text = recipe!!.instructions.ifBlank {
                                "Instruktionerna finns i originalreceptet på webben."
                            },
                                color = MaterialTheme.colorScheme.onSurface,
                                fontFamily = HappyMonkey)


                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(70.dp)
                            ) {
                                Button(
                                    onClick = { isEditing = true },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(50.dp)
                                        .align(Alignment.BottomCenter),
                                    shape = RoundedCornerShape(25.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = sage,
                                        contentColor = Color.White
                                    )
                                ) {
                                    Text(
                                        text = "Redigera recept",
                                        fontFamily = HappyMonkey,
                                        fontSize = 14.sp
                                    )
                                }

                                Image(
                                    painter = painterResource(R.drawable.edit_recipe),
                                    contentDescription = "Redigera recept",
                                    modifier = Modifier
                                        .size(70.dp)
                                        .align(Alignment.TopStart)
                                        .offset(x = 52.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }


                            IconButton(
                                onClick = { showDeleteDialog = true },
                                modifier = Modifier
                                    .align(Alignment.CenterHorizontally)
                                    .size(48.dp)
                            ) {
                                Text(
                                    text = "🗑︎",
                                    fontSize = 30.sp,
                                    color = MaterialTheme.colorScheme.onSurface
                                )

                            }
                        } /* Text(
                                    text = "🗑️",
                                    fontSize = 30.sp
                                )*/
                    }
                    if (showCategoryDialog && recipe != null) {
                        AlertDialog(
                            onDismissRequest = {
                                showCategoryDialog = false
                            },
                            containerColor = MaterialTheme.colorScheme.surface,
                            title = {
                                Text(
                                    text = "Ändra kategori",
                                    fontFamily = Paprika,
                                    color = darkGreen
                                )
                            },
                            text = {
                                Column {
                                    listOf(
                                        "Vegetariskt",
                                        "Kyckling",
                                        "Fisk",
                                        "Nötkött",
                                        "Griskött",
                                        "Dessert",
                                        "Övrigt"
                                    ).forEach { category ->
                                        TextButton(
                                            onClick = {
                                                viewModel.updateRecipe(
                                                    recipe!!.copy(category = category)
                                                )
                                                showCategoryDialog = false
                                            },
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = if (recipe!!.category == category) {
                                                    "✓ $category"
                                                } else {
                                                    category
                                                },
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontFamily = HappyMonkey
                                            )
                                        }
                                    }
                                }
                            },
                            confirmButton = {}
                        )
                    }

                    if (showDeleteDialog && recipe != null) {
                        AlertDialog(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                            textContentColor = MaterialTheme.colorScheme.onSurfaceVariant,
                            onDismissRequest = {
                                showDeleteDialog = false
                            },
                            title = {
                                Text("Radera recept?")
                            },
                            text = {
                                Text("Vill du verkligen radera ${recipe!!.name}? Det går inte att ångra.")
                            },
                            confirmButton = {
                                TextButton(
                                    onClick = {
                                        viewModel.deleteRecipe(recipe!!)
                                        showDeleteDialog = false
                                        onBack()
                                    }
                                ) {
                                    Text(
                                        "Radera",
                                        color = Color(0xFFB64D43)
                                    )
                                }
                            },
                            dismissButton = {
                                TextButton(
                                    onClick = { showDeleteDialog = false },
                                    colors = ButtonDefaults.textButtonColors(
                                        contentColor = sage
                                    )
                                ) {
                                    Text("Avbryt")
                                }
                            }
                        )
                    }
                }


            } else {
                Text("Hämtar recept...")
            }
        }


// Fast tillbaka-knapp
        Row(
            modifier = Modifier
                .align(Alignment.TopStart)
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 0.dp,
                        topEnd = 0.dp,
                        bottomStart = 20.dp,
                        bottomEnd = 20.dp
                    )
                )
                .background(cream)
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TextButton(
                onClick = onBack,
                colors = ButtonDefaults.textButtonColors(
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                contentPadding = PaddingValues(
                    horizontal = 8.dp,
                    vertical = 2.dp
                )
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.wooden_spoon_arrow),
                        contentDescription = "Tillbaka",
                        modifier = Modifier.size(56.dp),
                        contentScale = ContentScale.Fit
                    )

                    Spacer(modifier = Modifier.width(2.dp))

                    Text(
                        text = "Tillbaka till recepten",
                        fontFamily = HappyMonkey,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Medium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}



