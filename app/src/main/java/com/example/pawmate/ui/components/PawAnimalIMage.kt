package com.example.pawmate.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.pawmate.R
import com.example.pawmate.ui.theme.*

@Composable
fun PawAnimalImage(
    imageUrl: Any?,
    contentDescription: String,
    modifier: Modifier = Modifier
) {
    var isLoading by remember(imageUrl) {
        mutableStateOf(imageUrl != null)
    }

    var isError by remember(imageUrl) {
        mutableStateOf(false)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(160.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(PawPrimaryLight),

        contentAlignment = Alignment.Center
    ) {

        if (imageUrl != null) {

            AsyncImage(
                model = imageUrl,
                contentDescription = contentDescription,
                contentScale = ContentScale.Crop,

                modifier = Modifier.fillMaxSize(),

                onLoading = {
                    isLoading = true
                    isError = false
                },

                onSuccess = {
                    isLoading = false
                    isError = false
                },

                onError = {
                    isLoading = false
                    isError = true
                }
            )
        }

        // Loading foto
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(28.dp),
                color = PawPrimary,
                strokeWidth = 3.dp
            )
        }

        // Foto kosong atau gagal dimuat
        if (imageUrl == null || isError) {

            Column(
                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Image(
                    painter = painterResource(
                        R.drawable.paw_logo
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(36.dp)
                )

                Text(
                    text = if (isError) {
                        "Foto gagal dimuat"
                    } else {
                        "Foto belum tersedia"
                    },

                    style = MaterialTheme.typography.bodySmall,
                    color = PawTextSecondary
                )
            }
        }
    }
}