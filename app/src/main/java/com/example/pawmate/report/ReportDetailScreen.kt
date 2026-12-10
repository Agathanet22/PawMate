@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.pawmate.report

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Pets
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
@Composable
fun ReportDetailScreen(
    reportId: String,
    viewModel: ReportViewModel,
    onBack: () -> Unit
) {
    val state by viewModel.detail.collectAsState()
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(reportId) { viewModel.loadDetail(reportId) }

    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) {
            viewModel.clearDetail()
            onBack()
        }
    }

    val report = state.report
    val isOwner = report != null && report.userId == viewModel.currentUserId()

    Scaffold(
        containerColor = ReportColors.Background,
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Detail Laporan", fontSize = 16.sp, fontWeight = FontWeight.SemiBold) },
                navigationIcon = {
                    Box(Modifier.padding(start = 16.dp)) { BackCircleButton(onBack) }
                },
                colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                    containerColor = ReportColors.Background
                )
            )
        }
    ) { padding ->
        Box(Modifier.padding(padding).fillMaxSize()) {
            when {
                state.isLoading ->
                    CircularProgressIndicator(Modifier.align(Alignment.Center), color = ReportColors.Teal)

                report == null ->
                    Text(
                        state.error ?: "Laporan tidak ditemukan",
                        modifier = Modifier.align(Alignment.Center),
                        color = ReportColors.Danger
                    )

                else -> Column(
                    Modifier
                        .padding(horizontal = 16.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    // Foto
                    if (report.imageUrl != null) {
                        AsyncImage(
                            model = report.imageUrl,
                            contentDescription = "Foto hewan",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                        )
                    } else {
                        Box(
                            Modifier
                                .fillMaxWidth()
                                .height(200.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(ReportColors.PhotoBox),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                Icons.Filled.Pets,
                                contentDescription = null,
                                tint = ReportColors.Teal,
                                modifier = Modifier.size(48.dp)
                            )
                        }
                    }

                    // Info
                    Card(
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White),
                        border = BorderStroke(1.dp, ReportColors.Border)
                    ) {
                        Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.Top
                            ) {
                                Column {
                                    SmallLabel("Jenis Hewan")
                                    Text(report.animalType, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                                }
                                StatusBadge(report.status)
                            }
                            HorizontalDivider(color = ReportColors.Border)

                            SmallLabel("Lokasi Penemuan")
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Filled.LocationOn,
                                    contentDescription = null,
                                    tint = ReportColors.Teal,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(report.location, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            }
                            HorizontalDivider(color = ReportColors.Border)

                            SmallLabel("Deskripsi Kondisi")
                            Text(report.description, fontSize = 13.sp)
                            HorizontalDivider(color = ReportColors.Border)

                            Row(
                                Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text("Tanggal Laporan", fontSize = 12.sp, color = ReportColors.TextGray)
                                Text(
                                    formatReportDate(report.createdAt, full = true),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.SemiBold
                                )
                            }
                        }
                    }

                    state.error?.let { Text(it, color = ReportColors.Danger, fontSize = 12.sp) }

                    // Aksi tambahan (nggak ada di prototype): hanya pemilik laporan
                    if (isOwner) {
                        if (report.status != ReportStatus.HANDLED) {
                            OutlinedButton(
                                onClick = { viewModel.updateStatus(report.id, ReportStatus.HANDLED) },
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, ReportColors.Teal),
                                modifier = Modifier.fillMaxWidth().height(48.dp)
                            ) {
                                Text("Tandai Sudah Ditangani", color = ReportColors.Teal, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        OutlinedButton(
                            onClick = { showDeleteDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, ReportColors.Danger),
                            modifier = Modifier.fillMaxWidth().height(48.dp)
                        ) {
                            Icon(Icons.Filled.Delete, null, tint = ReportColors.Danger, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hapus Laporan", color = ReportColors.Danger, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    Spacer(Modifier.height(16.dp))
                }
            }
        }
    }

    if (showDeleteDialog && report != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Hapus laporan?") },
            text = { Text("Laporan yang dihapus tidak bisa dikembalikan.") },
            confirmButton = {
                TextButton(onClick = {
                    showDeleteDialog = false
                    viewModel.deleteReport(report.id)
                }) { Text("Hapus", color = ReportColors.Danger) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun SmallLabel(text: String) {
    Text(text, fontSize = 11.sp, color = ReportColors.TextGray)
}