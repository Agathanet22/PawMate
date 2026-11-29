package com.example.pawmate.ui.volunteer

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawmate.R
import com.example.pawmate.data.model.Animal
import com.example.pawmate.ui.components.PawAnimalImage
import com.example.pawmate.ui.components.PawButton
import com.example.pawmate.ui.components.PawErrorMessage
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.components.PawSuccessMessage
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel

@Composable
fun ManageAnimalScreen(
    onHomeClick: () -> Unit,
    onAddAnimal: () -> Unit,
    onEditAnimal: (String) -> Unit,
    onProfileClick: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel()
) {

    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    var initialized by remember {
        mutableStateOf(false)
    }

    var animalToDelete by remember {
        mutableStateOf<Animal?>(null)
    }

    // Mengambil daftar hewan milik relawan
    LaunchedEffect(Unit) {

        animalViewModel.loadMyAnimals()

        initialized = true
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        // Header halaman
        ManageAnimalHeader(
            enabled = !state.isLoading,

            onAddAnimal = onAddAnimal
        )

        // Pesan berhasil
        state.message?.let { message ->

            PawSuccessMessage(
                message = message,

                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            )
        }

        // Pesan error
        state.error?.let { error ->

            Column(
                modifier = Modifier.padding(
                    horizontal = 16.dp,
                    vertical = 8.dp
                )
            ) {

                PawErrorMessage(
                    message = error
                )

                TextButton(
                    enabled = !state.isLoading,

                    onClick = {
                        animalViewModel.loadMyAnimals()
                    }
                ) {

                    Text(
                        text = "Muat Ulang Data",
                        color = PawPrimary
                    )
                }
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // Loading State
                !initialized || state.isLoading -> {

                    Box(
                        modifier = Modifier.fillMaxSize(),

                        contentAlignment =
                            Alignment.Center
                    ) {

                        PawLoading(
                            message = "Memuat data hewan..."
                        )
                    }
                }

                // Error State
                state.error != null &&
                        state.myAnimals.isEmpty() -> {

                    ManageAnimalErrorState(
                        onRetry = {
                            animalViewModel.loadMyAnimals()
                        }
                    )
                }

                // Empty State
                state.myAnimals.isEmpty() -> {

                    ManageAnimalEmptyState(
                        onAddAnimal = onAddAnimal
                    )
                }

                // Success State
                else -> {

                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = state.myAnimals,

                            key = { animal ->
                                animal.id
                            }
                        ) { animal ->

                            ManagedAnimalCard(
                                animal = animal,

                                imageUrl =
                                    state.imageUrls[animal.id],

                                enabled = !state.isLoading,

                                onEdit = {

                                    animalViewModel.clearMessage()

                                    onEditAnimal(animal.id)
                                },

                                onDelete = {

                                    animalToDelete = animal
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Navigation Relawan
        VolunteerBottomNavigation(
            selectedMenu = "animals",
            onHomeClick = onHomeClick,
            onAnimalsClick = {},
            onProfileClick = onProfileClick
        )
    }

    // Dialog konfirmasi hapus
    animalToDelete?.let { animal ->

        AlertDialog(
            onDismissRequest = {

                animalToDelete = null
            },

            containerColor = PawSurface,

            title = {

                Text(
                    text = "Hapus Hewan?",
                    color = PawTextPrimary
                )
            },

            text = {

                Text(
                    text =
                        "Apakah kamu yakin ingin menghapus " +
                                "${animal.name}? Data yang sudah " +
                                "dihapus tidak dapat dikembalikan.",

                    color = PawTextSecondary
                )
            },

            confirmButton = {

                Button(
                    enabled = !state.isLoading,

                    onClick = {

                        animalToDelete = null

                        animalViewModel.deleteAnimal(
                            animal.id
                        )
                    },

                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFC94C4C)
                    ),

                    shape = RoundedCornerShape(12.dp)
                ) {

                    Text(
                        text = "Hapus",
                        color = Color.White
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        animalToDelete = null
                    }
                ) {

                    Text(
                        text = "Batal",
                        color = PawPrimary
                    )
                }
            }
        )
    }
}

// HEADER KELOLA HEWAN

@Composable
private fun ManageAnimalHeader(
    enabled: Boolean,
    onAddAnimal: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 16.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(2.dp)
        ) {

            Text(
                text = "Kelola Hewan",

                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = PawTextPrimary
            )

            Text(
                text = "Daftar hewan adopsi PawMate",

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawTextSecondary
            )
        }

        Button(
            onClick = onAddAnimal,

            enabled = enabled,

            shape = CircleShape,

            colors = ButtonDefaults.buttonColors(
                containerColor = PawAccent,
                contentColor = PawTextPrimary
            ),

            contentPadding = PaddingValues(
                horizontal = 12.dp,
                vertical = 10.dp
            )
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_add
                ),

                contentDescription = null,

                modifier = Modifier.size(18.dp)
            )

            Spacer(
                modifier = Modifier.width(4.dp)
            )

            Text(
                text = "Tambah",

                style =
                    MaterialTheme.typography.labelMedium
            )
        }
    }
}

// CARD DATA HEWAN RELAWAN

@Composable
private fun ManagedAnimalCard(
    animal: Animal,
    imageUrl: String?,
    enabled: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {

    val dangerColor = Color(0xFFC94C4C)

    Card(
        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = BorderStroke(
            1.dp,
            PawBorder
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(12.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                // Foto hewan
                PawAnimalImage(
                    imageUrl = imageUrl,

                    contentDescription =
                        "Foto ${animal.name}",

                    modifier = Modifier.size(64.dp)
                )

                // Informasi hewan
                Column(
                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(2.dp)
                ) {

                    Row(
                        modifier = Modifier.fillMaxWidth(),

                        verticalAlignment =
                            Alignment.CenterVertically,

                        horizontalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        Text(
                            text = animal.name,

                            modifier = Modifier.weight(1f),

                            style =
                                MaterialTheme.typography.titleMedium,

                            color = PawTextPrimary,

                            maxLines = 1,

                            overflow =
                                TextOverflow.Ellipsis
                        )

                        ManageStatusBadge(
                            status = animal.status
                        )
                    }

                    Text(
                        text =
                            "${manageAnimalSpecies(animal)} • " +
                                    manageAnimalAge(animal.ageMonths),

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = PawTextSecondary,

                        maxLines = 2,

                        overflow = TextOverflow.Ellipsis
                    )

                    Text(
                        text = animal.location,

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = PawTextSecondary,

                        maxLines = 1,

                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider(
                color = PawBorder
            )

            // Tombol Edit dan Hapus
            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(
                        8.dp,
                        Alignment.End
                    ),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                OutlinedButton(
                    onClick = onEdit,

                    enabled = enabled,

                    shape = RoundedCornerShape(16.dp),

                    border = BorderStroke(
                        1.dp,
                        PawPrimary
                    ),

                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor = PawPrimary
                        ),

                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {

                    Text(
                        text = "Edit",

                        style =
                            MaterialTheme.typography.labelMedium
                    )
                }

                OutlinedButton(
                    onClick = onDelete,

                    enabled =
                        enabled &&
                                animal.status == "available",

                    shape = RoundedCornerShape(16.dp),

                    border = BorderStroke(
                        1.dp,
                        dangerColor
                    ),

                    colors =
                        ButtonDefaults.outlinedButtonColors(
                            contentColor = dangerColor
                        ),

                    contentPadding = PaddingValues(
                        horizontal = 16.dp,
                        vertical = 8.dp
                    )
                ) {

                    Text(
                        text = "Hapus",

                        style =
                            MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

// BADGE STATUS HEWAN

@Composable
private fun ManageStatusBadge(
    status: String
) {

    val available = status == "available"

    val label = when (status) {

        "available" -> "Tersedia"

        "adopted" -> "Diadopsi"

        else -> "Tidak Aktif"
    }

    Box(
        modifier = Modifier
            .clip(CircleShape)
            .background(
                if (available) {
                    PawPrimaryLight
                } else {
                    PawBorder
                }
            )
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp
            )
    ) {

        Text(
            text = label,

            style =
                MaterialTheme.typography.labelMedium,

            color = if (available) {
                PawPrimaryDark
            } else {
                PawTextSecondary
            }
        )
    }
}

// EMPTY STATE

@Composable
private fun ManageAnimalEmptyState(
    onAddAnimal: () -> Unit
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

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

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        painter = painterResource(
                            R.drawable.ic_paw
                        ),

                        contentDescription = null,

                        tint = PawPrimary,

                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = "Belum Ada Hewan",

                    style =
                        MaterialTheme.typography.titleLarge,

                    color = PawTextPrimary,

                    textAlign = TextAlign.Center
                )

                Text(
                    text =
                        "Kamu belum menambahkan hewan. " +
                                "Tambahkan informasi hewan agar " +
                                "dapat ditemukan oleh calon adopter.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = PawTextSecondary,

                    textAlign = TextAlign.Center
                )

                PawButton(
                    text = "Tambah Hewan",

                    onClick = onAddAnimal
                )
            }
        }
    }
}

// ERROR STATE

@Composable
private fun ManageAnimalErrorState(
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
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                Box(
                    modifier = Modifier
                        .size(64.dp)
                        .clip(CircleShape)
                        .background(Color(0xFFC94C4C)),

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
                    text = "Gagal Memuat Data Hewan",

                    style =
                        MaterialTheme.typography.titleMedium,

                    color = PawTextPrimary,

                    textAlign = TextAlign.Center
                )

                Text(
                    text =
                        "Periksa koneksi internet dan " +
                                "coba muat ulang daftar hewan.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = PawTextSecondary,

                    textAlign = TextAlign.Center
                )

                PawButton(
                    text = "Coba Lagi",

                    onClick = onRetry
                )
            }
        }
    }
}

// FORMAT SPESIES DAN RAS

private fun manageAnimalSpecies(
    animal: Animal
): String {

    val species = when (animal.species) {

        "dog" -> "Anjing"

        "cat" -> "Kucing"

        else -> "Lainnya"
    }

    val breed = animal.breed.orEmpty()

    return if (breed.isBlank()) {

        species

    } else {

        "$species $breed"
    }
}

// FORMAT USIA HEWAN

private fun manageAnimalAge(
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