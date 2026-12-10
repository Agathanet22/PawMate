package com.example.pawmate.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

@Composable
fun ReportListScreen(
    viewModel: ReportViewModel,
    onAddClick: () -> Unit,
    onItemClick: (String) -> Unit,
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {
    val state by viewModel.list.collectAsState()

    LaunchedEffect(Unit) { viewModel.loadReports() }

    Column(
        Modifier
            .fillMaxSize()
            .background(ReportColors.Background)
            .systemBarsPadding()
    ) {
        Column(
            Modifier
                .weight(1f)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(16.dp))
            Row(
                Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Laporan Saya", fontSize = 24.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Riwayat laporan hewan terlantar",
                        fontSize = 12.sp,
                        color = ReportColors.TextGray
                    )
                }
                Button(
                    onClick = onAddClick,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ReportColors.Orange),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                ) {
                    Icon(Icons.Filled.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Buat Laporan", fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Spacer(Modifier.height(16.dp))

            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    state.isLoading && state.reports.isEmpty() ->
                        CircularProgressIndicator(
                            Modifier.align(Alignment.Center),
                            color = ReportColors.Teal
                        )

                    state.error != null && state.reports.isEmpty() ->
                        Column(
                            Modifier.align(Alignment.Center),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Text(state.error ?: "", color = ReportColors.Danger, fontSize = 13.sp)
                            Spacer(Modifier.height(8.dp))
                            Button(
                                onClick = { viewModel.loadReports() },
                                colors = ButtonDefaults.buttonColors(containerColor = ReportColors.Teal)
                            ) { Text("Coba lagi") }
                        }

                    state.reports.isEmpty() ->
                        Text(
                            "Belum ada laporan",
                            modifier = Modifier.align(Alignment.Center),
                            color = ReportColors.TextGray
                        )

                    else -> LazyColumn(
                        contentPadding = PaddingValues(bottom = 16.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(state.reports, key = { it.id }) { report ->
                            ReportItem(report) { onItemClick(report.id) }
                        }
                    }
                }
            }
        }

        ReportBottomNav(
            onHomeClick = onHomeClick,
            onProfileClick = onProfileClick
        )
    }
}

@Composable
private fun ReportItem(report: AnimalReport, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        border = BorderStroke(1.dp, ReportColors.Border)
    ) {
        Column(Modifier.padding(14.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(ReportColors.Teal.copy(alpha = 0.12f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        Icons.Filled.Pets,
                        contentDescription = null,
                        tint = ReportColors.Teal,
                        modifier = Modifier.size(18.dp)
                    )
                }
                Spacer(Modifier.width(10.dp))
                Column(Modifier.weight(1f)) {
                    Text(report.animalType, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    Text(
                        formatReportDate(report.createdAt),
                        fontSize = 11.sp,
                        color = ReportColors.TextGray
                    )
                }
                StatusBadge(report.status)
            }
            Spacer(Modifier.height(8.dp))
            Text(
                report.description,
                fontSize = 13.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(Modifier.height(10.dp))
            HorizontalDivider(color = ReportColors.Border)
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Filled.LocationOn,
                    contentDescription = null,
                    tint = ReportColors.Teal,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(Modifier.width(4.dp))
                Text(
                    report.location,
                    fontSize = 12.sp,
                    color = ReportColors.TextGray,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}