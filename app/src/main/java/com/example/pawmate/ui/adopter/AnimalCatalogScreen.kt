package com.example.pawmate.ui.adopter

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.pawmate.R
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel

@Composable
fun AnimalCatalogScreen(
    initialSpecies: String = "all",
    onBack: () -> Unit,
    onAnimalClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel(),
    onAdoptionClick: (() -> Unit)? = null,
    onHomeClick: () -> Unit = onBack
) {

    // Mengamati perubahan data dari ViewModel
    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    val focusManager = LocalFocusManager.current

    var initialized by remember(animalViewModel) {
        mutableStateOf(false)
    }

    // Mengambil data dari Supabase
    LaunchedEffect(initialSpecies) {

        animalViewModel.setSpecies(
            if (
                initialSpecies in listOf(
                    "all", "dog", "cat", "other"
                )
            ) {
                initialSpecies
            } else {
                "all"
            }
        )

        animalViewModel.loadAnimals()

        initialized = true
    }

    // Hasil pencarian dan filter
    val animals = state.filteredAnimals

    val isLoading =
        !initialized || state.isLoading

    val subtitle = when {

        isLoading ->
            "Memuat data hewan..."

        state.error != null ->
            "Data gagal dimuat"

        animals.isEmpty() ->
            "0 hasil ditemukan"

        else ->
            "${animals.size} hewan siap mencari rumah"
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
            .imePadding()
    ) {

        // Header katalog
        CatalogHeader(
            subtitle = subtitle,
            onBack = onBack
        )

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            // Search Bar
            CatalogSearchBar(
                query = state.searchQuery,

                onQueryChange = {
                    animalViewModel.setSearchQuery(it)
                },

                onSearch = {
                    focusManager.clearFocus()
                }
            )

            // Filter kategori
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(
                        rememberScrollState()
                    ),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                val categories = listOf(
                    "all" to "Semua",
                    "dog" to "Anjing",
                    "cat" to "Kucing",
                    "other" to "Lainnya"
                )

                categories.forEach { category ->

                    HomeCategoryChip(
                        text = category.second,

                        selected =
                            state.selectedSpecies ==
                                    category.first,

                        onClick = {

                            animalViewModel.setSpecies(
                                category.first
                            )

                            focusManager.clearFocus()
                        }
                    )
                }
            }
        }

        Spacer(
            modifier = Modifier.height(20.dp)
        )

        // Menampilkan data berdasarkan kondisi
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
        ) {

            when {

                // LOADING STATE
                isLoading -> {

                    CatalogLoadingState()
                }

                // ERROR STATE
                state.error != null -> {

                    CatalogErrorState(
                        onRetry = {
                            animalViewModel.loadAnimals()
                        }
                    )
                }

                // EMPTY STATE
                animals.isEmpty() -> {

                    CatalogEmptyState(
                        query = state.searchQuery,

                        onReset = {

                            animalViewModel.setSearchQuery("")

                            animalViewModel.setSpecies("all")

                            focusManager.clearFocus()

                            animalViewModel.loadAnimals()
                        }
                    )
                }

                // SUCCESS STATE
                else -> {

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(2),

                        modifier = Modifier.fillMaxSize(),

                        contentPadding = PaddingValues(
                            start = 16.dp,
                            end = 16.dp,
                            bottom = 16.dp
                        ),

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        items(
                            items = animals,
                            key = { animal -> animal.id }
                        ) { animal ->

                            HomeAnimalCard(
                                animal = animal,

                                imageUrl =
                                    state.imageUrls[animal.id],

                                modifier =
                                    Modifier.fillMaxWidth(),

                                onClick = {

                                    focusManager.clearFocus()

                                    onAnimalClick(animal.id)
                                }
                            )
                        }
                    }
                }
            }
        }

        // Bottom Navigation
        AdopterBottomNavigation(
            selectedTab = "home",
            onProfileClick = onProfileClick,
            onHomeClick = onHomeClick,
            onAdoptionClick = onAdoptionClick
        )
    }
}

// HEADER KATALOG

@Composable
private fun CatalogHeader(
    subtitle: String,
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
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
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

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = "Katalog Hewan",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawTextPrimary
            )

            Text(
                text = subtitle,

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawTextSecondary
            )
        }
    }
}

// SEARCH BAR

@Composable
private fun CatalogSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onSearch: () -> Unit
) {

    BasicTextField(
        value = query,

        onValueChange = onQueryChange,

        modifier = Modifier.fillMaxWidth(),

        singleLine = true,

        textStyle =
            MaterialTheme.typography.bodyMedium.copy(
                color = PawTextPrimary
            ),

        cursorBrush = SolidColor(PawPrimary),

        keyboardOptions = KeyboardOptions(
            imeAction = ImeAction.Search
        ),

        keyboardActions = KeyboardActions(
            onSearch = {
                onSearch()
            }
        ),

        decorationBox = { innerTextField ->

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .border(
                        1.dp,
                        PawBorder,
                        CircleShape
                    )
                    .padding(
                        horizontal = 16.dp,
                        vertical = 10.dp
                    ),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    Arrangement.spacedBy(10.dp)
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_search
                    ),

                    contentDescription = null,
                    tint = PawTextSecondary,

                    modifier = Modifier.size(20.dp)
                )

                Box(
                    modifier = Modifier.weight(1f),
                    contentAlignment =
                        Alignment.CenterStart
                ) {

                    if (query.isEmpty()) {

                        Text(
                            text =
                                "Cari nama, ras, atau lokasi...",

                            style =
                                MaterialTheme.typography
                                    .bodyMedium,

                            color = PawTextSecondary
                        )
                    }

                    innerTextField()
                }

                // Tombol menghapus pencarian
                if (query.isNotEmpty()) {

                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(CircleShape)
                            .clickable {
                                onQueryChange("")
                            },

                        contentAlignment =
                            Alignment.Center
                    ) {

                        Text(
                            text = "×",
                            fontSize = 20.sp,
                            color = PawTextSecondary
                        )
                    }
                }
            }
        }
    )
}

// LOADING STATE - SKELETON

@Composable
private fun CatalogLoadingState() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),

        verticalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Row(
            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_loading
                ),

                contentDescription = null,
                tint = PawPrimary,
                modifier = Modifier.size(18.dp)
            )

            Text(
                text = "Memuat Data Hewan",

                style =
                    MaterialTheme.typography.titleMedium,

                color = PawTextPrimary
            )
        }

        repeat(2) {

            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(12.dp)
            ) {

                repeat(2) {

                    CatalogSkeletonCard(
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

// SKELETON CARD

@Composable
private fun CatalogSkeletonCard(
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(
                1.dp,
                PawBorder,
                RoundedCornerShape(20.dp)
            )
            .padding(8.dp),

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(112.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFFF8EBDD))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.67f)
                .height(16.dp)
                .clip(CircleShape)
                .background(Color(0xFFF8EBDD))
        )

        Box(
            modifier = Modifier
                .fillMaxWidth(0.5f)
                .height(12.dp)
                .clip(CircleShape)
                .background(PawBorder)
        )
    }
}

// EMPTY STATE

@Composable
private fun CatalogEmptyState(
    query: String,
    onReset: () -> Unit
) {

    val description = if (query.isNotBlank()) {

        "Pencarian \"$query\" tidak ditemukan. " +
                "Coba ubah kata kunci atau reset filter " +
                "untuk melihat semua hewan yang tersedia."

    } else {

        "Belum ada hewan yang sesuai. " +
                "Coba pilih kategori lain atau reset " +
                "filter pencarian."
    }

    BoxWithConstraints(
        modifier = Modifier
            .fillMaxSize()
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = 12.dp
            )
    ) {

        val availableHeight = maxHeight

        Card(
            modifier = Modifier.fillMaxSize(),

            shape = RoundedCornerShape(24.dp),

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
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .heightIn(min = availableHeight)
                    .padding(24.dp),

                horizontalAlignment =
                    Alignment.CenterHorizontally,

                verticalArrangement =
                    Arrangement.spacedBy(
                        12.dp,
                        Alignment.CenterVertically
                    )
            ) {

                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .background(PawPrimaryLight),

                    contentAlignment =
                        Alignment.Center
                ) {

                    Icon(
                        painter = painterResource(
                            R.drawable.ic_empty_search
                        ),

                        contentDescription = null,
                        tint = PawPrimaryDark,

                        modifier = Modifier.size(36.dp)
                    )
                }

                Text(
                    text = "Belum Ada Hewan yang Cocok",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.SemiBold,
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

                CatalogActionButton(
                    text = "Reset Pencarian",
                    onClick = onReset
                )
            }
        }
    }
}

// ERROR STATE

@Composable
private fun CatalogErrorState(
    onRetry: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),

        shape = RoundedCornerShape(24.dp),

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
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(
                    rememberScrollState()
                )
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
                text = "Gagal Memuat Data Hewan",

                style =
                    MaterialTheme.typography.titleMedium,

                color = PawTextPrimary,

                textAlign = TextAlign.Center
            )

            Text(
                text =
                    "Periksa koneksi internet Anda lalu " +
                            "coba muat ulang daftar hewan.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color = PawTextSecondary,

                textAlign = TextAlign.Center
            )

            CatalogActionButton(
                text = "Coba Lagi",
                onClick = onRetry
            )
        }
    }
}

// TOMBOL ACTION

@Composable
private fun CatalogActionButton(
    text: String,
    onClick: () -> Unit
) {

    Button(
        onClick = onClick,

        modifier = Modifier.heightIn(
            min = 52.dp
        ),

        shape = RoundedCornerShape(16.dp),

        colors = ButtonDefaults.buttonColors(
            containerColor = PawPrimary,
            contentColor = Color.White
        ),

        contentPadding = PaddingValues(
            horizontal = 24.dp,
            vertical = 12.dp
        )
    ) {

        Text(
            text = text,

            style =
                MaterialTheme.typography.labelLarge,

            color = Color.White
        )
    }
}