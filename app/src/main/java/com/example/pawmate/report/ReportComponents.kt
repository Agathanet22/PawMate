@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.pawmate.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.outlined.Email
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import java.time.OffsetDateTime
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

// Kalau PawMate sudah punya theme/warna sendiri, ganti nilai di sini.
object ReportColors {
    val Background = Color(0xFFFFF8EC)
    val Teal = Color(0xFF147D6F)
    val Orange = Color(0xFFF59E1B)
    val Blue = Color(0xFF3A7CB8)
    val Green = Color(0xFF2E9B5E)
    val Border = Color(0xFFEADFCB)
    val TextDark = Color(0xFF1E1E1E)
    val TextGray = Color(0xFF7A746B)
    val PhotoBox = Color(0xFFF9E8D8)
    val Danger = Color(0xFFD32F2F)
}

@Composable
fun StatusBadge(status: String) {
    val handled = status == ReportStatus.HANDLED
    Surface(
        color = if (handled) ReportColors.Green else ReportColors.Blue,
        shape = RoundedCornerShape(6.dp)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (handled) Icons.Filled.CheckCircle else Icons.Outlined.Email,
                contentDescription = null,
                tint = Color.White,
                modifier = Modifier.size(12.dp)
            )
            Text(
                ReportStatus.label(status),
                color = Color.White,
                fontSize = 10.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
fun BackCircleButton(onClick: () -> Unit) {
    Surface(
        onClick = onClick,
        shape = CircleShape,
        color = Color.White,
        border = BorderStroke(1.dp, ReportColors.Border),
        modifier = Modifier.size(40.dp)
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Kembali",
                tint = ReportColors.TextDark,
                modifier = Modifier.size(20.dp)
            )
        }
    }
}

fun formatReportDate(iso: String?, full: Boolean = false): String {
    if (iso.isNullOrBlank()) return "-"
    return runCatching {
        OffsetDateTime.parse(iso)
            .atZoneSameInstant(ZoneId.systemDefault())
            .format(
                DateTimeFormatter.ofPattern(
                    if (full) "d MMMM yyyy" else "d MMM yyyy",
                    Locale("id", "ID")
                )
            )
    }.getOrElse { iso.take(10) }
}