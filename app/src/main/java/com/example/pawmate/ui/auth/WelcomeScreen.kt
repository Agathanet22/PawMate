package com.example.pawmate.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.pawmate.R
import com.example.pawmate.ui.components.*
import com.example.pawmate.ui.theme.*

@Composable
fun WelcomeScreen(
    onGetStarted: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(bottom = 32.dp),

        horizontalAlignment = Alignment.CenterHorizontally
    ) {

        BoxWithConstraints(
            modifier = Modifier.fillMaxWidth()
        ) {
            val width = maxWidth
            val scale = width / 390.dp

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(380.dp * scale)
                    .clip(
                        RoundedCornerShape(
                            topStart = 24.dp,
                            topEnd = 24.dp,
                            bottomStart = width / 2,
                            bottomEnd = width / 2
                        )
                    )
                    .background(PawPrimary)
            ) {

                // Lingkaran oranye
                Box(
                    modifier = Modifier
                        .offset(
                            x = (-40).dp * scale,
                            y = (-40).dp * scale
                        )
                        .size(176.dp * scale)
                        .clip(CircleShape)
                        .background(PawAccent)
                )

                // Anak anjing
                WelcomeAnimalImage(
                    imageRes = R.drawable.welcome_puppy,
                    description = "Anak anjing",
                    size = 64.dp * scale,
                    borderWidth = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(
                            start = 24.dp * scale,
                            top = 24.dp * scale
                        )
                )

                // Kucing
                WelcomeAnimalImage(
                    imageRes = R.drawable.welcome_cat,
                    description = "Kucing",
                    size = 80.dp * scale,
                    borderWidth = 4.dp,
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(
                            end = 24.dp * scale,
                            top = 24.dp * scale
                        )
                )

                // Golden Retriever
                WelcomeAnimalImage(
                    imageRes = R.drawable.welcome_golden,
                    description = "Golden Retriever",
                    size = 208.dp * scale,
                    borderWidth = 8.dp,
                    modifier = Modifier
                        .align(Alignment.Center)
                        .offset(y = 3.5.dp * scale)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Logo PawMate
        Row(
            modifier = Modifier
                .background(
                    PawPrimaryLight,
                    CircleShape
                )
                .padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                ),

            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Image(
                painter = painterResource(R.drawable.paw_logo),
                contentDescription = null,
                modifier = Modifier.size(20.dp)
            )

            Text(
                text = "PawMate",
                style = MaterialTheme.typography.titleMedium,
                color = PawPrimaryDark
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Judul
        Text(
            text = "Every Paw\nDeserves a Home.",
            style = MaterialTheme.typography.displayMedium,
            color = PawTextPrimary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )

        Spacer(modifier = Modifier.height(8.dp))

        // Deskripsi
        Text(
            text = "Temukan teman baru yang membutuhkan rumah penuh kasih, ajukan adopsi dengan mudah, atau bantu laporkan hewan terlantar di sekitarmu.",
            style = MaterialTheme.typography.bodyMedium,
            color = PawTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 32.dp)
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Tombol Mulai Sekarang
        PawButton(
            text = "Mulai Sekarang",
            onClick = onGetStarted,
            type = PawButtonType.ACCENT,
            modifier = Modifier.padding(horizontal = 24.dp),
            leadingIcon = {
                Image(
                    painter = painterResource(
                        R.drawable.welcome_arrow
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
            }
        )

        Spacer(modifier = Modifier.height(8.dp))

        Text(
            text = "Platform Adopsi & Pelaporan Hewan Terlantar",
            style = MaterialTheme.typography.bodySmall,
            color = PawTextSecondary,
            textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
    }
}

@Composable
private fun WelcomeAnimalImage(
    imageRes: Int,
    description: String,
    size: Dp,
    borderWidth: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(PawSurface)
            .padding(borderWidth)
    ) {
        Image(
            painter = painterResource(imageRes),
            contentDescription = description,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxSize()
                .clip(CircleShape)
        )
    }
}