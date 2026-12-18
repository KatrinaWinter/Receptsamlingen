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
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.ui.unit.sp
import com.example.receptsamlingen.ui.theme.HappyMonkey
import androidx.compose.material.icons.filled.Close
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.ui.draw.shadow
import com.example.receptsamlingen.ui.theme.Paprika


@Composable
fun RecipeImagePicker(
    imageUrl: String,
    onImageSelected: (String) -> Unit,
    onChooseImage: () -> Unit
) {
    val darkTheme = isSystemInDarkTheme()

    val cream = MaterialTheme.colorScheme.background
    val sage = MaterialTheme.colorScheme.primary
    val darkGreen = MaterialTheme.colorScheme.onBackground
    val cardColor = MaterialTheme.colorScheme.surface
    val secondaryText = MaterialTheme.colorScheme.onSurfaceVariant

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        var showDeleteConfirmation by remember {
            mutableStateOf(false)
        }

// Bildförhandsvisning
        if (imageUrl.isNotBlank()) {
            Box(
                modifier = Modifier.size(140.dp)
            ) {
                AsyncImage(
                    model = imageUrl,
                    contentDescription = "Vald receptbild",
                    modifier = Modifier
                        .fillMaxSize()
                        .clip(RoundedCornerShape(18.dp)),
                    contentScale = ContentScale.Crop
                )




                IconButton(
                    onClick = {
                        showDeleteConfirmation = true
                    },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .size(40.dp)
                ) {
                    Image(
                        painter = painterResource(R.drawable.remove_image),
                        contentDescription = "Ta bort bild",
                        modifier = Modifier.size(100.dp),
                        contentScale = ContentScale.Fit
                    )
                }



            }
        } else {
            Image(
                painter = painterResource(R.drawable.recipe_placeholder),
                contentDescription = "Standardbild för recept",
                modifier = Modifier
                    .size(140.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(cardColor)
                    .padding(8.dp),
                contentScale = ContentScale.Fit
            )
        }

// Bekräfta borttagning
        if (showDeleteConfirmation) {
            AlertDialog(
                onDismissRequest = {
                    showDeleteConfirmation = false
                },
                title = {
                    Text(
                        "Ta bort bilden?",
                        fontFamily = Paprika,
                        color = darkGreen
                    )
                },

                confirmButton = {
                    TextButton(
                        onClick = {
                            onImageSelected("")
                            showDeleteConfirmation = false
                        }
                    ) {
                        Text(
                            "Ta bort bild",
                            fontFamily = HappyMonkey,
                            color = Color(0xFFB65C50)
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            showDeleteConfirmation = false
                        }
                    ) {
                        Text(
                            "Avbryt",
                            fontFamily = HappyMonkey,
                            color = sage
                        )
                    }
                },
                containerColor = MaterialTheme.colorScheme.surface,
                shape = RoundedCornerShape(20.dp)
            )
        }


        Spacer(modifier = Modifier.height(10.dp))

        // Byt bild
        OutlinedButton(
            onClick = onChooseImage,
            shape = RoundedCornerShape(25.dp),
            colors = ButtonDefaults.outlinedButtonColors(
                contentColor = MaterialTheme.colorScheme.onSurface
            ),
            border = BorderStroke(
                1.dp,
                Color(0xFFB8C6B0)
            )
        ) {
            Icon(
                imageVector = Icons.Default.AddPhotoAlternate,
                contentDescription = null
            )

            Spacer(modifier = Modifier.width(8.dp))

            Text(
                text = if (imageUrl.isBlank()) "Välj bild" else "Byt bild",
                fontFamily = HappyMonkey,
                fontSize = 13.sp
            )
        }

        var showUrlField by remember {
            mutableStateOf(false)
        }

        var imageUrlInput by remember {
            mutableStateOf("")
        }

        // Lägg till via webbadress
        TextButton(
            onClick = {
                showUrlField = !showUrlField
                imageUrlInput = ""
            }
        ) {
            Text(
                text = "Lägg till bild via webbadress",
                fontFamily = HappyMonkey,
                fontSize = 14.sp,
                color = sage
            )
        }

        AnimatedVisibility(visible = showUrlField) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = imageUrlInput,
                    onValueChange = { imageUrlInput = it },
                    label = {
                        Text(
                            "Bildadress (URL)",
                            fontFamily = HappyMonkey,
                            fontSize = 13.sp
                        )
                    },
                    placeholder = {
                        Text(
                            "Klistra in bildens webbadress",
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
                        onImageSelected(imageUrlInput.trim())
                        showUrlField = false
                    },
                    enabled = imageUrlInput.isNotBlank(),
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(25.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (darkTheme) {
                            Color(0xFF71866A)
                        } else {
                            Color(0xFFE8EEE3)
                        },
                        contentColor = if (darkTheme) {
                            Color(0xFFFFF8EF)
                        } else {
                            Color(0xFF52694E)
                        },
                        disabledContainerColor = if (darkTheme) {
                            Color(0xFF354C3B)
                        } else {
                            Color(0xFFE8EEE3)
                        },
                        disabledContentColor = if (darkTheme) {
                            Color(0xFF9BAA95)
                        } else {
                            Color(0xFF71866A)
                        }
                    )
                ) {
                    Text(
                        "Använd bildadress",
                        fontFamily = HappyMonkey,
                        fontSize = 13.sp
                    )
                }
            }
        }
    }
}

