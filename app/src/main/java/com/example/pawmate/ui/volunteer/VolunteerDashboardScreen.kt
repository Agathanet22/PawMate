package com.example.pawmate.ui.volunteer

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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import coil3.compose.AsyncImage
import com.example.pawmate.R
import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.repository.StorageRepository
import com.example.pawmate.ui.components.PawErrorMessage
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AnimalViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun VolunteerDashboardScreen(
    profile: Profile,
    onAddAnimal: () -> Unit,
    onManageAnimals: () -> Unit,
    onProfileClick: () -> Unit,
    animalViewModel: AnimalViewModel = viewModel()
) {

    val state by animalViewModel.uiState
        .collectAsStateWithLifecycle()

    var initialized by remember {
        mutableStateOf(false)
    }

    var avatarUrl by remember(profile.avatarPath) {
        mutableStateOf<String?>(null)
    }

    LaunchedEffect(Unit) {

        animalViewModel.loadMyAnimals()

        initialized = true
    }

    LaunchedEffect(profile.id, profile.avatarPath) {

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

    val activeAnimals = state.myAnimals.count {
        it.status == "available"
    }

    val activeCount = when {

        !initialized || state.isLoading -> "..."

        state.error != null -> "—"

        else -> activeAnimals.toString()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        // Header dashboard
        VolunteerHeader(
            profile = profile,
            avatarUrl = avatarUrl,
            onProfileClick = onProfileClick,
            onAddAnimal = onAddAnimal
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 24.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(24.dp)
        ) {

            // Ringkasan statistik
            Row(
                modifier = Modifier.fillMaxWidth(),

                horizontalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                VolunteerMetricCard(
                    value = activeCount,
                    label = "Hewan Aktif",
                    modifier = Modifier.weight(1f)
                )

                VolunteerMetricCard(
                    value = "—",
                    label = "Menunggu",
                    modifier = Modifier.weight(1f)
                )

                VolunteerMetricCard(
                    value = "—",
                    label = "Laporan Baru",
                    modifier = Modifier.weight(1f)
                )
            }

            // Error pengambilan data
            state.error?.let { message ->

                Column {

                    PawErrorMessage(
                        message = message
                    )

                    TextButton(
                        onClick = {
                            animalViewModel.loadMyAnimals()
                        }
                    ) {

                        Text(
                            text = "Coba Lagi",
                            color = PawPrimary
                        )
                    }
                }
            }

            // Aksi pengelolaan
            Column(
                verticalArrangement =
                    Arrangement.spacedBy(8.dp)
            ) {

                Text(
                    text = "Aksi Pengelolaan",

                    style =
                        MaterialTheme.typography.titleMedium,

                    color = PawTextPrimary
                )

                Spacer(Modifier.height(4.dp))

                VolunteerActionCard(
                    title = "Kelola Daftar Hewan",

                    description =
                        "Tambah, ubah, atau hapus informasi hewan",

                    icon = R.drawable.ic_paw,

                    onClick = onManageAnimals
                )

                VolunteerActionCard(
                    title = "Tinjau Pengajuan Adopsi",

                    description =
                        "Menunggu integrasi fitur adopsi",

                    icon = R.drawable.ic_review,

                    iconBackground =
                        Color(0xFFF8EBDD),

                    enabled = false,

                    onClick = {}
                )

                VolunteerActionCard(
                    title = "Kelola Laporan Masuk",

                    description =
                        "Menunggu integrasi fitur laporan",

                    icon = R.drawable.ic_report,

                    enabled = false,

                    onClick = {}
                )
            }
        }

        // Navigasi bawah relawan
        VolunteerBottomNavigation(
            selectedMenu = "home",
            onHomeClick = {},
            onAnimalsClick = onManageAnimals,
            onProfileClick = onProfileClick
        )
    }
}

// HEADER RELAWAN

@Composable
private fun VolunteerHeader(
    profile: Profile,
    avatarUrl: String?,
    onProfileClick: () -> Unit,
    onAddAnimal: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                horizontal = 16.dp,
                vertical = 12.dp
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

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PawPrimaryLight)
                    .padding(
                        horizontal = 8.dp,
                        vertical = 4.dp
                    )
            ) {

                Text(
                    text = "Relawan",

                    style =
                        MaterialTheme.typography.labelMedium,

                    color = PawPrimaryDark
                )
            }

            val firstName = profile.fullName
                .trim()
                .substringBefore(" ")
                .ifBlank { "Relawan" }

            Text(
                text = "Halo, $firstName!",
                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = PawTextPrimary
            )
        }

        Box(
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
                .background(PawAccent)
                .clickable {
                    onAddAnimal()
                },

            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_add
                ),

                contentDescription = "Tambah Hewan",
                tint = PawTextPrimary,

                modifier = Modifier.size(22.dp)
            )
        }
    }
}

// KARTU STATISTIK

@Composable
private fun VolunteerMetricCard(
    value: String,
    label: String,
    modifier: Modifier = Modifier
) {

    Column(
        modifier = modifier
            .heightIn(min = 106.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(PawPrimary)
            .padding(12.dp),

        verticalArrangement =
            Arrangement.spacedBy(8.dp)
    ) {

        Icon(
            painter = painterResource(
                R.drawable.ic_paw
            ),

            contentDescription = null,
            tint = Color.White,

            modifier = Modifier.size(22.dp)
        )

        Column {

            Text(
                text = value,
                fontSize = 24.sp,
                fontWeight = FontWeight.Bold,
                color = Color.White
            )

            Text(
                text = label,

                style =
                    MaterialTheme.typography.bodySmall,

                color = Color.White
            )
        }
    }
}

// KARTU AKSI PENGELOLAAN

@Composable
private fun VolunteerActionCard(
    title: String,
    description: String,
    icon: Int,
    iconBackground: Color = PawPrimaryLight,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(
                enabled = enabled,
                onClick = onClick
            ),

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

        Row(
            modifier = Modifier.padding(16.dp),

            verticalAlignment =
                Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(16.dp))
                    .background(iconBackground),

                contentAlignment =
                    Alignment.Center
            ) {

                Icon(
                    painter = painterResource(icon),

                    contentDescription = null,
                    tint = PawPrimaryDark,

                    modifier = Modifier.size(22.dp)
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
                        MaterialTheme.typography.titleMedium,

                    color = PawTextPrimary
                )

                Text(
                    text = description,

                    style =
                        MaterialTheme.typography.bodySmall,

                    color = PawTextSecondary
                )
            }

            Icon(
                painter = painterResource(
                    R.drawable.ic_chevron_right
                ),

                contentDescription = null,
                tint = PawTextSecondary,

                modifier = Modifier.size(24.dp)
            )
        }
    }
}

// BOTTOM NAVIGATION RELAWAN

@Composable
fun VolunteerBottomNavigation(
    selectedMenu: String,
    onHomeClick: () -> Unit,
    onAnimalsClick: () -> Unit,
    onProfileClick: () -> Unit
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 12.dp,
                end = 12.dp,
                bottom = 16.dp,
                top = 4.dp
            )
            .clip(RoundedCornerShape(24.dp))
            .background(PawPrimary)
            .padding(8.dp),

        horizontalArrangement =
            Arrangement.SpaceBetween,

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        VolunteerNavigationItem(
            label = "Beranda",
            icon = R.drawable.ic_dashboard,
            selected = selectedMenu == "home",
            onClick = onHomeClick
        )

        VolunteerNavigationItem(
            label = "Hewan",
            icon = R.drawable.ic_paw,
            selected = selectedMenu == "animals",
            onClick = onAnimalsClick
        )

        VolunteerNavigationItem(
            label = "Adopsi",
            icon = R.drawable.ic_review,
            selected = false,
            enabled = false,
            onClick = {}
        )

        VolunteerNavigationItem(
            label = "Laporan",
            icon = R.drawable.ic_report,
            selected = false,
            enabled = false,
            onClick = {}
        )

        VolunteerNavigationItem(
            label = "Profil",
            icon = R.drawable.ic_profile,
            selected = selectedMenu == "profile",
            onClick = onProfileClick
        )
    }
}

@Composable
private fun VolunteerNavigationItem(
    label: String,
    icon: Int,
    selected: Boolean,
    enabled: Boolean = true,
    onClick: () -> Unit
) {

    Column(
        modifier = Modifier
            .heightIn(min = 44.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(
                if (selected) {
                    PawAccent
                } else {
                    Color.Transparent
                }
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(
                horizontal = if (selected) 8.dp else 4.dp,
                vertical = 4.dp
            ),

        horizontalAlignment =
            Alignment.CenterHorizontally,

        verticalArrangement =
            Arrangement.Center
    ) {

        val contentColor =
            if (selected) {
                PawTextPrimary
            } else {
                Color.White
            }

        Icon(
            painter = painterResource(icon),

            contentDescription = null,
            tint = contentColor,

            modifier = Modifier.size(20.dp)
        )

        Text(
            text = label,
            fontSize = 11.sp,
            color = contentColor,
            maxLines = 1
        )
    }
}