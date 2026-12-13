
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawmate.R
import com.example.pawmate.data.model.Animal
import com.example.pawmate.ui.components.PawAnimalImage
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AdoptionViewModel
import com.example.pawmate.viewmodel.AnimalViewModel

@Composable
fun AdoptionFormScreen(
    animalId: String,
    onBack: () -> Unit,
    onSubmitted: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel(),
    adoptionViewModel: AdoptionViewModel = viewModel()
) {
    val animalState by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    val adoptionState by adoptionViewModel.uiState
        .collectAsStateWithLifecycle()

    var reason by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var experience by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var attemptedSubmit by rememberSaveable(animalId) {
        mutableStateOf(false)
    }

    var initialized by remember(animalId) {
        mutableStateOf(false)
    }

    LaunchedEffect(animalId) {
        animalViewModel.loadAnimalDetail(animalId)

        if (!attemptedSubmit) {
            adoptionViewModel.loadMyRequests()
        }

        initialized = true
    }

    val animal = animalState.selectedAnimal
        ?.takeIf { it.id == animalId }

    // Memeriksa apakah pengajuan aktif sudah tersedia
    val hasActiveRequest = adoptionState.myRequests.any {
        it.animalId == animalId &&
                it.status in listOf("pending", "approved")
    }

    val initialLoading =
        !initialized ||
                animalState.isLoading ||
                (!attemptedSubmit && adoptionState.isLoading)

    val initialError =
        animalState.error != null ||
                (!attemptedSubmit && adoptionState.error != null)

    val submitSuccess =
        adoptionState.message ==
                "Pengajuan adopsi berhasil dikirim"

    val canSubmit =
        initialized &&
                animal?.status == "available" &&
                !initialLoading &&
                !initialError &&
                !adoptionState.isLoading &&
                !hasActiveRequest &&
                !submitSuccess

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
            .imePadding()
    ) {

        AdoptionFormHeader(
            onBack = onBack,
            enabled = !adoptionState.isLoading
        )

        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {
            when {
                initialLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        PawLoading(
                            message = "Memuat formulir adopsi..."
                        )
                    }
                }

                initialError || animal == null -> {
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
                            text = "Gagal memuat informasi adopsi.",
                            color = PawTextPrimary,
                            textAlign = TextAlign.Center
                        )

                        Button(
                            onClick = {
                                attemptedSubmit = false
                                animalViewModel
                                    .loadAnimalDetail(animalId)
                                adoptionViewModel.loadMyRequests()
                            },
                            colors = ButtonDefaults.buttonColors(
                                containerColor = PawPrimary
                            )
                        ) {
                            Text("Coba Lagi")
                        }
                    }
                }

                else -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement =
                            Arrangement.spacedBy(16.dp)
                    ) {

                        AdoptionAnimalCard(
                            animal = animal,
                            imageUrl =
                                animalState.imageUrls[animal.id]
                        )

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(24.dp),
                            colors = CardDefaults.cardColors(
                                containerColor = Color.White
                            ),
                            border = BorderStroke(1.dp, PawBorder)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement =
                                    Arrangement.spacedBy(14.dp)
                            ) {
                                Text(
                                    text = "Lengkapi Data Pengajuan",
                                    style = MaterialTheme
                                        .typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = PawTextPrimary
                                )

                                Text(
                                    text = "Informasi ini membantu " +
                                            "relawan memastikan " +
                                            "kecocokan lingkungan " +
                                            "rumah untuk ${animal.name}.",
                                    style = MaterialTheme
                                        .typography.bodySmall,
                                    color = PawTextSecondary
                                )

                                AdoptionFormField(
                                    label = "Alasan Mengadopsi *",
                                    value = reason,
                                    onValueChange = {
                                        reason = it
                                        adoptionViewModel.clearMessage()
                                    },
                                    placeholder =
                                        "Ceritakan alasan Anda ingin " +
                                                "mengadopsi ${animal.name} " +
                                                "dan kondisi tempat tinggal Anda...",
                                    minLines = 4,
                                    enabled = !adoptionState.isLoading
                                            && !hasActiveRequest
                                )

                                Text(
                                    text = "Wajib diisi (minimal 20 karakter)",
                                    style = MaterialTheme
                                        .typography.bodySmall,
                                    color = PawTextSecondary
                                )

                                AdoptionFormField(
                                    label = "Pengalaman Merawat Hewan *",
                                    value = experience,
                                    onValueChange = {
                                        experience = it
                                        adoptionViewModel.clearMessage()
                                    },
                                    placeholder =
                                        "Apakah Anda pernah merawat " +
                                                "hewan peliharaan sebelumnya?",
                                    minLines = 3,
                                    enabled = !adoptionState.isLoading
                                            && !hasActiveRequest
                                )

                                AdoptionInfoBox(
                                    message = if (hasActiveRequest) {
                                        "Anda sudah memiliki pengajuan " +
                                                "aktif untuk hewan ini."
                                    } else {
                                        "Anda hanya dapat mengirim satu " +
                                                "pengajuan aktif untuk " +
                                                "hewan yang sama."
                                    }
                                )

                                if (animal.status != "available") {
                                    AdoptionInfoBox(
                                        message =
                                            "Hewan ini sudah tidak tersedia."
                                    )
                                }

                                adoptionState.error?.let { error ->
                                    Text(
                                        text = error,
                                        color = Color(0xFFB93E3E),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(
                                                RoundedCornerShape(12.dp)
                                            )
                                            .background(
                                                Color(0xFFFFE3E0)
                                            )
                                            .padding(12.dp),
                                        style = MaterialTheme
                                            .typography.bodySmall
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Tombol pengiriman formulir
        HorizontalDivider(color = PawBorder)

        Button(
            onClick = {
                attemptedSubmit = true

                adoptionViewModel.submitAdoption(
                    animalId = animalId,
                    reason = reason,
                    experience = experience
                )
            },
            enabled = canSubmit,
            modifier = Modifier
                .padding(16.dp)
                .fillMaxWidth()
                .heightIn(min = 52.dp),
            shape = RoundedCornerShape(16.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = PawAccent,
                contentColor = PawTextPrimary
            )
        ) {
            if (attemptedSubmit && adoptionState.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(20.dp),
                    strokeWidth = 2.dp,
                    color = PawTextPrimary
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text("Mengirim Pengajuan...")
            } else {
                Icon(
                    painter = painterResource(
                        R.drawable.ic_submit_adoption
                    ),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )

                Spacer(modifier = Modifier.width(8.dp))

                Text(
                    text = if (hasActiveRequest) {
                        "Sudah Mengajukan Adopsi"
                    } else {
                        "Kirim Pengajuan"
                    },
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }
    }

    // Dialog keberhasilan
    if (submitSuccess && !adoptionState.isLoading) {
        AlertDialog(
            onDismissRequest = {},
            title = {
                Text("Pengajuan Berhasil!")
            },
            text = {
                Text(
                    "Pengajuan adopsi Anda telah dikirim. " +
                            "Silakan menunggu konfirmasi dari relawan."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        adoptionViewModel.clearMessage()
                        onSubmitted()
                    }
                ) {
                    Text(
                        text = "Selesai",
                        color = PawPrimary
                    )
                }
            },
            containerColor = Color.White
        )
    }
}

// HEADER FORMULIR

@Composable
private fun AdoptionFormHeader(
    onBack: () -> Unit,
    enabled: Boolean
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 8.dp
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            enabled = enabled,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(Color.White)
                .border(1.dp, PawBorder, CircleShape)
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_back),
                contentDescription = "Kembali",
                tint = PawTextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }

        Text(
            text = "Formulir Adopsi",
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium,
            color = PawTextPrimary,
            textAlign = TextAlign.Center
        )

        Spacer(modifier = Modifier.width(48.dp))
    }
}

// KARTU INFORMASI HEWAN

@Composable
private fun AdoptionAnimalCard(
    animal: Animal,
    imageUrl: String?
) {
    val species = when (animal.species) {
        "dog" -> "Anjing"
        "cat" -> "Kucing"
        else -> "Hewan"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(1.dp, PawBorder)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            PawAnimalImage(
                imageUrl = imageUrl,
                contentDescription = "Foto ${animal.name}",
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(16.dp))
            )

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Row(
                    verticalAlignment =
                        Alignment.CenterVertically
                ) {
                    Text(
                        text = animal.name,
                        modifier = Modifier.weight(1f),
                        style =
                            MaterialTheme.typography.titleMedium,
                        color = PawTextPrimary
                    )

                    Text(
                        text = if (animal.status == "available") {
                            "Tersedia"
                        } else {
                            "Tidak Tersedia"
                        },
                        modifier = Modifier
                            .clip(CircleShape)
                            .background(PawPrimaryLight)
                            .padding(
                                horizontal = 8.dp,
                                vertical = 4.dp
                            ),
                        style =
                            MaterialTheme.typography.labelSmall,
                        color = PawPrimaryDark
                    )
                }

                Text(
                    text = listOfNotNull(
                        species,
                        animal.breed?.takeIf {
                            it.isNotBlank()
                        },
                        "${animal.ageMonths} Bulan",
                        animal.location
                    ).joinToString(" · "),
                    style = MaterialTheme.typography.bodySmall,
                    color = PawTextSecondary
                )
            }
        }
    }
}

// TEXT FIELD FORMULIR

@Composable
private fun AdoptionFormField(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    placeholder: String,
    minLines: Int,
    enabled: Boolean
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = PawTextPrimary
        )

        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            enabled = enabled,
            modifier = Modifier.fillMaxWidth(),
            minLines = minLines,
            maxLines = 8,
            shape = RoundedCornerShape(16.dp),
            textStyle = MaterialTheme.typography.bodyMedium,
            placeholder = {
                Text(
                    text = placeholder,
                    style = MaterialTheme.typography.bodyMedium,
                    color = PawTextSecondary
                )
            },
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = PawPrimary,
                unfocusedBorderColor = PawBorder,
                cursorColor = PawPrimary
            )
        )
    }
}

// INFORMASI PENGAJUAN

@Composable
private fun AdoptionInfoBox(
    message: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0xFFF6E8D8))
            .padding(12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = "ⓘ",
            color = PawPrimary,
            style = MaterialTheme.typography.titleMedium
        )

        Text(
            text = message,
            color = PawTextPrimary,
            style = MaterialTheme.typography.bodySmall
        )
    }
}
