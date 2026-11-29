package com.example.pawmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.repository.ProfileRepository
import com.example.pawmate.data.repository.StorageRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class ProfileUiState(
    val isLoading: Boolean = false,
    val profile: Profile? = null,
    val avatarUrl: String? = null,
    val error: String? = null,
    val message: String? = null
)

class ProfileViewModel : ViewModel() {

    private val profileRepository = ProfileRepository()
    private val storageRepository = StorageRepository()

    var uiState by mutableStateOf(ProfileUiState())
        private set

    // Mengambil profil pengguna
    fun loadProfile() {
        execute {
            refreshProfileData()
        }
    }

    // Mengedit nama dan nomor telepon
    fun updateProfile(
        fullName: String,
        phone: String
    ) {
        if (fullName.isBlank()) {
            uiState = uiState.copy(
                error = "Nama lengkap wajib diisi"
            )
            return
        }

        execute {
            profileRepository.updateProfile(
                fullName,
                phone
            )

            refreshProfileData()

            uiState = uiState.copy(
                message = "Profil berhasil diperbarui"
            )
        }
    }

    // Mengunggah dan mengganti foto profil
    fun uploadAvatar(
        imageBytes: ByteArray,
        mimeType: String
    ) {
        execute {
            val oldPath = uiState.profile?.avatarPath

            val newPath = storageRepository.uploadImage(
                bucket = StorageRepository.AVATARS,
                imageBytes = imageBytes,
                mimeType = mimeType
            )

            profileRepository.updateAvatar(newPath)

            refreshProfileData()

            // Menghapus foto lama yang tidak digunakan
            if (oldPath != null && oldPath != newPath) {
                try {
                    storageRepository.deleteImage(
                        bucket = StorageRepository.AVATARS,
                        path = oldPath
                    )
                } catch (e: CancellationException) {
                    throw e
                } catch (e: Exception) {
                    // Foto baru tetap tersimpan
                }
            }

            uiState = uiState.copy(
                message = "Foto profil berhasil diperbarui"
            )
        }
    }

    // Beralih ke mode Relawan atau Adopter
    fun switchRole(targetRole: String) {
        execute {
            val updatedProfile =
                profileRepository.switchRole(targetRole)

            uiState = uiState.copy(
                profile = updatedProfile,
                message = if (targetRole == "volunteer") {
                    "Berhasil beralih ke mode Relawan"
                } else {
                    "Berhasil beralih ke mode Adopter"
                }
            )
        }
    }

    // Mengambil data profil dan URL foto
    private suspend fun refreshProfileData() {
        val profile = profileRepository.getProfile()

        uiState = uiState.copy(
            profile = profile,
            avatarUrl = null
        )

        val avatarUrl = profile.avatarPath?.let { path ->
            storageRepository.getImageUrl(
                bucket = StorageRepository.AVATARS,
                path = path
            )
        }

        uiState = uiState.copy(
            avatarUrl = avatarUrl
        )
    }

    // Menghapus pesan
    fun clearMessage() {
        uiState = uiState.copy(
            error = null,
            message = null
        )
    }

    // Menangani loading dan error
    private fun execute(
        action: suspend () -> Unit
    ) {
        if (uiState.isLoading) return

        uiState = uiState.copy(
            isLoading = true,
            error = null,
            message = null
        )

        viewModelScope.launch {
            try {
                action()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                uiState = uiState.copy(
                    error = "Proses gagal. Muat ulang profil dan coba lagi."
                )
            } finally {
                uiState = uiState.copy(
                    isLoading = false
                )
            }
        }
    }
}