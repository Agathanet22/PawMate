package com.example.pawmate.ui.profile

import com.example.pawmate.ui.adopter.AdopterBottomNavigation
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
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.pawmate.R
import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.repository.StorageRepository
import com.example.pawmate.ui.components.PawButton
import com.example.pawmate.ui.components.PawErrorMessage
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AuthViewModel
import kotlinx.coroutines.CancellationException

@Composable
fun ProfileScreen(
    profile: Profile,
    authViewModel: AuthViewModel,
    onHomeClick: () -> Unit,
    onAdoptionClick: (() -> Unit)? = null
) {

    val state = authViewModel.uiState

    val email = remember(profile.id) {
        authViewModel.getCurrentEmail()
    }

    var selectedRole by rememberSaveable(
        profile.id,
        profile.activeRole
    ) {
        mutableStateOf(profile.activeRole)
    }

    var avatarUrl by remember(profile.avatarPath) {
        mutableStateOf<String?>(null)
    }

    var showLogoutDialog by rememberSaveable {
        mutableStateOf(false)
    }

    val roleChanged =
        selectedRole != profile.activeRole

    val isVolunteer =
        profile.activeRole == "volunteer"

    // Mengambil foto profil dari Supabase Storage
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
    ) {

        // Header profil
        ProfileHeader(
            isVolunteer = isVolunteer
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = 20.dp
                ),

            verticalArrangement =
                Arrangement.spacedBy(20.dp)
        ) {

            // Identitas pengguna
            ProfileIdentityCard(
                profile = profile,
                avatarUrl = avatarUrl
            )

            // Informasi akun
            ProfileInformationCard(
                profile = profile,
                email = email
            )

            // Penggantian mode pengguna
            ProfileRoleCard(
                currentRole = profile.activeRole,
                selectedRole = selectedRole,
                isLoading = state.isLoading,

                onRoleSelected = { role ->

                    selectedRole = role

                    authViewModel.clearMessage()
                },

                onSave = {

                    authViewModel.switchRole(
                        selectedRole
                    )
                }
            )

            // Pesan error
            state.error?.let { error ->

                PawErrorMessage(
                    message = error
                )
            }

            // Tombol logout
            ProfileLogoutButton(
                enabled = !state.isLoading,

                onClick = {
                    showLogoutDialog = true
                }
            )
        }

        // Bottom Navigation

        if (isVolunteer) {

            ProfileBottomNavigation(
                isVolunteer = true,
                enabled = !state.isLoading,
                onHomeClick = onHomeClick
            )

        } else {

            AdopterBottomNavigation(
                selectedTab = "profile",
                enabled = !state.isLoading,
                onHomeClick = onHomeClick,
                onAdoptionClick = onAdoptionClick,
                onProfileClick = {}
            )
        }
    }

    // Konfirmasi keluar akun
    if (showLogoutDialog) {

        AlertDialog(
            onDismissRequest = {
                showLogoutDialog = false
            },

            containerColor = PawSurface,

            title = {
                Text(
                    text = "Keluar dari PawMate?",
                    color = PawTextPrimary
                )
            },

            text = {
                Text(
                    text =
                        "Kamu dapat masuk kembali menggunakan akun yang sama.",

                    color = PawTextSecondary
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showLogoutDialog = false

                        authViewModel.logout()
                    }
                ) {

                    Text(
                        text = "Keluar",
                        color = Color(0xFFC94C4C)
                    )
                }
            },

            dismissButton = {

                TextButton(
                    onClick = {
                        showLogoutDialog = false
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

// HEADER PROFIL

@Composable
private fun ProfileHeader(
    isVolunteer: Boolean
) {

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(
                start = 16.dp,
                end = 16.dp,
                top = 8.dp,
                bottom = 12.dp
            ),

        verticalArrangement =
            Arrangement.spacedBy(2.dp)
    ) {

        Text(
            text = "Profil Saya",
            fontSize = 24.sp,
            fontWeight = FontWeight.Bold,
            color = PawTextPrimary
        )

        Text(
            text = if (isVolunteer) {

                "Informasi akun relawan PawMate"

            } else {

                "Informasi akun adopter PawMate"
            },

            style =
                MaterialTheme.typography.bodySmall,

            color = PawTextSecondary
        )
    }
}

// KARTU IDENTITAS PENGGUNA

@Composable
private fun ProfileIdentityCard(
    profile: Profile,
    avatarUrl: String?
) {

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(PawPrimary)
            .padding(20.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(16.dp)
    ) {

        Box(
            modifier = Modifier
                .size(64.dp)
                .clip(CircleShape)
                .background(Color.White)
                .padding(4.dp),

            contentAlignment = Alignment.Center
        ) {

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clip(CircleShape)
                    .background(PawPrimaryLight),

                contentAlignment = Alignment.Center
            ) {

                Icon(
                    painter = painterResource(
                        R.drawable.ic_profile_info
                    ),

                    contentDescription = "Foto profil",
                    tint = PawPrimary,
                    modifier = Modifier.size(30.dp)
                )

                if (avatarUrl != null) {

                    AsyncImage(
                        model = avatarUrl,
                        contentDescription = "Foto pengguna",

                        contentScale = ContentScale.Crop,

                        modifier = Modifier.fillMaxSize()
                    )
                }
            }
        }

        Column(
            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = profile.fullName.ifBlank {
                    "Pengguna PawMate"
                },

                fontSize = 20.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White
            )

            Box(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(PawAccent)
                    .padding(
                        horizontal = 10.dp,
                        vertical = 4.dp
                    )
            ) {

                Text(
                    text = roleLabel(profile.activeRole),

                    style =
                        MaterialTheme.typography.labelMedium,

                    color = PawTextPrimary
                )
            }
        }
    }
}

// KARTU INFORMASI AKUN

@Composable
private fun ProfileInformationCard(
    profile: Profile,
    email: String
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
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )
    ) {

        Column(
            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            ProfileInfoRow(
                title = "Nama Lengkap",
                value = profile.fullName
            )

            ProfileInfoRow(
                title = "Email",
                value = email
            )

            ProfileInfoRow(
                title = "Nomor Telepon",
                value = profile.phone.orEmpty()
            )
        }
    }
}

@Composable
private fun ProfileInfoRow(
    title: String,
    value: String
) {

    Row(
        modifier = Modifier.fillMaxWidth(),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(PawPrimaryLight),

            contentAlignment = Alignment.Center
        ) {

            Icon(
                painter = painterResource(
                    R.drawable.ic_profile_info
                ),

                contentDescription = null,
                tint = PawPrimaryDark,

                modifier = Modifier.size(20.dp)
            )
        }

        Column(
            modifier = Modifier.weight(1f)
        ) {

            Text(
                text = title,

                style =
                    MaterialTheme.typography.labelMedium,

                color = PawTextSecondary
            )

            Text(
                text = value.ifBlank {
                    "Belum tersedia"
                },

                style =
                    MaterialTheme.typography.bodyMedium,

                color = PawTextPrimary
            )
        }
    }
}

// KARTU SWITCH ROLE

@Composable
private fun ProfileRoleCard(
    currentRole: String,
    selectedRole: String,
    isLoading: Boolean,
    onRoleSelected: (String) -> Unit,
    onSave: () -> Unit
) {

    val roleChanged =
        selectedRole != currentRole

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
                Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Mode Pengguna",

                style =
                    MaterialTheme.typography.titleMedium,

                color = PawTextPrimary
            )

            Text(
                text =
                    "Pilih peran sesuai aktivitas yang ingin dilakukan.",

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawTextSecondary
            )

            // Mode Adopter
            RoleOption(
                title = "Adopter",

                description =
                    "Mencari hewan untuk diadopsi",

                icon = R.drawable.ic_adoption,

                selected =
                    selectedRole == "adopter",

                enabled = !isLoading,

                onClick = {
                    onRoleSelected("adopter")
                }
            )

            // Mode Relawan
            RoleOption(
                title = "Relawan",

                description =
                    "Mengelola informasi hewan",

                icon = R.drawable.paw_logo,

                selected =
                    selectedRole == "volunteer",

                enabled = !isLoading,

                onClick = {
                    onRoleSelected("volunteer")
                }
            )

            Text(
                text =
                    "Mode aktif: ${roleLabel(currentRole)}",

                style =
                    MaterialTheme.typography.bodySmall,

                color = PawPrimaryDark
            )

            PawButton(
                text = "Simpan Mode Pengguna",

                enabled =
                    roleChanged && !isLoading,

                isLoading =
                    isLoading && roleChanged,

                onClick = onSave
            )
        }
    }
}

// PILIHAN MODE PENGGUNA

@Composable
private fun RoleOption(
    title: String,
    description: String,
    icon: Int,
    selected: Boolean,
    enabled: Boolean,
    onClick: () -> Unit
) {

    val backgroundColor =
        if (selected) {
            PawPrimaryLight
        } else {
            Color.White
        }

    val borderColor =
        if (selected) {
            PawPrimary
        } else {
            PawBorder
        }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(backgroundColor)
            .border(
                1.dp,
                borderColor,
                RoundedCornerShape(16.dp)
            )
            .clickable(
                enabled = enabled,
                onClick = onClick
            )
            .padding(12.dp),

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)
    ) {

        Icon(
            painter = painterResource(icon),

            contentDescription = null,
            tint = PawPrimary,

            modifier = Modifier.size(26.dp)
        )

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

        RadioButton(
            selected = selected,

            onClick = null,

            enabled = enabled,

            colors = RadioButtonDefaults.colors(
                selectedColor = PawPrimary,
                unselectedColor = PawTextSecondary
            )
        )
    }
}

// TOMBOL KELUAR

@Composable
private fun ProfileLogoutButton(
    enabled: Boolean,
    onClick: () -> Unit
) {

    val dangerColor = Color(0xFFC94C4C)

    OutlinedButton(
        onClick = onClick,

        enabled = enabled,

        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp),

        shape = RoundedCornerShape(16.dp),

        border = BorderStroke(
            1.dp,
            dangerColor
        ),

        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = Color.White,
            contentColor = dangerColor
        )
    ) {

        Icon(
            painter = painterResource(
                R.drawable.ic_logout
            ),

            contentDescription = null,

            modifier = Modifier.size(20.dp)
        )

        Spacer(
            modifier = Modifier.width(8.dp)
        )

        Text(
            text = "Keluar",

            style =
                MaterialTheme.typography.labelLarge
        )
    }
}

// BOTTOM NAVIGATION PROFIL

@Composable
private fun ProfileBottomNavigation(
    isVolunteer: Boolean,
    enabled: Boolean,
    onHomeClick: () -> Unit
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

        ProfileNavigationItem(
            icon = R.drawable.ic_home_outline,

            label = if (isVolunteer) {
                "Dashboard"
            } else {
                "Beranda"
            },

            enabled = enabled,

            onClick = onHomeClick
        )

        // Menu milik Fitur 2 dan Fitur 3
        if (!isVolunteer) {

            ProfileNavigationItem(
                icon = R.drawable.ic_adoption,
                label = "Adopsi",
                enabled = false,
                onClick = {}
            )

            ProfileNavigationItem(
                icon = R.drawable.ic_report,
                label = "Laporan",
                enabled = false,
                onClick = {}
            )
        }

        // Profil aktif
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(20.dp))
                .background(PawAccent)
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
                painter = painterResource(
                    R.drawable.ic_profile_active
                ),

                contentDescription = null,
                tint = PawTextPrimary,

                modifier = Modifier.size(20.dp)
            )

            Text(
                text = "Profil",

                style =
                    MaterialTheme.typography.labelMedium,

                color = PawTextPrimary
            )
        }
    }
}

@Composable
private fun ProfileNavigationItem(
    icon: Int,
    label: String,
    enabled: Boolean,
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

            color = Color.White,

            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

// FORMAT NAMA ROLE

private fun roleLabel(
    role: String
): String {

    return when (role) {

        "volunteer" -> "Relawan"

        else -> "Adopter"
    }
}