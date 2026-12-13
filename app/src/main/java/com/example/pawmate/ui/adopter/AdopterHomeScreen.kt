package com.example.pawmate.ui.adopter

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.pawmate.R
import com.example.pawmate.data.model.Animal
import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.repository.StorageRepository
import com.example.pawmate.ui.components.PawAnimalImage
import com.example.pawmate.ui.components.PawLoading
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun AdopterHomeScreen(
    profile: Profile,
    onCatalogClick: (String) -> Unit,
    onAnimalClick: (String) -> Unit,
    onProfileClick: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel(),
    onAdoptionClick: (() -> Unit)? = null
) {

    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    var selectedCategory by rememberSaveable {
        mutableStateOf("all")
    }

    var avatarUrl by remember(profile.avatarPath) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {
        animalViewModel.loadAnimals()
    }

    LaunchedEffect(profile.avatarPath) {

        val path = profile.avatarPath

        avatarUrl = if (path.isNullOrBlank()) {
            null
        } else {
            try {
                StorageRepository().getImageUrl(
                    bucket = StorageRepository.AVATARS,
                    path = path
                )
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                null
            }
        }
    }

    val filteredAnimals = state.animals.filter {
        selectedCategory == "all" ||
                it.species == selectedCategory
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        HomeHeader(
            profile = profile,
            avatarUrl = avatarUrl,
            onSearchClick = {
                onCatalogClick("all")
            },
            onProfileClick = onProfileClick
        )

        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),

            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(24.dp)
        ) {

            // Banner adopsi
            item {

                AdoptionBanner(
                    onClick = {
                        onCatalogClick("all")
                    }
                )
            }

            // Kategori hewan
            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    HomeSectionHeader(
                        title = "Kategori Hewan",
                        onSeeAll = {
                            onCatalogClick("all")
                        }
                    )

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
                                    selectedCategory ==
                                            category.first,

                                onClick = {
                                    selectedCategory =
                                        category.first
                                }
                            )
                        }
                    }
                }
            }

            // Hewan pilihan
            item {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(12.dp)
                ) {

                    HomeSectionHeader(
                        title = "Hewan Pilihan",
                        onSeeAll = {
                            onCatalogClick(selectedCategory)
                        }
                    )

                    when {

                        state.isLoading -> {

                            PawLoading(
                                message =
                                    "Memuat data hewan..."
                            )
                        }

                        state.error != null -> {

                            Column(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalAlignment =
                                    Alignment.CenterHorizontally
                            ) {

                                Text(
                                    text = state.error.orEmpty(),
                                    color =
                                        MaterialTheme.colorScheme.error,

                                    style =
                                        MaterialTheme.typography.bodySmall
                                )

                                TextButton(
                                    onClick = {
                                        animalViewModel
                                            .loadAnimals()
                                    }
                                ) {
                                    Text("Coba Lagi")
                                }
                            }
                        }

                        filteredAnimals.isEmpty() -> {

                            HomeEmptyAnimals()
                        }

                        else -> {

                            Row(
                                modifier =
                                    Modifier.fillMaxWidth(),

                                horizontalArrangement =
                                    Arrangement.spacedBy(12.dp)
                            ) {

                                filteredAnimals
                                    .take(2)
                                    .forEach { animal ->

                                        HomeAnimalCard(
                                            animal = animal,

                                            imageUrl =
                                                state.imageUrls[
                                                    animal.id
                                                ],

                                            modifier =
                                                Modifier.weight(1f),

                                            onClick = {
                                                onAnimalClick(
                                                    animal.id
                                                )
                                            }
                                        )
                                    }

                                if (
                                    filteredAnimals.size == 1
                                ) {

                                    Spacer(
                                        modifier =
                                            Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Hewan terbaru
            if (
                !state.isLoading &&
                state.error == null &&
                filteredAnimals.isNotEmpty()
            ) {

                item {

                    Column(
                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        HomeSectionHeader(
                            title = "Baru Ditambahkan",
                            onSeeAll = {
                                onCatalogClick(
                                    selectedCategory
                                )
                            }
                        )

                        filteredAnimals
                            .take(3)
                            .forEach { animal ->

                                RecentAnimalCard(
                                    animal = animal,

                                    imageUrl =
                                        state.imageUrls[
                                            animal.id
                                        ],

                                    onClick = {
                                        onAnimalClick(
                                            animal.id
                                        )
                                    }
                                )
                            }
                    }
                }
            }
        }

        AdopterBottomNavigation(
            selectedTab = "home",
            onProfileClick = onProfileClick,
            onAdoptionClick = onAdoptionClick
        )
    }
}

// HEADER BERANDA

@Composable
private fun HomeHeader(
    profile: Profile,
    avatarUrl: String?,
    onSearchClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 10.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PawPrimaryLight)
                .border(
                    2.dp,
                    Color.White,
                    CircleShape
                )
                .clickable {
                    onProfileClick()
                },

            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_profile
                ),

                contentDescription = "Profil",
                tint = PawPrimary,
                modifier = Modifier.size(24.dp)
            )

            if (avatarUrl != null) {

                AsyncImage(
                    model = avatarUrl,
                    contentDescription = "Foto profil",
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }
        }

        Spacer(Modifier.width(12.dp))

        Column(
            modifier = Modifier.weight(1f)
        ) {

            val firstName = profile.fullName
                .trim()
                .substringBefore(" ")
                .ifBlank { "PawMate" }

            Text(
                text = "Halo, $firstName!",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawTextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Text(
                text =
                    "Temukan teman baru yang butuh rumah",

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawTextSecondary
            )
        }

        Spacer(Modifier.width(8.dp))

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
                    onSearchClick()
                },

            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_search
                ),

                contentDescription = "Cari hewan",
                tint = PawTextPrimary,
                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// BANNER ADOPSI

@Composable
private fun AdoptionBanner(
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 178.dp)
            .clip(RoundedCornerShape(24.dp))
            .background(PawPrimary)
    ) {

        Image(
            painter = painterResource(
                R.drawable.home_banner
            ),

            contentDescription = "Anjing siap diadopsi",
            contentScale = ContentScale.Crop,

            modifier = Modifier
                .align(Alignment.BottomEnd)
                .fillMaxWidth(0.46f)
                .height(156.dp)
                .clip(
                    RoundedCornerShape(
                        topStart = 20.dp
                    )
                )
        )

        Column(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .fillMaxWidth(0.57f)
                .padding(
                    start = 20.dp,
                    top = 18.dp,
                    bottom = 18.dp,
                    end = 4.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = "Adopsi Sekarang",
                fontSize = 20.sp,
                lineHeight = 26.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Text(
                text =
                    "Setiap paw berhak punya rumah yang aman dan hangat.",

                style =
                    MaterialTheme.typography.bodySmall,

                color = Color.White
            )

            Spacer(Modifier.height(4.dp))

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PawAccent)
                    .clickable {
                        onClick()
                    }
                    .padding(
                        horizontal = 16.dp,
                        vertical = 12.dp
                    )
            ) {

                Text(
                    text = "Jelajahi Hewan",

                    style =
                        MaterialTheme.typography.labelMedium,

                    color = PawTextPrimary
                )
            }
        }
    }
}

// JUDUL SECTION

@Composable
private fun HomeSectionHeader(
    title: String,
    onSeeAll: () -> Unit
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Text(
            text = title,
            style =
                MaterialTheme.typography.titleMedium,

            color = PawTextPrimary
        )

        Text(
            text = "Lihat Semua",

            style =
                MaterialTheme.typography.labelMedium,

            color = PawPrimary,

            modifier = Modifier.clickable {
                onSeeAll()
            }
        )
    }
}

// CHIP KATEGORI

@Composable
fun HomeCategoryChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit
) {

    Box(
        modifier = Modifier
            .heightIn(min = 40.dp)
            .clip(CircleShape)
            .background(
                if (selected) {
                    PawAccent
                } else {
                    Color.White
                }
            )
            .border(
                width = 1.dp,

                color = if (selected) {
                    PawAccent
                } else {
                    PawBorder
                },

                shape = CircleShape
            )
            .clickable {
                onClick()
            }
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
            ),

        contentAlignment = Alignment.Center
    ) {

        Text(
            text = text,

            style =
                MaterialTheme.typography.labelMedium,

            color = PawTextPrimary
        )
    }
}

// CARD HEWAN PILIHAN

@Composable
fun HomeAnimalCard(
    animal: Animal,
    imageUrl: String?,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {

    Card(
        modifier = modifier
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            PawBorder
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(8.dp),

            verticalArrangement =
                Arrangement.spacedBy(8.dp)
        ) {

            Box {

                PawAnimalImage(
                    imageUrl = imageUrl,

                    contentDescription = animal.name,

                    modifier = Modifier
                        .fillMaxWidth()
                        .height(128.dp)
                )

                AvailableBadge(
                    modifier = Modifier.padding(8.dp)
                )
            }

            Column(
                modifier = Modifier.padding(
                    start = 4.dp,
                    end = 4.dp,
                    bottom = 4.dp
                ),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = animal.name,

                    style =
                        MaterialTheme.typography.titleMedium,

                    color = PawTextPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text =
                        "${animalBreed(animal)} • " +
                                animalAge(animal.ageMonths),

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                AnimalLocation(
                    location = animal.location
                )
            }
        }
    }
}

// CARD HEWAN TERBARU

@Composable
private fun RecentAnimalCard(
    animal: Animal,
    imageUrl: String?,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable {
                onClick()
            },

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),

        border = androidx.compose.foundation.BorderStroke(
            1.dp,
            PawBorder
        )
    ) {

        Row(
            modifier = Modifier.padding(8.dp),

            horizontalArrangement =
                Arrangement.spacedBy(12.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            PawAnimalImage(
                imageUrl = imageUrl,
                contentDescription = animal.name,
                modifier = Modifier.size(80.dp)
            )

            Column(
                modifier = Modifier.weight(1f),

                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Row(
                    modifier =
                        Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = animal.name,

                        style =
                            MaterialTheme.typography.titleMedium,

                        color = PawTextPrimary,
                        modifier = Modifier.weight(1f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    AvailableBadge()
                }

                val gender =
                    if (animal.gender == "male") {
                        "Jantan"
                    } else {
                        "Betina"
                    }

                Text(
                    text =
                        "${animalBreed(animal)} • " +
                                "${animalAge(animal.ageMonths)} • " +
                                gender,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                AnimalLocation(
                    location = animal.location
                )
            }
        }
    }
}

// BADGE TERSEDIA

@Composable
private fun AvailableBadge(
    modifier: Modifier = Modifier
) {

    Box(
        modifier = modifier
            .clip(CircleShape)
            .background(PawPrimaryLight)
            .padding(
                horizontal = 8.dp,
                vertical = 4.dp
            )
    ) {

        Text(
            text = "Tersedia",

            style =
                MaterialTheme.typography.labelMedium,

            color = PawPrimaryDark
        )
    }
}

// LOKASI HEWAN

@Composable
private fun AnimalLocation(
    location: String
) {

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
            modifier = Modifier.size(15.dp)
        )

        Text(
            text = location,

            style =
                MaterialTheme.typography.bodySmall,

            color = PawTextSecondary,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// EMPTY STATE

@Composable
private fun HomeEmptyAnimals() {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White)
            .border(
                1.dp,
                PawBorder,
                RoundedCornerShape(20.dp)
            )
            .padding(24.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Image(
            painter = painterResource(
                R.drawable.paw_logo
            ),

            contentDescription = null,
            modifier = Modifier.size(48.dp)
        )

        Text(
            text = "Belum Ada Hewan",

            style =
                MaterialTheme.typography.titleMedium,

            color = PawTextPrimary
        )

        Text(
            text =
                "Hewan yang tersedia akan ditampilkan di sini.",

            style =
                MaterialTheme.typography.bodySmall,

            color = PawTextSecondary,

            textAlign =
                androidx.compose.ui.text.style.TextAlign.Center
        )
    }
}


// BOTTOM NAVIGATION

@Composable
fun AdopterBottomNavigation(
    onProfileClick: () -> Unit,
    onHomeClick: () -> Unit = {},
    onAdoptionClick: (() -> Unit)? = null,
    selectedTab: String = "home",
    enabled: Boolean = true
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                bottom = 16.dp,
                top = 4.dp
            )
            .clip(RoundedCornerShape(24.dp))
            .background(PawPrimary)
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.SpaceBetween
    ) {

        // MENU BERANDA

        if (selectedTab == "home") {

            ActiveAdopterNavigationItem(
                icon = R.drawable.ic_home,
                label = "Beranda",
                enabled = enabled,
                onClick = onHomeClick
            )

        } else {

            HomeNavigationItem(
                icon = R.drawable.ic_home_outline,
                label = "Beranda",
                enabled = enabled,
                onClick = onHomeClick
            )
        }

        // MENU ADOPSI

        if (selectedTab == "adoption") {

            ActiveAdopterNavigationItem(
                icon = R.drawable.ic_adoption,
                label = "Adopsi",
                enabled = enabled,
                onClick = {
                    onAdoptionClick?.invoke()
                }
            )

        } else {

            HomeNavigationItem(
                icon = R.drawable.ic_adoption,
                label = "Adopsi",
                enabled = enabled &&
                        onAdoptionClick != null,
                onClick = {
                    onAdoptionClick?.invoke()
                }
            )
        }

        // MENU LAPORAN - ANGGOTA 3

        HomeNavigationItem(
            icon = R.drawable.ic_report,
            label = "Laporan",
            enabled = false,
            onClick = {}
        )

        // MENU PROFIL

        if (selectedTab == "profile") {

            ActiveAdopterNavigationItem(
                icon = R.drawable.ic_profile_active,
                label = "Profil",
                enabled = enabled,
                onClick = onProfileClick
            )

        } else {

            HomeNavigationItem(
                icon = R.drawable.ic_profile,
                label = "Profil",
                enabled = enabled,
                onClick = onProfileClick
            )
        }
    }
}


// ITEM NAVIGASI AKTIF

@Composable
private fun ActiveAdopterNavigationItem(
    icon: Int,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(20.dp))
            .background(PawAccent)
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                horizontal = 12.dp,
                vertical = 8.dp
            ),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(4.dp)
    ) {

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = PawTextPrimary,
            modifier = Modifier.size(20.dp)
        )

        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = PawTextPrimary
        )
    }
}


@Composable
private fun HomeNavigationItem(
    icon: Int,
    label: String,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 4.dp),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        Icon(
            painter = painterResource(icon),
            contentDescription = null,
            tint = Color.White,
            modifier = Modifier.size(22.dp)
        )

        Text(
            text = label,

            style =
                MaterialTheme.typography.labelMedium,

            color = Color.White
        )
    }
}

// FORMAT INFORMASI HEWAN

private fun animalBreed(
    animal: Animal
): String {

    return animal.breed
        ?.takeIf { it.isNotBlank() }
        ?: when (animal.species) {
            "cat" -> "Kucing"
            "dog" -> "Anjing"
            else -> "Lainnya"
        }
}

private fun animalAge(
    months: Int
): String {

    val years = months / 12
    val remainingMonths = months % 12

    return when {

        years == 0 ->
            "$months bulan"

        remainingMonths == 0 ->
            "$years tahun"

        else ->
            "$years tahun $remainingMonths bulan"
    }
}