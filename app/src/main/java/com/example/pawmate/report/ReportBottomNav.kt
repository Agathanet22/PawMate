package com.example.pawmate.report

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.dp
import com.example.pawmate.R
import com.example.pawmate.ui.theme.PawAccent
import com.example.pawmate.ui.theme.PawPrimary
import com.example.pawmate.ui.theme.PawTextPrimary

@Composable
fun ReportBottomNav(
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 16.dp, end = 16.dp, bottom = 16.dp, top = 4.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(PawPrimary)
            .padding(horizontal = 12.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        ReportNavItem(R.drawable.ic_home, "Beranda", onClick = onHomeClick)

        // Adopsi masih placeholder (sama kayak di layar lain), jadi dimatikan
        ReportNavItem(R.drawable.ic_adoption, "Adopsi", enabled = false, onClick = {})

        // Tab Laporan = tab aktif
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(PawAccent)
                .padding(horizontal = 12.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_report),
                contentDescription = null,
                tint = PawTextPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = "Laporan",
                style = MaterialTheme.typography.labelMedium,
                color = PawTextPrimary
            )
        }

        ReportNavItem(R.drawable.ic_profile, "Profil", onClick = onProfileClick)
    }
}

@Composable
private fun ReportNavItem(
    icon: Int,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(enabled = enabled, onClick = onClick)
            .padding(horizontal = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = Color.White
        )
    }
}