
package com.example.pawmate.ui.adopter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawmate.R
import com.example.pawmate.data.model.AdoptionRequest
import com.example.pawmate.data.model.Animal
import com.example.pawmate.ui.components.PawAnimalImage
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AdoptionViewModel

@Composable
fun AdoptionDetailScreen(
    requestId: String,
    onBack: () -> Unit,
    adoptionViewModel: AdoptionViewModel = viewModel()
) {

    val state by adoptionViewModel.uiState
        .collectAsStateWithLifecycle()

    var initialized by remember(requestId) {
        mutableStateOf(false)
    }

    var showCancelDialog by rememberSaveable(requestId) {
        mutableStateOf(false)
    }

    // Mengambil detail pengajuan berdasarkan ID
    LaunchedEffect(requestId) {
        adoptionViewModel.loadRequestDetail(requestId)
        initialized = true
    }

    val request = state.selectedRequest
        ?.takeIf { it.id == requestId }

    val animal = request?.let {
        state.animals[it.animalId]
    }

    val imageUrl = request?.let {
        state.imageUrls[it.animalId]
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        AdoptionDetailHeader(
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // LOADING STATE

                !initialized ||
                        (state.isLoading && request == null) -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        PawLoading(
                            message = "Memuat detail pengajuan..."
                        )
                    }
                }

                // ERROR DAN EMPTY STATE

                request == null -> {

                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(24.dp),

                        horizontalAlignment =
                            Alignment.CenterHorizontally,

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(
                            text = "Pengajuan Tidak Dapat Dimuat",

                            style =
                                MaterialTheme.typography.titleMedium,

                            fontWeight = FontWeight.Bold,

                            color = PawTextPrimary,

                            textAlign = TextAlign.Center
                        )

                        Text(
                            text = state.error
                                ?: "Informasi pengajuan tidak tersedia.",

                            color = PawTextSecondary,

                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                adoptionViewModel
                                    .loadRequestDetail(requestId)
                            },

                            colors = ButtonDefaults.buttonColors(
                                containerColor = PawPrimary
                            )
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                // SUCCESS STATE

                else -> {

                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        // Status pengajuan saat ini
                        AdoptionCurrentStatusCard(
                            request = request
                        )

                        // Informasi hewan
                        AdoptionDetailAnimalCard(
                            animal = animal,
                            imageUrl = imageUrl
                        )

                        // Informasi alasan dan pengalaman
                        AdoptionInformationCard(
                            request = request
                        )

                        // Error saat pembatalan
                        state.error?.let { error ->

                            AdoptionDetailMessage(
                                message = error,
                                backgroundColor =
                                    Color(0xFFFFE3E0),

                                textColor =
                                    Color(0xFFB93E3E)
                            )

                            OutlinedButton(
                                onClick = {
                                    adoptionViewModel
                                        .loadRequestDetail(requestId)
                                },
                                enabled = !state.isLoading,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text("Muat Ulang Pengajuan")
                            }
                        }

                        // Pesan keberhasilan
                        state.message?.let { message ->

                            AdoptionDetailMessage(
                                message = message,

                                backgroundColor =
                                    PawPrimaryLight,

                                textColor =
                                    PawPrimaryDark
                            )
                        }
                    }
                }
            }
        }

        // Pembatalan hanya untuk pengajuan pending

        if (request?.status == "pending") {

            HorizontalDivider(
                color = PawBorder
            )

            OutlinedButton(
                onClick = {
                    showCancelDialog = true
                },

                enabled = !state.isLoading,

                modifier = Modifier
                    .padding(16.dp)
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = RoundedCornerShape(16.dp),

                border = BorderStroke(
                    1.dp,
                    Color(0xFFC74444)
                ),

                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = Color.White,
                    contentColor = Color(0xFFC74444)
                )
            ) {

                if (state.isLoading) {

                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),

                        strokeWidth = 2.dp,

                        color = Color(0xFFC74444)
                    )

                    Spacer(
                        modifier = Modifier.width(8.dp)
                    )

                    Text("Memproses...")

                } else {

                    Text(
                        text = "⊗  Batalkan Pengajuan",

                        style =
                            MaterialTheme.typography.labelLarge
                    )
                }
            }
        }
    }

    // Dialog konfirmasi pembatalan

    if (showCancelDialog &&
        request?.status == "pending"
    ) {

        AlertDialog(
            onDismissRequest = {
                showCancelDialog = false
            },

            title = {
                Text(
                    text = "Batalkan Pengajuan?",

                    fontWeight = FontWeight.Bold,

                    color = PawTextPrimary
                )
            },

            text = {
                Text(
                    "Apakah Anda yakin ingin membatalkan " +
                            "pengajuan adopsi untuk " +
                            "${animal?.name ?: "hewan ini"}? " +
                            "Pengajuan akan tetap tersimpan " +
                            "dalam riwayat adopsi.",

                    color = PawTextSecondary
                )
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showCancelDialog = false
                    }
                ) {
                    Text(
                        text = "Kembali",
                        color = PawTextPrimary
                    )
                }
            },

            confirmButton = {

                Button(
                    onClick = {
                        showCancelDialog = false

                        adoptionViewModel
                            .cancelAdoption(requestId)
                    },

                    enabled = !state.isLoading,

                    colors = ButtonDefaults.buttonColors(
                        containerColor =
                            Color(0xFFC74444)
                    )
                ) {
                    Text("Ya, Batalkan")
                }
            },

            containerColor = Color.White
        )
    }
}

// HEADER DETAIL PENGAJUAN

@Composable
private fun AdoptionDetailHeader(
    onBack: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        IconButton(
            onClick = onBack,

            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(
                    1.dp,
                    PawBorder,
                    CircleShape
                )
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_back
                ),

                contentDescription = "Kembali",

                tint = PawTextPrimary,

                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = "Detail Pengajuan",

            modifier = Modifier.weight(1f),

            style =
                MaterialTheme.typography.titleMedium,

            color = PawTextPrimary,

            textAlign = TextAlign.Center
        )

        Spacer(
            modifier = Modifier.width(48.dp)
        )
    }
}

// KARTU STATUS PENGAJUAN

@Composable
private fun AdoptionCurrentStatusCard(
    request: AdoptionRequest
) {

    val description = when (request.status) {

        "pending" ->
            "Pengajuan Anda sedang ditinjau oleh relawan. " +
                    "Anda masih dapat membatalkan pengajuan " +
                    "selama status masih Menunggu."

        "approved" ->
            "Selamat! Pengajuan adopsi Anda telah " +
                    "disetujui oleh relawan."

        "rejected" ->
            "Pengajuan adopsi Anda belum dapat " +
                    "disetujui oleh relawan."

        "cancelled" ->
            "Anda telah membatalkan pengajuan " +
                    "adopsi ini."

        else ->
            "Status pengajuan belum diketahui."
    }

    AdoptionDetailCard {

        Row(
            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Status Saat Ini",

                modifier = Modifier.weight(1f),

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawTextSecondary
            )

            AdoptionStatusBadge(
                status = request.status
            )
        }

        Text(
            text = description,

            style =
                MaterialTheme.typography.bodyMedium,

            color = PawTextPrimary
        )

        Text(
            text = "Tanggal pengajuan: ${
                formatAdoptionDate(request.createdAt)
            }",

            style =
                MaterialTheme.typography.bodySmall,

            color = PawTextSecondary
        )

        if (
            request.status == "rejected" &&
            !request.rejectionReason.isNullOrBlank()
        ) {

            HorizontalDivider(
                color = PawBorder
            )

            Text(
                text = "Alasan Penolakan",

                fontWeight = FontWeight.SemiBold,

                color = Color(0xFFC74444)
            )

            Text(
                text = request.rejectionReason.orEmpty(),

                style =
                    MaterialTheme.typography.bodyMedium,

                color = PawTextPrimary
            )
        }
    }
}

// KARTU INFORMASI HEWAN

@Composable
private fun AdoptionDetailAnimalCard(
    animal: Animal?,
    imageUrl: String?
) {

    val species = when (animal?.species) {
        "dog" -> "Anjing"
        "cat" -> "Kucing"
        else -> "Hewan"
    }

    val gender = when (animal?.gender) {
        "male" -> "Jantan"
        "female" -> "Betina"
        else -> null
    }

    AdoptionDetailCard {

        Row(
            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            PawAnimalImage(
                imageUrl = imageUrl,

                contentDescription =
                    "Foto ${animal?.name ?: "hewan"}",

                modifier = Modifier
                    .size(80.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = animal?.name
                        ?: "Informasi Hewan",

                    fontSize = 20.sp,

                    fontWeight = FontWeight.Bold,

                    color = PawTextPrimary
                )

                if (animal != null) {

                    Text(
                        text = listOfNotNull(
                            species,
                            animal.breed?.takeIf {
                                it.isNotBlank()
                            },
                            "${animal.ageMonths} Bulan",
                            gender
                        ).joinToString(" · "),

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = PawTextSecondary
                    )

                    Row(
                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Icon(
                            painter = painterResource(
                                R.drawable.ic_location
                            ),

                            contentDescription = null,

                            tint = PawTextSecondary,

                            modifier = Modifier.size(16.dp)
                        )

                        Text(
                            text = animal.location,

                            style =
                                MaterialTheme.typography.bodySmall,

                            color = PawTextSecondary
                        )
                    }

                } else {

                    Text(
                        text = "Informasi hewan tidak tersedia.",

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = PawTextSecondary
                    )
                }
            }
        }
    }
}

// KARTU ALASAN DAN PENGALAMAN

@Composable
private fun AdoptionInformationCard(
    request: AdoptionRequest
) {

    AdoptionDetailCard {

        Text(
            text = "Alasan Mengadopsi",

            style =
                MaterialTheme.typography.labelMedium,

            color = PawTextSecondary
        )

        Text(
            text = request.reason,

            style =
                MaterialTheme.typography.bodyMedium,

            color = PawTextPrimary
        )

        HorizontalDivider(
            color = PawBorder
        )

        Text(
            text = "Pengalaman Merawat Hewan",

            style =
                MaterialTheme.typography.labelMedium,

            color = PawTextSecondary
        )

        Text(
            text = request.experience,

            style =
                MaterialTheme.typography.bodyMedium,

            color = PawTextPrimary
        )
    }
}

// KOMPONEN KARTU YANG DAPAT DIGUNAKAN ULANG

@Composable
private fun AdoptionDetailCard(
    content: @Composable ColumnScope.() -> Unit
) {

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            PawBorder
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(10.dp),

            content = content
        )
    }
}

// PESAN ERROR DAN SUCCESS

@Composable
private fun AdoptionDetailMessage(
    message: String,
    backgroundColor: Color,
    textColor: Color
) {

    Text(
        text = message,

        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .padding(14.dp),

        style =
            MaterialTheme.typography.bodySmall,

        color = textColor
    )
}
