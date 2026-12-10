
package com.example.pawmate.ui.adopter

import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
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
fun MyAdoptionsScreen(
    onFindAnimal: () -> Unit,
    onRequestClick: ((String) -> Unit)? = null,
    adoptionViewModel: AdoptionViewModel = viewModel(),
    onHomeClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    val state by adoptionViewModel.uiState
        .collectAsStateWithLifecycle()

    var initialized by remember {
        mutableStateOf(false)
    }

    // Mengambil daftar pengajuan dari Supabase
    LaunchedEffect(Unit) {
        adoptionViewModel.loadMyRequests()
        initialized = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        MyAdoptionsHeader(
            onFindAnimal = onFindAnimal
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // LOADING STATE

                !initialized || state.isLoading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        PawLoading(
                            message = "Memuat pengajuan adopsi..."
                        )
                    }
                }

                // ERROR STATE

                state.error != null -> {

                    AdoptionListMessage(
                        title = "Gagal Memuat Pengajuan",
                        description = state.error.orEmpty(),
                        buttonText = "Coba Lagi",
                        onClick = {
                            adoptionViewModel.loadMyRequests()
                        }
                    )
                }

                // EMPTY STATE

                state.myRequests.isEmpty() -> {

                    AdoptionListMessage(
                        title = "Belum Ada Pengajuan",
                        description =
                            "Anda belum mengajukan adopsi. " +
                                    "Temukan hewan yang membutuhkan rumah baru.",
                        buttonText = "Cari Hewan",
                        onClick = onFindAnimal
                    )
                }

                // SUCCESS STATE

                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            top = 8.dp,
                            bottom = 24.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = state.myRequests,
                            key = { request -> request.id }
                        ) { request ->

                            AdoptionRequestCard(
                                request = request,

                                animal =
                                    state.animals[request.animalId],

                                imageUrl =
                                    state.imageUrls[request.animalId],

                                clickable = onRequestClick != null,

                                onClick = {
                                    onRequestClick?.invoke(request.id)
                                }
                            )
                        }
                    }
                }
            }
        }

        AdopterBottomNavigation(
            selectedTab = "adoption",
            onHomeClick = onHomeClick,
            onAdoptionClick = {},
            onProfileClick = onProfileClick
        )
    }
}

// HEADER HALAMAN ADOPSI SAYA

@Composable
private fun MyAdoptionsHeader(
    onFindAnimal: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = "Adopsi Saya",
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawTextPrimary
            )

            Text(
                text = "Pantau status pengajuan adopsimu",
                style = MaterialTheme.typography.bodySmall,
                color = PawTextSecondary
            )
        }

        Button(
            onClick = onFindAnimal,

            shape = CircleShape,

            contentPadding = PaddingValues(
                horizontal = 12.dp,
                vertical = 8.dp
            ),

            colors = ButtonDefaults.buttonColors(
                containerColor = PawPrimaryLight,
                contentColor = PawPrimaryDark
            )
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_adoption
                ),
                contentDescription = null,
                modifier = Modifier.size(18.dp)
            )

            Spacer(
                modifier = Modifier.width(6.dp)
            )

            Text(
                text = "Cari Hewan",
                style = MaterialTheme.typography.labelMedium
            )
        }
    }
}

// KARTU PENGAJUAN ADOPSI

@Composable
private fun AdoptionRequestCard(
    request: AdoptionRequest,
    animal: Animal?,
    imageUrl: String?,
    clickable: Boolean,
    onClick: () -> Unit
) {

    val species = when (animal?.species) {
        "dog" -> "Anjing"
        "cat" -> "Kucing"
        else -> "Hewan"
    }

    val speciesAndBreed = listOfNotNull(
        species,
        animal?.breed?.takeIf {
            it.isNotBlank()
        }
    ).joinToString(" ")

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = clickable,
                onClick = onClick
            ),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            PawBorder
        )
    ) {

        Row(
            modifier = Modifier.padding(12.dp),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            PawAnimalImage(
                imageUrl = imageUrl,

                contentDescription =
                    "Foto ${animal?.name ?: "hewan"}",

                modifier = Modifier
                    .size(76.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(5.dp)
            ) {

                Row(
                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(
                        text = animal?.name ?: "Informasi Hewan",

                        modifier = Modifier.weight(1f),

                        style =
                            MaterialTheme.typography.titleMedium,

                        fontWeight = FontWeight.SemiBold,

                        color = PawTextPrimary
                    )

                    AdoptionStatusBadge(
                        status = request.status
                    )
                }

                Text(
                    text = listOfNotNull(
                        speciesAndBreed,
                        animal?.location
                    ).joinToString(" · "),

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary
                )

                Text(
                    text = "Diajukan ${
                        formatAdoptionDate(request.createdAt)
                    }",

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary
                )
            }
        }
    }
}

// BADGE STATUS PENGAJUAN

@Composable
fun AdoptionStatusBadge(
    status: String
) {

    val label = when (status) {
        "pending" -> "Menunggu"
        "approved" -> "Disetujui"
        "rejected" -> "Ditolak"
        "cancelled" -> "Dibatalkan"
        else -> "Tidak diketahui"
    }

    val backgroundColor = when (status) {
        "pending" -> PawAccent
        "approved" -> Color(0xFF32865B)
        "rejected" -> Color(0xFFC74444)
        "cancelled" -> Color(0xFFE4E4E4)
        else -> PawBorder
    }

    val textColor = when (status) {
        "approved", "rejected" -> Color.White
        else -> PawTextPrimary
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp
            )
    ) {

        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = textColor
        )
    }
}

// TAMPILAN ERROR DAN EMPTY STATE

@Composable
private fun AdoptionListMessage(
    title: String,
    description: String,
    buttonText: String,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),

        contentAlignment = Alignment.Center
    ) {

        Column(
            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(PawPrimaryLight),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_adoption
                    ),

                    contentDescription = null,
                    tint = PawPrimary,
                    modifier = Modifier.size(34.dp)
                )
            }

            Text(
                text = title,

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold,

                color = PawTextPrimary,

                textAlign = TextAlign.Center
            )

            Text(
                text = description,

                style =
                    MaterialTheme.typography.bodyMedium,

                color = PawTextSecondary,

                textAlign = TextAlign.Center
            )

            Button(
                onClick = onClick,

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = PawPrimary
                )
            ) {

                Text(buttonText)
            }
        }
    }
}

// FORMAT TANGGAL PENGAJUAN

fun formatAdoptionDate(
    date: String?
): String {

    if (date.isNullOrBlank()) return "-"

    val parts = date.take(10).split("-")

    if (parts.size != 3) return "-"

    val months = listOf(
        "Jan", "Feb", "Mar",
        "Apr", "Mei", "Jun",
        "Jul", "Agu", "Sep",
        "Okt", "Nov", "Des"
    )

    val month = parts[1].toIntOrNull()
        ?: return "-"

    if (month !in 1..12) return "-"

    return "${parts[2]} ${months[month - 1]} ${parts[0]}"


}

@Preview(
    name = "Adoption Request Card",
    showBackground = true,
    backgroundColor = 0xFFF8F5EF,
    widthDp = 360
)
@Composable
private fun AdoptionRequestCardPreview() {
    MaterialTheme {
        AdoptionRequestCard(
            request = AdoptionRequest(
                id = "preview-001",
                adopterId = "adopter-001",
                animalId = "animal-001",
                reason = "Saya ingin memberikan rumah yang nyaman.",
                experience = "Pernah merawat hewan peliharaan.",
                status = "pending",
                createdAt = "2026-12-10T10:00:00Z"
            ),
            animal = null,
            imageUrl = null,
            clickable = true,
            onClick = {}
        )
    }
}
