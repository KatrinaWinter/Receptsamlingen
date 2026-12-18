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
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.HorizontalDivider
import androidx.navigation.NavHostController
import androidx.compose.material.icons.filled.Sort
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.runtime.rememberCoroutineScope
import kotlinx.coroutines.launch
import android.util.Log
import androidx.compose.ui.res.painterResource
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.Image
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.filled.AccountCircle
import androidx.compose.ui.text.style.TextAlign
import com.example.receptsamlingen.ui.theme.HappyMonkey
import com.example.receptsamlingen.ui.theme.Paprika
import com.example.receptsamlingen.data.UserPreferences
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.TextButton
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.foundation.text.KeyboardOptions


// kortets: fält och delete
@Composable
fun RecipeRow(
    id: Int,
    name: String,
    minutes: Int,
    imageUrl: String,
    category: String,
    isFavorite: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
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

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = cardColor
        ),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.Top
        ) {
            AsyncImage(
                model = imageUrl.takeIf { it.isNotBlank() },
                contentDescription = "Bild på $name",
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.recipe_placeholder),
                error = painterResource(R.drawable.recipe_placeholder),
                fallback = painterResource(R.drawable.recipe_placeholder)
            )

            Spacer(modifier = Modifier.width(14.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                // Kategorin uppe till höger
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (isFavorite) {
                        Text(
                            text = "⭐",
                            fontSize = 19.sp
                        )
                    }

                    Spacer(modifier = Modifier.weight(1f))

                    Surface(
                        shape = RoundedCornerShape(20.dp),
                        color = if (darkTheme) {
                            Color(0xFF52694E) // Dämpad skogsgrön i mörkt läge
                        } else {
                            Color(0xFFE8EEE3) // Ljus salviagrön i ljust läge
                        }
                    ) {
                        Text(
                            text = category,
                            color = if (darkTheme) {
                                Color(0xFFFFF8EF) // Varm cremefärg
                            } else {
                                Color(0xFF52694E) // Mörkgrön text
                            },
                            fontFamily = HappyMonkey,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Normal,
                            modifier = Modifier.padding(
                                horizontal = 10.dp,
                                vertical = 4.dp
                            )
                        )
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                Text(
                    text = name,
                    color = darkGreen,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = HappyMonkey,
                    fontSize = 15.sp,
                )

                Text(
                    text = if (minutes > 0) {
                        "Tillagningstid: $minutes min"
                    } else {
                        "Tid saknas"
                    },
                    color = sage,
                    fontFamily = HappyMonkey,
                    fontSize = 12.sp
                )
            }
        }
    }
}

// Skärmen: fält, knapp och lista

@Composable
fun ReceptsamlingenScreen(
    navController: NavHostController,
    viewModel: ReceptsamlingenViewModel = viewModel()
) {
    val recipes by viewModel.recipes.collectAsStateWithLifecycle()


    val scope = rememberCoroutineScope()

    val context = LocalContext.current
    val userPreferences = remember {
        UserPreferences(context)
    }

    val savedUserName by userPreferences.userName.collectAsState(initial = "")

    var editedUserName by remember {
        mutableStateOf("")
    }

    var showUserDialog by remember {
        mutableStateOf(false)
    }

    val categories = listOf(
        "Vegetariskt",
        "Kyckling",
        "Fisk",
        "Nötkött",
        "Griskött",
        "Dessert",
        "Övrigt"
    )

    var selectedCategory by rememberSaveable {
        mutableStateOf("Övrigt")
    }
    var selectedCategoryFilter by rememberSaveable {
        mutableStateOf("Alla kategorier")
    }
    var name by remember { mutableStateOf("") }
    var minutes by remember { mutableStateOf("") }
    var url by remember { mutableStateOf("") }

    var isImporting by remember { mutableStateOf(false) }
    var showRecipeFields by rememberSaveable { mutableStateOf(false) }
    var importMessage by rememberSaveable { mutableStateOf("") }

    var imageUrl by rememberSaveable { mutableStateOf("") }
    var isExpanded by rememberSaveable { mutableStateOf(false) }
    var formMode by rememberSaveable { mutableStateOf<String?>(null) }
    var ingredients by rememberSaveable { mutableStateOf("") }
    var instructions by rememberSaveable { mutableStateOf("") }
    var isSearchActive by rememberSaveable { mutableStateOf(false) }
    var searchQuery by rememberSaveable { mutableStateOf("") }
    var sortOption by rememberSaveable { mutableStateOf("Kortast tillagningstid") }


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

    var showSortMenu by remember { mutableStateOf(false) }

    suspend fun importRecipe() {
        isImporting = true
        importMessage = ""

        try {
            val importer = RecipeImporter()
            val cleanedLink = importer.cleanRecipeLink(url)

            if (cleanedLink == null) {
                importMessage = "Ingen giltig webbadress hittades."
                showRecipeFields = true
                return
            }

            val recipeUrl = cleanedLink.url
            val html = importer.fetchHtml(recipeUrl)

            val importedRecipe = html?.let {
                val jsonLd = importer.extractJsonLd(it)
                importer.parseRecipe(jsonLd, recipeUrl)
            }

            if (importedRecipe != null) {
                url = recipeUrl
                name = importedRecipe.name
                minutes = importedRecipe.minutes.toString()
                imageUrl = importedRecipe.imageUrl
                showRecipeFields = true
                importMessage = "Receptinformationen hämtades! ✨"
            } else {
                url = recipeUrl

                if (cleanedLink.suggestedName.isNotBlank()) {
                    name = cleanedLink.suggestedName
                }

                showRecipeFields = true
                importMessage = "Vi kunde inte hämta all information. Fyll i uppgifterna manuellt."
            }
        } finally {
            isImporting = false
        }
    }

    val recipeMinutes = minutes.toIntOrNull()
    val filteredRecipes = recipes
        .filter { recipe ->
            recipe.name.contains(searchQuery, ignoreCase = true)
        }
        .filter { recipe ->
            when (selectedCategoryFilter) {
                "Alla kategorier" -> true
                "Favoriter" -> recipe.isFavorite
                else -> recipe.category == selectedCategoryFilter
            }
        }
        .let { list ->
            when (sortOption) {
                "Kortast tillagningstid" ->
                    list.sortedBy { it.minutes }

                "Längst tillagningstid" ->
                    list.sortedByDescending { it.minutes }

                "Namn A–Ö" ->
                    list.sortedBy { it.name.lowercase() }

                else -> list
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
            Image(
                painter = painterResource(R.drawable.recipe_logo_icon),
                contentDescription = "Receptsamlingen",
                modifier = Modifier.size(78.dp),
                contentScale = ContentScale.Fit
            )

            Spacer(modifier = Modifier.width(10.dp))

            Column(
                modifier = Modifier.weight(1f)
            ) {
                Text(
                    text = "Receptsamlingen",
                    style = MaterialTheme.typography.titleLarge,
                    color = darkGreen,
                    fontWeight = FontWeight.Bold
                )

                Text(
                    text = "Samla dina favoritrecept",
                    color = sage
                )
            }

            Column(
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                IconButton(
                    onClick = {
                        editedUserName = savedUserName.orEmpty()
                        showUserDialog = true
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.AccountCircle,
                        contentDescription = "Användarinställningar",
                        tint = sage,
                        modifier = Modifier.size(26.dp)
                    )
                }

                IconButton(
                    onClick = {
                        isSearchActive = !isSearchActive
                        if (!isSearchActive) {
                            searchQuery = ""
                        }
                    }
                ) {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = "Sök recept",
                        tint = sage,
                        modifier = Modifier.size(28.dp)
                    )
                }
            }
        }


        AnimatedVisibility(
            visible = isSearchActive,
            enter = expandVertically() + fadeIn(),
            exit = shrinkVertically() + fadeOut()
        ) {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Sök efter recept...") },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.Search,
                        contentDescription = null,
                        tint = sage
                    )
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp)
            )
        }

        // Add recipe card
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(
                containerColor = cardColor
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
                                if (isExpanded) {
                                    // Stäng formuläret
                                    isExpanded = false
                                    formMode = null

                                    // Rensa receptuppgifterna
                                    name = ""
                                    minutes = ""
                                    url = ""
                                    imageUrl = ""
                                    ingredients = ""
                                    instructions = ""

                                    // Återställ importen
                                    showRecipeFields = false
                                    importMessage = ""

                                    // Återställ kategori
                                    selectedCategory = "Övrigt"

                                } else {
                                    isExpanded = true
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
                                                    Text(
                                                        text = "\uD83D\uDD17",
                                                        fontSize = 30.sp
                                                    )

                                                    Text(
                                                        text = "Från webben",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = darkGreen
                                                    )

                                                    Text(
                                                        text = "Hämta recept via länk.",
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
                                                    Text(
                                                        text = "📜",
                                                        fontSize = 30.sp
                                                    )

                                                    Text(
                                                        text = "Manuellt recept",
                                                        fontWeight = FontWeight.SemiBold,
                                                        color = darkGreen
                                                    )

                                                    Text(
                                                        text = "Lägg in receptet själv.",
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
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .verticalScroll(rememberScrollState()),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        // Tillbaka-knappen och rubriken behåller vi här

                                        OutlinedTextField(
                                            value = url,
                                            onValueChange = {
                                                url = it

                                                name = ""
                                                minutes = ""
                                                imageUrl = ""

                                                showRecipeFields = false
                                                importMessage = ""
                                            },
                                            label = {
                                                Text(
                                                    "Webbadress",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp,
                                                    color = sage
                                                )
                                            },
                                            placeholder = {
                                                Text(
                                                    "Klistra in receptets länk",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = HappyMonkey,
                                                color = darkGreen
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        Button(
                                            onClick = {
                                                scope.launch {
                                                    importRecipe()
                                                }
                                            },
                                            enabled = url.isNotBlank() && !isImporting,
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
                                                text = if (isImporting) {
                                                    "Hämtar recept..."
                                                } else {
                                                    "Hämta receptinformation"
                                                },
                                                fontFamily = HappyMonkey,
                                                fontSize = 14.sp
                                            )
                                        }

                                        if (importMessage.isNotBlank()) {
                                            Text(
                                                text = importMessage,
                                                fontFamily = HappyMonkey,
                                                fontSize = 13.sp,
                                                color = sage
                                            )
                                        }

                                        AnimatedVisibility(visible = showRecipeFields) {
                                            Column(
                                                verticalArrangement = Arrangement.spacedBy(12.dp)
                                            ) {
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
                                                    placeholder = {
                                                        Text(
                                                            "T.ex. Pannkakor",
                                                            fontFamily = HappyMonkey,
                                                            fontSize = 13.sp
                                                        )
                                                    },
                                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = HappyMonkey,
                                                        color = darkGreen
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(14.dp)
                                                )

                                                if (name.isBlank()) {
                                                    Text(
                                                        text = "Ange ett receptnamn för att kunna spara.",
                                                        fontFamily = HappyMonkey,
                                                        fontSize = 12.sp,
                                                        color = Color(0xFFB65C50)
                                                    )
                                                }

                                                OutlinedTextField(
                                                    value = minutes,
                                                    onValueChange = { minutes = it },
                                                    label = {
                                                        Text(
                                                            "Tillagningstid (min)",
                                                            fontFamily = HappyMonkey,
                                                            fontSize = 13.sp,
                                                            color = sage
                                                        )
                                                    },
                                                    placeholder = {
                                                        Text(
                                                            "T.ex. 30",
                                                            fontFamily = HappyMonkey,
                                                            fontSize = 13.sp
                                                        )
                                                    },
                                                    textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                        fontFamily = HappyMonkey,
                                                        color = darkGreen
                                                    ),
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(14.dp)
                                                )


                                                CategoryDropdown(
                                                    selectedCategory = selectedCategory,
                                                    onCategorySelected = { selectedCategory = it }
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
                                                        if (
                                                            name.isNotBlank() &&
                                                            url.isNotBlank()
                                                        ) {
                                                            viewModel.addWebRecipe(
                                                                name,
                                                                recipeMinutes ?: 0,
                                                                url,
                                                                imageUrl,
                                                                selectedCategory
                                                            )

                                                            name = ""
                                                            minutes = ""
                                                            url = ""
                                                            imageUrl = ""
                                                            selectedCategory = "Övrigt"
                                                            showRecipeFields = false
                                                            importMessage = ""
                                                            formMode = null
                                                            isExpanded = false
                                                        }
                                                    },
                                                    enabled = name.isNotBlank() &&
                                                            url.isNotBlank(),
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
                                                        "Spara recept",
                                                        fontFamily = HappyMonkey,
                                                        fontSize = 14.sp
                                                    )
                                                }
                                            }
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
                                                contentDescription = null,
                                                tint = sage
                                            )
                                            Text(
                                                "Tillbaka till valen",
                                                fontFamily = HappyMonkey,
                                                fontSize = 13.sp,
                                                color = sage
                                            )
                                        }

                                        Text(
                                            text = "Skriv in ditt recept",
                                            color = darkGreen,
                                            fontFamily = Paprika,
                                            fontSize = 21.sp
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
                                            placeholder = {
                                                Text(
                                                    "T.ex. Mormors köttbullar",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = HappyMonkey,
                                                color = darkGreen
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        if (name.isEmpty()) {
                                            Text(
                                                text = "Ange ett receptnamn.",
                                                fontFamily = HappyMonkey,
                                                fontSize = 12.sp,
                                                color = Color(0xFFB65C50)
                                            )
                                        }

                                        OutlinedTextField(
                                            value = minutes,
                                            onValueChange = { minutes = it },
                                            label = {
                                                Text(
                                                    "Tillagningstid (min)",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp,
                                                    color = sage
                                                )
                                            },
                                            placeholder = {
                                                Text(
                                                    "T.ex. 45",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = HappyMonkey,
                                                color = darkGreen
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        if (recipeMinutes == null || recipeMinutes <= 0) {
                                            Text(
                                                text = "Ange tillagningstid.",
                                                fontFamily = HappyMonkey,
                                                fontSize = 12.sp,
                                                color = Color(0xFFB65C50)
                                            )
                                        }

                                        CategoryDropdown(
                                            selectedCategory = selectedCategory,
                                            onCategorySelected = { selectedCategory = it }
                                        )

                                        OutlinedTextField(
                                            value = ingredients,
                                            onValueChange = { ingredients = it },
                                            label = {
                                                Text(
                                                    "Ingredienser",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp,
                                                    color = sage
                                                )
                                            },
                                            placeholder = {
                                                Text(
                                                    "Skriv ingredienserna här...",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = HappyMonkey,
                                                color = darkGreen
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 4,
                                            maxLines = 8,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        if (ingredients.isEmpty()) {
                                            Text(
                                                text = "Lägg till receptets ingredienser.",
                                                fontFamily = HappyMonkey,
                                                fontSize = 12.sp,
                                                color = Color(0xFFB65C50)
                                            )
                                        }

                                        OutlinedTextField(
                                            value = instructions,
                                            onValueChange = { instructions = it },
                                            label = {
                                                Text(
                                                    "Instruktioner",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp,
                                                    color = sage
                                                )
                                            },
                                            placeholder = {
                                                Text(
                                                    "Beskriv hur receptet tillagas...",
                                                    fontFamily = HappyMonkey,
                                                    fontSize = 13.sp
                                                )
                                            },
                                            textStyle = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = HappyMonkey,
                                                color = darkGreen
                                            ),
                                            modifier = Modifier.fillMaxWidth(),
                                            minLines = 5,
                                            maxLines = 10,
                                            shape = RoundedCornerShape(14.dp)
                                        )

                                        if (instructions.isEmpty()) {
                                            Text(
                                                text = "Lägg till tillagningsinstruktioner.",
                                                fontFamily = HappyMonkey,
                                                fontSize = 12.sp,
                                                color = Color(0xFFB65C50)
                                            )
                                        }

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
                                                        imageUrl,
                                                        selectedCategory
                                                    )

                                                    name = ""
                                                    minutes = ""
                                                    ingredients = ""
                                                    instructions = ""
                                                    imageUrl = ""
                                                    selectedCategory = "Övrigt"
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
                                            shape = RoundedCornerShape(25.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = sage,
                                                contentColor = Color.White
                                            )
                                        ) {
                                            Text(
                                                "Spara recept",
                                                fontFamily = HappyMonkey,
                                                fontSize = 14.sp
                                            )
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
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Mina recept",
                style = MaterialTheme.typography.titleLarge,
                color = darkGreen,
                fontWeight = FontWeight.Bold
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (selectedCategoryFilter == "Alla kategorier") {
                    "${filteredRecipes.size} recept"
                } else {
                    "${filteredRecipes.size} av ${recipes.size} $selectedCategoryFilter"
                },
                color = Color(0xFF8A8175),
                fontFamily = HappyMonkey,
                fontSize = 12.sp
            )



            Spacer(modifier = Modifier.weight(1f))

            Box {
                IconButton(
                    onClick = { showSortMenu = true }
                ) {
                    Icon(
                        imageVector = Icons.Default.Sort,
                        contentDescription = "Sortera recept",
                        tint = sage,
                        modifier = Modifier.size(26.dp)
                    )
                }


                if (showSortMenu) {
                    AlertDialog(
                        onDismissRequest = {
                            showSortMenu = false
                        },
                        containerColor = MaterialTheme.colorScheme.surface,
                        shape = RoundedCornerShape(28.dp),
                        title = {
                            Text(
                                text = "Visa recept",
                                fontFamily = Paprika,
                                color = darkGreen,
                                fontSize = 23.sp
                            )
                        },
                        text = {
                            Column(
                                modifier = Modifier.verticalScroll(
                                    rememberScrollState()
                                )
                            ) {
                                // SORTERING
                                Text(
                                    text = "SORTERA EFTER",
                                    fontFamily = Paprika,
                                    fontSize = 15.sp,
                                    color = sage,
                                    modifier = Modifier.padding(
                                        bottom = 8.dp
                                    )
                                )

                                listOf(
                                    "Kortast tillagningstid",
                                    "Längst tillagningstid",
                                    "Namn A–Ö"
                                ).forEach { option ->
                                    TextButton(
                                        onClick = {
                                            sortOption = option
                                            showSortMenu = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = option,
                                                fontFamily = HappyMonkey,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 14.sp
                                            )

                                            if (sortOption == option) {
                                                Text(
                                                    text = "✓",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }

                                HorizontalDivider(
                                    modifier = Modifier.padding(vertical = 12.dp),
                                    color = Color(0xFFD8D0C4)
                                )

                                // FILTRERING
                                Text(
                                    text = "FILTRERA KATEGORI",
                                    fontFamily = Paprika,
                                    fontSize = 15.sp,
                                    color = sage,
                                    modifier = Modifier.padding(
                                        bottom = 8.dp
                                    )
                                )

                                listOf(
                                    "Alla kategorier",
                                    "Favoriter",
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
                                            selectedCategoryFilter = category
                                            showSortMenu = false
                                        },
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween
                                        ) {
                                            Text(
                                                text = category,
                                                fontFamily = HappyMonkey,
                                                color = MaterialTheme.colorScheme.onSurface,
                                                fontSize = 14.sp
                                            )

                                            if (selectedCategoryFilter == category) {
                                                Text(
                                                    text = "✓",
                                                    color = MaterialTheme.colorScheme.onSurface
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        },
                        confirmButton = {}
                    )
                }

            }
        }

        // Recipe list
        LazyColumn(
            modifier = Modifier.weight(1f),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            if (filteredRecipes.isEmpty()) {

                item {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 40.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Image(
                            painter = painterResource(R.drawable.recipe_logo_icon),
                            contentDescription = "Receptsamlingens illustration",
                            modifier = Modifier.size(150.dp),
                            contentScale = ContentScale.Fit
                        )

                        Spacer(modifier = Modifier.height(16.dp))

                        Text(
                            text = when {
                                recipes.isEmpty() ->
                                    "Här börjar din receptsamling!"

                                searchQuery.isNotBlank() ->
                                    "Inga recept hittades!"

                                selectedCategoryFilter == "Favoriter" ->
                                    "Inga favoriter ännu!"

                                selectedCategoryFilter != "Alla kategorier" ->
                                    "Inga recept i den här kategorin!"

                                else ->
                                    "Vi hittade inga recept!"
                            },
                            fontSize = 20.sp,
                            fontWeight = FontWeight.Bold,
                            color = darkGreen,
                            textAlign = TextAlign.Center
                        )

                        Spacer(modifier = Modifier.height(8.dp))

                        Text(
                            text = when {
                                recipes.isEmpty() ->
                                    "Dina sparade recept visas här."

                                searchQuery.isNotBlank() ->
                                    "Prova ett annat sökord eller ändra dina filter."

                                selectedCategoryFilter == "Favoriter" ->
                                    "Markera ett recept med stjärnan för att spara det som favorit."

                                selectedCategoryFilter != "Alla kategorier" ->
                                    "Du har inga recept sparade under kategorin $selectedCategoryFilter ännu."

                                else ->
                                    "Prova att ändra din sökning."
                            },
                            fontSize = 15.sp,
                            color = secondaryText,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            } else {
                items(
                    items = filteredRecipes,
                    key = { recipe -> recipe.id }
                ) { recipe ->
                    RecipeRow(
                        id = recipe.id,
                        name = recipe.name,
                        minutes = recipe.minutes,
                        imageUrl = recipe.imageUrl,
                        category = recipe.category,
                        isFavorite = recipe.isFavorite,
                        onClick = {
                            navController.navigate(
                                RecipeDetail(recipeId = recipe.id)
                            )
                        }
                    )
                }
            }
        }
            }

    if (showUserDialog) {
        AlertDialog(
            onDismissRequest = {
                showUserDialog = false
            },
            title = {
                Text(
                    text = "Dina uppgifter",
                    fontFamily = Paprika,
                    color = darkGreen
                )
            },
            text = {
                OutlinedTextField(
                    value = editedUserName,
                    onValueChange = { editedUserName = it },
                    label = {
                        Text("Användarnamn")
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val newName = editedUserName.trim()

                        if (newName.isNotBlank()) {
                            scope.launch {
                                userPreferences.saveUserName(newName)
                                showUserDialog = false
                            }
                        }
                    }
                ) {
                    Text("Spara ändringar")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showUserDialog = false
                    }
                ) {
                    Text("Avbryt")
                }
            },
            containerColor = MaterialTheme.colorScheme.surface
        )
    }

        }




@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryDropdown(
    selectedCategory: String,
    onCategorySelected: (String) -> Unit
) {
    val categories = listOf(
        "Vegetariskt",
        "Kyckling",
        "Fisk",
        "Nötkött",
        "Griskött",
        "Dessert",
        "Övrigt"
    )

    var expanded by remember {
        mutableStateOf(false)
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

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = {
                Text(
                    text = "Kategori",
                    fontFamily = HappyMonkey,
                    fontSize = 13.sp,
                    color = sage
                )
            },
            textStyle = MaterialTheme.typography.bodyMedium.copy(
                fontFamily = HappyMonkey,
                color = darkGreen
            ),
            trailingIcon = {
                ExposedDropdownMenuDefaults.TrailingIcon(
                    expanded = expanded
                )
            },
            modifier = Modifier
                .menuAnchor()
                .fillMaxWidth(),
            shape = RoundedCornerShape(14.dp)
        )

        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false },
            modifier = Modifier.background(cream)
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = {
                        Text(
                            text = category,
                            fontFamily = HappyMonkey,
                            fontSize = 14.sp,
                            color = darkGreen
                        )
                    },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}
