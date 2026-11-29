package com.example.pawmate.ui.volunteer

import android.content.ContentResolver
import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawmate.R
import com.example.pawmate.ui.components.*
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.ByteArrayOutputStream

private const val MAX_PHOTO_SIZE = 5 * 1024 * 1024

private data class SelectedAnimalPhoto(
    val uri: Uri,
    val bytes: ByteArray,
    val mimeType: String
)

@Composable
fun AddAnimalScreen(
    ownerId: String,
    animalId: String? = null,
    onBack: () -> Unit,
    onSaved: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel()
) {

    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val focusManager = LocalFocusManager.current

    val isEdit = animalId != null

    var name by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var species by rememberSaveable(animalId) {
        mutableStateOf("dog")
    }

    var breed by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var age by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var gender by rememberSaveable(animalId) {
        mutableStateOf("male")
    }

    var location by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var description by rememberSaveable(animalId) {
        mutableStateOf("")
    }

    var formReady by rememberSaveable(animalId) {
        mutableStateOf(!isEdit)
    }

    var requested by remember(animalId) {
        mutableStateOf(!isEdit)
    }

    var formError by remember {
        mutableStateOf<String?>(null)
    }

    var selectedPhoto by remember(animalId) {
        mutableStateOf<SelectedAnimalPhoto?>(null)
    }

    var isReadingPhoto by remember {
        mutableStateOf(false)
    }

    var saving by rememberSaveable(animalId) {
        mutableStateOf(false)
    }

    val existingAnimal = state.selectedAnimal
        ?.takeIf { it.id == animalId }

    val busy =
        state.isLoading || isReadingPhoto || saving

    // IMAGE PICKER

    val photoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->

        if (uri != null) {

            isReadingPhoto = true
            formError = null

            scope.launch {

                try {

                    selectedPhoto =
                        withContext(Dispatchers.IO) {

                            readSelectedPhoto(
                                context.contentResolver,
                                uri
                            )
                        }

                } catch (e: CancellationException) {

                    throw e

                } catch (e: IllegalArgumentException) {

                    formError =
                        e.message ?: "Foto tidak valid."

                } catch (e: Exception) {

                    formError = "Foto gagal dibaca."

                } finally {

                    isReadingPhoto = false
                }
            }
        }
    }

    // MEMUAT DATA HEWAN UNTUK EDIT

    LaunchedEffect(animalId) {

        animalId?.let {

            animalViewModel.loadAnimalDetail(it)
        }

        requested = true
    }

    LaunchedEffect(existingAnimal, state.isLoading) {

        val animal = existingAnimal

        if (
            isEdit &&
            !formReady &&
            !state.isLoading &&
            animal != null &&
            animal.volunteerId == ownerId
        ) {

            name = animal.name
            species = animal.species
            breed = animal.breed.orEmpty()
            age = animal.ageMonths.toString()
            gender = animal.gender
            location = animal.location
            description = animal.description

            formReady = true
        }
    }

    // KEMBALI SETELAH BERHASIL SIMPAN

    LaunchedEffect(
        saving,
        state.isLoading,
        state.message
    ) {

        if (saving && !state.isLoading) {

            val success = state.message in listOf(
                "Hewan berhasil ditambahkan",
                "Data hewan berhasil diperbarui"
            )

            saving = false

            if (success) {

                animalViewModel.clearMessage()
                onSaved()
            }
        }
    }

    BackHandler(
        enabled = saving || isReadingPhoto
    ) {
        // Mencegah keluar ketika sedang menyimpan
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
            .imePadding()
    ) {

        // HEADER

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),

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
                    .clickable(
                        enabled = !saving && !isReadingPhoto,
                        onClick = onBack
                    ),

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
                text = if (isEdit) {
                    "Edit Hewan"
                } else {
                    "Tambah Hewan"
                },

                modifier = Modifier.weight(1f),

                style =
                    MaterialTheme.typography.titleMedium,

                color = PawTextPrimary,

                textAlign = TextAlign.Center
            )

            Spacer(Modifier.width(48.dp))
        }

        when {

            // LOADING DATA EDIT

            isEdit && (
                    !requested ||
                            (state.isLoading && !saving) ||
                            (
                                    existingAnimal != null &&
                                            existingAnimal.volunteerId == ownerId &&
                                            !formReady
                                    )
                    ) -> {

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth(),

                    contentAlignment = Alignment.Center
                ) {

                    PawLoading(
                        message = "Memuat data hewan..."
                    )
                }
            }

            // DATA TIDAK DITEMUKAN

            isEdit && existingAnimal == null -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(24.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    PawErrorMessage(
                        message = state.error
                            ?: "Hewan tidak ditemukan."
                    )

                    PawButton(
                        text = "Coba Lagi",

                        onClick = {

                            animalId?.let {

                                animalViewModel
                                    .loadAnimalDetail(it)
                            }
                        }
                    )
                }
            }

            // VALIDASI KEPEMILIKAN

            isEdit &&
                    existingAnimal?.volunteerId != ownerId -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .padding(24.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    PawErrorMessage(
                        message =
                            "Kamu tidak memiliki akses untuk mengedit hewan ini."
                    )

                    PawButton(
                        text = "Kembali",
                        onClick = onBack
                    )
                }
            }

            // FORMULIR

            else -> {

                Column(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .verticalScroll(rememberScrollState())
                        .padding(
                            horizontal = 16.dp,
                            vertical = 8.dp
                        )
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
                            modifier = Modifier.padding(20.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(12.dp)
                        ) {

                            // FOTO HEWAN

                            Text(
                                text = "Foto Hewan *",

                                style =
                                    MaterialTheme.typography.labelMedium,

                                color = PawTextPrimary
                            )

                            val preview: Any? =
                                selectedPhoto?.uri
                                    ?: animalId?.let {
                                        state.imageUrls[it]
                                    }

                            val pickPhoto: () -> Unit = {

                                focusManager.clearFocus()

                                photoPicker.launch(
                                    PickVisualMediaRequest(
                                        ActivityResultContracts
                                            .PickVisualMedia
                                            .ImageOnly
                                    )
                                )
                            }

                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(144.dp)
                                    .clip(RoundedCornerShape(20.dp))
                                    .background(Color(0xFFF8EBDD))
                                    .border(
                                        1.dp,
                                        PawBorder,
                                        RoundedCornerShape(20.dp)
                                    )
                                    .clickable(
                                        enabled = !busy,
                                        onClick = pickPhoto
                                    ),

                                contentAlignment =
                                    Alignment.Center
                            ) {

                                when {

                                    isReadingPhoto -> {

                                        CircularProgressIndicator(
                                            color = PawPrimary
                                        )
                                    }

                                    preview != null -> {

                                        PawAnimalImage(
                                            imageUrl = preview,

                                            contentDescription =
                                                "Foto hewan",

                                            modifier =
                                                Modifier.fillMaxSize()
                                        )
                                    }

                                    else -> {

                                        Column(
                                            horizontalAlignment =
                                                Alignment.CenterHorizontally,

                                            verticalArrangement =
                                                Arrangement.spacedBy(4.dp)
                                        ) {

                                            Icon(
                                                painter =
                                                    painterResource(
                                                        R.drawable.ic_add
                                                    ),

                                                contentDescription = null,

                                                tint = PawPrimary,

                                                modifier =
                                                    Modifier.size(32.dp)
                                            )

                                            Text(
                                                text = "Pilih Foto Hewan",

                                                style =
                                                    MaterialTheme.typography
                                                        .labelMedium
                                            )

                                            Text(
                                                text =
                                                    "Gunakan foto asli yang jelas",

                                                style =
                                                    MaterialTheme.typography
                                                        .bodySmall,

                                                color = PawTextSecondary
                                            )
                                        }
                                    }
                                }
                            }

                            if (preview != null) {

                                TextButton(
                                    enabled = !busy,
                                    onClick = pickPhoto
                                ) {

                                    Text("Ganti Foto")
                                }
                            }

                            Text(
                                text = "JPG, PNG, WebP. Maksimal 5 MB.",

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color = PawTextSecondary
                            )

                            // NAMA

                            PawTextField(
                                value = name,

                                onValueChange = {
                                    name = it
                                },

                                label = "Nama Hewan *",

                                placeholder = "Contoh: Bobi",

                                enabled = !busy
                            )

                            // SPESIES DAN RAS

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                AnimalFormDropdown(
                                    label = "Spesies *",

                                    selectedValue = species,

                                    options = listOf(
                                        "dog" to "Anjing",
                                        "cat" to "Kucing",
                                        "other" to "Lainnya"
                                    ),

                                    enabled = !busy,

                                    modifier = Modifier.weight(1f),

                                    onSelected = {
                                        species = it
                                    }
                                )

                                PawTextField(
                                    value = breed,

                                    onValueChange = {
                                        breed = it
                                    },

                                    label = "Ras",

                                    placeholder = "Corgi",

                                    enabled = !busy,

                                    modifier = Modifier.weight(1f)
                                )
                            }

                            // USIA DAN JENIS KELAMIN

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                PawTextField(
                                    value = age,

                                    onValueChange = {

                                        if (
                                            it.all { char ->
                                                char in '0'..'9'
                                            }
                                        ) {

                                            age = it
                                        }
                                    },

                                    label = "Usia (bulan) *",

                                    placeholder = "9",

                                    keyboardType =
                                        KeyboardType.Number,

                                    enabled = !busy,

                                    modifier = Modifier.weight(1f)
                                )

                                AnimalFormDropdown(
                                    label = "Jenis Kelamin *",

                                    selectedValue = gender,

                                    options = listOf(
                                        "male" to "Jantan",
                                        "female" to "Betina"
                                    ),

                                    enabled = !busy,

                                    modifier = Modifier.weight(1f),

                                    onSelected = {
                                        gender = it
                                    }
                                )
                            }

                            // LOKASI DAN STATUS

                            Row(
                                horizontalArrangement =
                                    Arrangement.spacedBy(8.dp)
                            ) {

                                PawTextField(
                                    value = location,

                                    onValueChange = {
                                        location = it
                                    },

                                    label = "Lokasi *",

                                    placeholder = "Bandung",

                                    enabled = !busy,

                                    modifier = Modifier.weight(1f)
                                )

                                Column(
                                    modifier = Modifier.weight(1f),

                                    verticalArrangement =
                                        Arrangement.spacedBy(4.dp)
                                ) {

                                    Text(
                                        text = "Status",

                                        style =
                                            MaterialTheme.typography
                                                .labelMedium
                                    )

                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 56.dp)
                                            .clip(
                                                RoundedCornerShape(14.dp)
                                            )
                                            .background(PawPrimaryLight)
                                            .padding(12.dp),

                                        contentAlignment =
                                            Alignment.CenterStart
                                    ) {

                                        Text(
                                            text = when (
                                                existingAnimal?.status
                                            ) {

                                                "adopted" -> "Diadopsi"

                                                else -> "Tersedia"
                                            },

                                            color = PawPrimaryDark
                                        )
                                    }
                                }
                            }

                            // DESKRIPSI

                            PawTextField(
                                value = description,

                                onValueChange = {
                                    description = it
                                },

                                label = "Deskripsi & Kondisi *",

                                placeholder =
                                    "Jelaskan karakter dan kondisi hewan...",

                                singleLine = false,

                                enabled = !busy,

                                modifier = Modifier.heightIn(
                                    min = 120.dp
                                )
                            )

                            Text(
                                text = "* Wajib diisi",

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color = PawTextSecondary
                            )
                        }
                    }
                }

                // TOMBOL SIMPAN

                HorizontalDivider(color = PawBorder)

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    formError?.let {

                        PawErrorMessage(message = it)
                    }

                    state.error?.let {

                        PawErrorMessage(message = it)
                    }

                    PawButton(
                        text = if (isEdit) {
                            "Simpan Perubahan"
                        } else {
                            "Simpan Hewan"
                        },

                        enabled = !busy && formReady,

                        isLoading =
                            saving || state.isLoading,

                        onClick = {

                            focusManager.clearFocus()

                            animalViewModel.clearMessage()

                            val ageMonths = age.toIntOrNull()

                            val photo = selectedPhoto

                            formError = when {

                                !isEdit && photo == null ->
                                    "Foto hewan wajib dipilih."

                                name.isBlank() ->
                                    "Nama hewan wajib diisi."

                                species !in listOf(
                                    "dog", "cat", "other"
                                ) ->
                                    "Pilih spesies hewan."

                                ageMonths == null ||
                                        ageMonths < 0 ->
                                    "Masukkan usia hewan dalam bulan."

                                gender !in listOf(
                                    "male", "female"
                                ) ->
                                    "Pilih jenis kelamin hewan."

                                location.isBlank() ->
                                    "Lokasi wajib diisi."

                                description.isBlank() ->
                                    "Deskripsi wajib diisi."

                                else -> null
                            }

                            if (
                                formError == null &&
                                ageMonths != null
                            ) {

                                saving = true

                                if (animalId != null) {

                                    // UPDATE

                                    animalViewModel.updateAnimal(
                                        animalId = animalId,

                                        name = name,

                                        species = species,

                                        breed = breed.ifBlank {
                                            null
                                        },

                                        ageMonths = ageMonths,

                                        gender = gender,

                                        location = location,

                                        description = description,

                                        imageBytes = photo?.bytes,

                                        mimeType =
                                            photo?.mimeType
                                                ?: "image/jpeg"
                                    )

                                } else if (photo != null) {

                                    // CREATE

                                    animalViewModel.addAnimal(
                                        name = name,

                                        species = species,

                                        breed = breed.ifBlank {
                                            null
                                        },

                                        ageMonths = ageMonths,

                                        gender = gender,

                                        location = location,

                                        description = description,

                                        imageBytes = photo.bytes,

                                        mimeType = photo.mimeType
                                    )
                                }
                            }
                        }
                    )
                }
            }
        }
    }
}

// DROPDOWN

@Composable
private fun AnimalFormDropdown(
    label: String,
    selectedValue: String,
    options: List<Pair<String, String>>,
    enabled: Boolean,
    modifier: Modifier = Modifier,
    onSelected: (String) -> Unit
) {

    var expanded by remember {
        mutableStateOf(false)
    }

    val selectedLabel = options
        .firstOrNull {
            it.first == selectedValue
        }
        ?.second ?: "Pilih"

    Column(
        modifier = modifier,

        verticalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        Text(
            text = label,

            style =
                MaterialTheme.typography.labelMedium,

            color = PawTextPrimary
        )

        Box {

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color.White)
                    .border(
                        1.dp,
                        PawBorder,
                        RoundedCornerShape(14.dp)
                    )
                    .clickable(enabled = enabled) {
                        expanded = true
                    }
                    .padding(12.dp),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = selectedLabel,

                    modifier = Modifier.weight(1f),

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = PawTextPrimary
                )

                Text(
                    text = "▾",
                    color = PawTextSecondary
                )
            }

            DropdownMenu(
                expanded = expanded,

                onDismissRequest = {
                    expanded = false
                }
            ) {

                options.forEach { option ->

                    DropdownMenuItem(
                        text = {
                            Text(option.second)
                        },

                        onClick = {

                            onSelected(option.first)

                            expanded = false
                        }
                    )
                }
            }
        }
    }
}

// MEMBACA FOTO DARI GALERI

private fun readSelectedPhoto(
    resolver: ContentResolver,
    uri: Uri
): SelectedAnimalPhoto {

    val mimeType = resolver.getType(uri)
        ?.lowercase()
        ?: throw IllegalArgumentException(
            "Format foto tidak dikenali."
        )

    if (
        mimeType !in listOf(
            "image/jpeg",
            "image/png",
            "image/webp"
        )
    ) {

        throw IllegalArgumentException(
            "Gunakan foto JPG, PNG, atau WebP."
        )
    }

    val input = resolver.openInputStream(uri)
        ?: throw IllegalArgumentException(
            "Foto tidak dapat dibuka."
        )

    val bytes = input.use { stream ->

        val output = ByteArrayOutputStream()

        val buffer = ByteArray(8192)

        var total = 0

        while (true) {

            val count = stream.read(buffer)

            if (count == -1) {
                break
            }

            total += count

            if (total > MAX_PHOTO_SIZE) {

                throw IllegalArgumentException(
                    "Ukuran foto maksimal 5 MB."
                )
            }

            output.write(
                buffer,
                0,
                count
            )
        }

        output.toByteArray()
    }

    if (bytes.isEmpty()) {

        throw IllegalArgumentException(
            "File foto kosong."
        )
    }

    return SelectedAnimalPhoto(
        uri = uri,
        bytes = bytes,
        mimeType = mimeType
    )
}