package com.example.pawmate.ui.adopter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.pawmate.data.model.Animal
import com.example.pawmate.ui.components.PawAnimalImage
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel

@Composable
fun AnimalDetailScreen(
    animalId: String,
    onBack: () -> Unit,
    onAdoptionClick: ((String) -> Unit)? = null,
    animalViewModel: AnimalViewModel = viewModel()
) {

    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    var initialized by remember(animalId) {
        mutableStateOf(false)
    }

    // Mengambil detail berdasarkan ID hewan
    LaunchedEffect(animalId) {

        animalViewModel.loadAnimalDetail(animalId)

        initialized = true
    }

    val animal = state.selectedAnimal
        ?.takeIf { it.id == animalId }

    val isLoading =
        !initialized || state.isLoading

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        // Header halaman
        DetailHeader(
            onBack = onBack
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // Loading State
                isLoading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {

                        PawLoading(
                            message = "Memuat detail hewan..."
                        )
                    }
                }

                // Error State
                state.error != null -> {

                    DetailErrorState(
                        title = "Gagal Memuat Detail Hewan",

                        description =
                            "Periksa koneksi internet Anda " +
                                    "dan coba lagi.",

                        onRetry = {
                            animalViewModel
                                .loadAnimalDetail(animalId)
                        }
                    )
                }

                // Empty State
                animal == null -> {

                    DetailErrorState(
                        title = "Hewan Tidak Ditemukan",

                        description =
                            "Informasi hewan ini tidak tersedia.",

                        onRetry = {
                            animalViewModel
                                .loadAnimalDetail(animalId)
                        }
                    )
                }

                // Success State
                else -> {

                    AnimalDetailContent(
                        animal = animal,

                        imageUrl =
                            state.imageUrls[animal.id]
                    )
                }
            }
        }

        // Tombol pengajuan adopsi
        if (
            animal != null &&
            !isLoading &&
            state.error == null
        ) {

            DetailAdoptionBar(
                available =
                    animal.status == "available",

                enabled =
                    animal.status == "available" &&
                            onAdoptionClick != null,

                onClick = {
                    onAdoptionClick?.invoke(animal.id)
                }
            )
        }
    }
}

// HEADER DETAIL HEWAN

@Composable
private fun DetailHeader(
    onBack: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 12.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(
                    1.dp,
                    PawBorder,
                    CircleShape
                )
                .clickable {
                    onBack()
                },

            contentAlignment = Alignment.Center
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
            text = "Detail Hewan",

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

// KONTEN DETAIL HEWAN

@Composable
private fun AnimalDetailContent(
    animal: Animal,
    imageUrl: String?
) {

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = 24.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(20.dp)
    ) {

        // Foto utama hewan
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(256.dp)
                .clip(RoundedCornerShape(24.dp))
                .border(
                    1.dp,
                    PawBorder,
                    RoundedCornerShape(24.dp)
                )
        ) {

            PawAnimalImage(
                imageUrl = imageUrl,

                contentDescription =
                    "Foto ${animal.name}",

                modifier = Modifier.fillMaxSize()
            )
        }

        // Nama, lokasi, dan status
        AnimalIdentitySection(
            animal = animal
        )

        // Empat kartu atribut
        AnimalAttributesSection(
            animal = animal
        )

        // Deskripsi hewan
        AnimalDescriptionSection(
            animal = animal
        )
    }
}

// IDENTITAS HEWAN

@Composable
private fun AnimalIdentitySection(
    animal: Animal
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp),

        verticalAlignment =
            Alignment.Top
    ) {

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = animal.name,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawTextPrimary
            )

            Row(
                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(6.dp)
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_location
                    ),

                    contentDescription = null,
                    tint = PawTextSecondary,

                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = animal.location,

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = PawTextSecondary
                )
            }
        }

        AnimalStatusBadge(
            status = animal.status
        )
    }
}

// STATUS HEWAN

@Composable
private fun AnimalStatusBadge(
    status: String
) {

    val available = status == "available"

    val statusLabel = when (status) {
        "available" -> "Tersedia"
        "adopted" -> "Diadopsi"
        else -> "Tidak Tersedia"
    }

    val backgroundColor =
        if (available) {
            PawPrimaryLight
        } else {
            PawBorder
        }

    val textColor =
        if (available) {
            PawPrimaryDark
        } else {
            PawTextSecondary
        }

    Row(
        modifier = Modifier
            .clip(CircleShape)
            .background(backgroundColor)
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        if (available) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_available
                ),

                contentDescription = null,
                tint = textColor,

                modifier = Modifier.size(16.dp)
            )
        }

        Text(
            text = statusLabel,

            style =
                MaterialTheme.typography.labelMedium,

            color = textColor
        )
    }
}

// ATRIBUT HEWAN

@Composable
private fun AnimalAttributesSection(
    animal: Animal
) {

    val species = when (animal.species) {
        "dog" -> "Anjing"
        "cat" -> "Kucing"
        else -> "Lainnya"
    }

    val breed = animal.breed
        ?.takeIf { it.isNotBlank() }

    val speciesAndBreed =
        if (breed == null) {
            species
        } else {
            "$species\n$breed"
        }

    val gender = when (animal.gender) {
        "male" -> "Jantan"
        "female" -> "Betina"
        else -> "Tidak diketahui"
    }

    Column(
        modifier = Modifier.fillMaxWidth(),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            AnimalAttributeCard(
                title = "Spesies & Ras",

                value = speciesAndBreed,

                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            AnimalAttributeCard(
                title = "Jenis Kelamin",

                value = gender,

                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            AnimalAttributeCard(
                title = "Lokasi",

                value = animal.location,

                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )

            AnimalAttributeCard(
                title = "Perkiraan Usia",

                value =
                    formatDetailAge(animal.ageMonths),

                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
            )
        }
    }
}

// KARTU ATRIBUT

@Composable
private fun AnimalAttributeCard(
    title: String,
    value: String,
    modifier: Modifier = Modifier
) {

    Row(
        modifier = modifier
            .heightIn(min = 84.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(PawPrimary)
            .padding(12.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(10.dp)
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PawPrimaryDark),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_attribute
                ),

                contentDescription = null,
                tint = Color.White,

                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = title,

                style =
                    MaterialTheme.typography.labelMedium,

                color = Color.White
            )

            Text(
                text = value,

                style =
                    MaterialTheme.typography.titleMedium,

                color = Color.White
            )
        }
    }
}

// DESKRIPSI HEWAN

@Composable
private fun AnimalDescriptionSection(
    animal: Animal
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
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = "Tentang ${animal.name}",

                style =
                    MaterialTheme.typography.titleMedium,

                color = PawTextPrimary
            )

            Text(
                text = animal.description.ifBlank {
                    "Belum ada deskripsi hewan."
                },

                style =
                    MaterialTheme.typography.bodyMedium,

                color = PawTextSecondary
            )
        }
    }
}

// TOMBOL AJUKAN ADOPSI

@Composable
private fun DetailAdoptionBar(
    available: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(PawBackground)
    ) {

        HorizontalDivider(
            color = PawBorder
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = 16.dp,
                    vertical = 12.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Button(
                onClick = onClick,

                enabled = enabled,

                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp),

                shape = RoundedCornerShape(16.dp),

                colors = ButtonDefaults.buttonColors(
                    containerColor = PawAccent,

                    contentColor = PawTextPrimary,

                    disabledContainerColor =
                        PawAccent.copy(alpha = 0.65f),

                    disabledContentColor =
                        PawTextPrimary.copy(alpha = 0.7f)
                )
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_submit_adoption
                    ),

                    contentDescription = null,

                    modifier = Modifier.size(20.dp)
                )

                Spacer(
                    modifier = Modifier.width(8.dp)
                )

                Text(
                    text =
                        if (available) {
                            "Ajukan Adopsi"
                        } else {
                            "Hewan Tidak Tersedia"
                        },

                    style =
                        MaterialTheme.typography.labelLarge
                )
            }

            if (available && !enabled) {

                Text(
                    text =
                        "Fitur pengajuan adopsi belum diaktifkan.",

                    modifier = Modifier.fillMaxWidth(),

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary,

                    textAlign = TextAlign.Center
                )
            }
        }
    }
}

// ERROR DAN EMPTY STATE

@Composable
private fun DetailErrorState(
    title: String,
    description: String,
    onRetry: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),

        contentAlignment = Alignment.Center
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
                modifier = Modifier.padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC74444)),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        painter = painterResource(
                            R.drawable.ic_cloud_off
                        ),

                        contentDescription = null,
                        tint = Color.White,

                        modifier = Modifier.size(32.dp)
                    )
                }

                Text(
                    text = title,

                    style =
                        MaterialTheme.typography.titleMedium,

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
                    onClick = onRetry,

                    shape = RoundedCornerShape(16.dp),

                    colors = ButtonDefaults.buttonColors(
                        containerColor = PawPrimary
                    )
                ) {

                    Text("Coba Lagi")
                }
            }
        }
    }
}

// FORMAT USIA HEWAN

private fun formatDetailAge(
    months: Int
): String {

    val years = months / 12
    val remainingMonths = months % 12

    return when {

        years == 0 ->
            "$months Bulan"

        remainingMonths == 0 ->
            "$years Tahun"

        else ->
            "$years Tahun $remainingMonths Bulan"
    }
}