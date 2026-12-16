package com.example.receptsamlingen

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import androidx.compose.material3.TextButton
import androidx.compose.runtime.*

@Composable
fun RecipeImagePicker(
    imageUrl: String,
    onImageSelected: (String) -> Unit,
    onChooseImage: () -> Unit
){
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        if (imageUrl.isNotBlank()) {
            AsyncImage(
                model = imageUrl,
                contentDescription = "Vald receptbild",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(16.dp)),
                contentScale = ContentScale.Crop
            )
        } else {
            Image(
                painter = painterResource(R.drawable.recipe_placeholder),
                contentDescription = "Standardbild för recept",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(Color.White)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        OutlinedButton(
            onClick = onChooseImage
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = null
            )
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                if (imageUrl.isBlank()) "Välj bild" else "Byt bild"
            )
        }

        var showUrlField by remember { mutableStateOf(false) }
        var imageUrlInput by remember { mutableStateOf("") }

        TextButton(
            onClick = {
                showUrlField = !showUrlField
                imageUrlInput = ""
            }
        ) {
            Text("Lägg till bild via webbadress")
        }

        AnimatedVisibility(visible = showUrlField) {
            Column(
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = imageUrlInput,
                    onValueChange = { imageUrlInput = it },
                    label = { Text("Bildadress (URL)") },
                    placeholder = {
                        Text("Klistra in bildens webbadress")
                    },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp)
                )

                Button(
                    onClick = {
                        onImageSelected(imageUrlInput.trim())
                        showUrlField = false
                    },
                    enabled = imageUrlInput.isNotBlank()
                ) {
                    Text("Använd bildadress")
                }
            }
        }
    }
}
