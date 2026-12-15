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
    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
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
            verticalAlignment = Alignment.Top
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
                        color = Color(0xFFE8EEE3)
                    ) {
                        Text(
                            text = category,
                            color = Color(0xFF52694E),
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Medium,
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

    var showSortMenu by remember { mutableStateOf(false) }

    suspend fun importRecipe() {
        isImporting = true
        importMessage = ""

        try {
            val importer = RecipeImporter()
            val html = importer.fetchHtml(url)

            val importedRecipe = html?.let {
                val jsonLd = importer.extractJsonLd(it)
                importer.parseRecipe(jsonLd, url)
            }

            if (importedRecipe != null) {
                name = importedRecipe.name
                minutes = importedRecipe.minutes.toString()
                imageUrl = importedRecipe.imageUrl
                showRecipeFields = true
                importMessage = "Receptinformationen hämtades! ✨"
            } else {
                showRecipeFields = true
                importMessage = "Vi kunde inte hämta informationen. Fyll i uppgifterna manuellt."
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
            selectedCategoryFilter == "Alla kategorier" ||
                    recipe.category == selectedCategoryFilter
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

    val cream = Color(0xFFFFF8EF)
    val sage = Color(0xFF71866A)
    val darkGreen = Color(0xFF354C3B)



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
            Text("\uD83D\uDCD7", fontSize = 36.sp)

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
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

// Tillfälligt test
            }
        Button(
            onClick = {
                scope.launch {
                    val importer = RecipeImporter()

                    val url = "https://www.koket.se/leif_mannerstrom/tillbehor/gronsaker__potatis_och_andra_rotfrukter/gronkalssallad"

                    // 1. Hämta webbsidan
                    val html = importer.fetchHtml(url)

                    if (html != null) {

                        // 2. Hitta JSON-LD-informationen
                        val jsonLd = importer.extractJsonLd(html)

                        Log.d("RecipeImport", "Antal JSON-LD-block: ${jsonLd.size}")

                        jsonLd.forEachIndexed { index, block ->
                            Log.d(
                                "RecipeImport",
                                "JSON-LD block $index: ${block.take(300)}"
                            )
                        }

                        // 3. Försök tolka receptet
                        val importedRecipe = importer.parseRecipe(
                            jsonLdBlocks = jsonLd,
                            sourceUrl = url
                        )

                        if (importedRecipe != null) {
                            Log.d("RecipeImport", "Receptnamn: ${importedRecipe.name}")
                            Log.d("RecipeImport", "Bild: ${importedRecipe.imageUrl}")
                            Log.d("RecipeImport", "Tid: ${importedRecipe.minutes} minuter")
                            Log.d("RecipeImport", "Källadress: ${importedRecipe.sourceUrl}")
                        } else {
                            Log.e("RecipeImport", "Kunde inte tolka receptet")
                        }

                    } else {
                        Log.e("RecipeImport", "Kunde inte hämta webbsidan")
                    }
                }
            }
        ) {
            Text("Testa receptimport")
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
                                            label = { Text("Webbadress") },
                                            placeholder = { Text("https://...") },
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
                                            shape = RoundedCornerShape(14.dp),
                                            colors = ButtonDefaults.buttonColors(
                                                containerColor = sage
                                            )
                                        ) {
                                            Text(
                                                if (isImporting) "Hämtar recept..."
                                                else "Hämta receptinformation"
                                            )
                                        }

                                        if (importMessage.isNotBlank()) {
                                            Text(
                                                text = importMessage,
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
                                                    label = { Text("Receptnamn") },
                                                    placeholder = { Text("T.ex. Pannkakor") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(14.dp)
                                                )
                                                if (name.isBlank()) {
                                                    Text(
                                                        text = "Ange ett receptnamn för att kunna spara.",
                                                        color = MaterialTheme.colorScheme.error,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }

                                                OutlinedTextField(
                                                    value = minutes,
                                                    onValueChange = { minutes = it },
                                                    label = { Text("Tillagningstid (min)") },
                                                    placeholder = { Text("T.ex. 30") },
                                                    modifier = Modifier.fillMaxWidth(),
                                                    singleLine = true,
                                                    shape = RoundedCornerShape(14.dp)
                                                )

                                                if (recipeMinutes == null || recipeMinutes <= 0) {
                                                    Text(
                                                        text = "Ange tillagningstid för att kunna spara receptet.",
                                                        color = MaterialTheme.colorScheme.error,
                                                        style = MaterialTheme.typography.bodySmall
                                                    )
                                                }

                                                CategoryDropdown(
                                                    selectedCategory = selectedCategory,
                                                    onCategorySelected = { selectedCategory = it }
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
                                        if (name.isEmpty()) {
                                            Text(
                                                text = "Ange ett receptnamn.",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        OutlinedTextField(
                                            value = minutes,
                                            onValueChange = { minutes = it },
                                            label = { Text("Tillagningstid (min)") },
                                            placeholder = { Text("T.ex. 45") },
                                            modifier = Modifier.fillMaxWidth(),
                                            singleLine = true,
                                            shape = RoundedCornerShape(14.dp)
                                        )
                                        if (recipeMinutes == null || recipeMinutes <= 0) {
                                            Text(
                                                text = "Ange tillagningstid.",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

                                        CategoryDropdown(
                                            selectedCategory = selectedCategory,
                                            onCategorySelected = { selectedCategory = it }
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
                                        if (ingredients.isEmpty()) {
                                            Text(
                                                text = "Lägg till receptets ingredienser.",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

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
                                        if (instructions.isEmpty()) {
                                            Text(
                                                text = "Lägg till tillagningsinstruktioner.",
                                                color = MaterialTheme.colorScheme.error,
                                                style = MaterialTheme.typography.bodySmall
                                            )
                                        }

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
                    "${filteredRecipes.size} av ${recipes.size}"
                },
                color = sage
            )

            if (selectedCategoryFilter != "Alla kategorier") {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = Color(0xFFE8EEE3)
                ) {
                    Text(
                        text = selectedCategoryFilter,
                        color = Color(0xFF52694E),
                        fontSize = 10.sp,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical = 4.dp
                        )
                    )
                }
            }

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

                DropdownMenu(
                    expanded = showSortMenu,
                    onDismissRequest = { showSortMenu = false },
                    containerColor = MaterialTheme.colorScheme.surface
                ) {
                    // SORTERING
                    DropdownMenuItem(
                        text = {
                            Text("SORTERA EFTER", color = sage)
                        },
                        onClick = {},
                        enabled = false
                    )

                    listOf(
                        "Kortast tillagningstid",
                        "Längst tillagningstid",
                        "Namn A–Ö"
                    ).forEach { option ->
                        DropdownMenuItem(
                            text = {
                                Text(option, color = darkGreen)
                            },
                            onClick = {
                                sortOption = option
                                showSortMenu = false
                            }
                        )
                    }

                    HorizontalDivider()

                    // KATEGORIER
                    DropdownMenuItem(
                        text = {
                            Text("FILTRERA KATEGORI", color = sage)
                        },
                        onClick = {},
                        enabled = false
                    )

                    listOf(
                        "Alla kategorier",
                        "Vegetariskt",
                        "Kyckling",
                        "Fisk",
                        "Nötkött",
                        "Griskött",
                        "Dessert",
                        "Övrigt"
                    ).forEach { category ->
                        DropdownMenuItem(
                            text = {
                                Text(
                                    text = if (selectedCategoryFilter == category) {
                                        "✓ $category"
                                    } else {
                                        category
                                    },
                                    color = darkGreen
                                )
                            },
                            onClick = {
                                selectedCategoryFilter = category
                                showSortMenu = false
                            }
                        )
                    }
                }
            }
        }

                // Recipe list
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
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

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded }
    ) {
        OutlinedTextField(
            value = selectedCategory,
            onValueChange = {},
            readOnly = true,
            label = { Text("Kategori") },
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
            modifier = Modifier.background(
                MaterialTheme.colorScheme.surface
            )
        ) {
            categories.forEach { category ->
                DropdownMenuItem(
                    text = { Text(
                        text = category,
                        color = MaterialTheme.colorScheme.onSurface
                    ) },
                    onClick = {
                        onCategorySelected(category)
                        expanded = false
                    }
                )
            }
        }
    }
}