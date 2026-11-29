package com.example.pawmate.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.pawmate.ui.theme.*

// Brand PawMate
@Composable
fun PawBrand(
    modifier: Modifier = Modifier
) {
    Row(
        modifier = modifier
            .background(
                color = PawPrimaryLight,
                shape = RoundedCornerShape(50.dp)
            )
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),

        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🐾",
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = "PawMate",
            style = MaterialTheme.typography.titleMedium,
            color = PawPrimaryDark
        )
    }
}

// Card reusable
@Composable
fun PawCard(
    modifier: Modifier = Modifier,
    content: @Composable ColumnScope.() -> Unit
) {
    Card(
        modifier = modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = PawSurface
        ),

        border = BorderStroke(
            width = 1.dp,
            color = PawBorder
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {
        Column(
            modifier = Modifier.padding(24.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            content = content
        )
    }
}

// Loading state
@Composable
fun PawLoading(
    message: String = "Memuat data...",
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(36.dp),
            color = PawPrimary,
            trackColor = PawPrimaryLight,
            strokeWidth = 3.dp
        )

        Text(
            text = message,
            style = MaterialTheme.typography.bodyMedium,
            color = PawTextSecondary
        )
    }
}

// Pesan error
@Composable
fun PawErrorMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        color = MaterialTheme.colorScheme.errorContainer
    ) {
        Text(
            text = message,

            modifier = Modifier.padding(12.dp),

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onErrorContainer
        )
    }
}

// Pesan berhasil
@Composable
fun PawSuccessMessage(
    message: String,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier.fillMaxWidth(),

        shape = RoundedCornerShape(14.dp),

        color = PawPrimaryLight
    ) {
        Text(
            text = message,

            modifier = Modifier.padding(12.dp),

            style = MaterialTheme.typography.bodySmall,

            color = PawPrimaryDark
        )
    }
}

// Empty state
@Composable
fun PawEmptyState(
    title: String,
    description: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(24.dp),

        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "🐾",
            style = MaterialTheme.typography.displayLarge
        )

        Text(
            text = title,
            style = MaterialTheme.typography.titleLarge,
            color = PawTextPrimary,
            textAlign = TextAlign.Center
        )

        Text(
            text = description,
            style = MaterialTheme.typography.bodyMedium,
            color = PawTextSecondary,
            textAlign = TextAlign.Center
        )
    }
}