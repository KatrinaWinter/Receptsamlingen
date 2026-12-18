
package com.example.receptsamlingen.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFF8EF))
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 28.dp, vertical = 24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {

        Image(
            painter = painterResource(R.drawable.receptsamlingen_logo),
            contentDescription = "Receptsamlingen",
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 190.dp)
        )

        Spacer(modifier = Modifier.height(32.dp))

        Text(
            text = "Känner du igen känslan?",
            fontFamily = Paprika,
            fontSize = 23.sp,
            color = Color(0xFF354C3B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Du vet det där receptet som du hittade på nätet, lagade och tyckte så mycket om – men nu kan du inte hitta det igen?\n\nVar det på en blogg? En matsida? Eller kanske någonstans på Instagram?",
            fontFamily = HappyMonkey,
            fontSize = 15.sp,
            lineHeight = 24.sp,
            color = Color(0xFF354C3B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(20.dp))

        Text(
            text = "Låt Receptsamlingen hjälpa dig!",
            fontFamily = Paprika,
            fontSize = 18.sp,
            color = Color(0xFF52694E),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Spara länkarna till dina favoritrecept och samla allt på ett och samma ställe. Då slipper du leta nästa gång du blir sugen på att laga något riktigt gott.",
            fontFamily = HappyMonkey,
            fontSize = 14.sp,
            lineHeight = 22.sp,
            color = Color(0xFF354C3B),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(24.dp))

        Text(
            text = "Dina favoritrecept, alltid nära till hands.",
            fontFamily = Paprika,
            fontSize = 16.sp,
            color = Color(0xFF71866A),
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.height(32.dp))

        Button(
            onClick = onGetStarted,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = MaterialTheme.shapes.extraLarge,
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFF71866A),
                contentColor = Color.White
            )
        ) {
            Text(
                text = "Kom igång!",
                fontFamily = HappyMonkey,
                fontSize = 16.sp
            )
        }
    }
}


