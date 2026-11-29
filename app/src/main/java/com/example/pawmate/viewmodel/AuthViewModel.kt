package com.example.pawmate.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.remote.SupabaseClient
import com.example.pawmate.data.repository.AuthRepository
import com.example.pawmate.data.repository.ProfileRepository
import io.github.jan.supabase.auth.auth
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

data class AuthUiState(
    val isLoading: Boolean = false,
    val isLoggedIn: Boolean = false,
    val profile: Profile? = null,
    val error: String? = null,
    val message: String? = null
)

class AuthViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val profileRepository = ProfileRepository()

    var uiState by mutableStateOf(AuthUiState())
        private set

    init {
        checkSession()
    }

    fun checkSession() {
        execute {
            SupabaseClient.client.auth.awaitInitialization()

            if (authRepository.isLoggedIn()) {
                loadProfile()
            } else {
                uiState = AuthUiState()
            }
        }
    }

    fun login(email: String, password: String) {
        if (email.isBlank() || password.isBlank()) {
            uiState = uiState.copy(
                error = "Email dan password wajib diisi"
            )
            return
        }

        execute {
            authRepository.login(email, password)
            loadProfile()
        }
    }

    fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
        confirmPassword: String
    ) {
        val validationError = when {
            fullName.isBlank() ->
                "Nama lengkap wajib diisi"

            email.isBlank() ->
                "Email wajib diisi"

            phone.isBlank() ->
                "Nomor telepon wajib diisi"

            password.length < 8 ->
                "Password minimal 8 karakter"

            password != confirmPassword ->
                "Konfirmasi password tidak sesuai"

            else -> null
        }

        if (validationError != null) {
            uiState = uiState.copy(
                error = validationError
            )
            return
        }

        execute {
            authRepository.register(
                fullName,
                email,
                phone,
                password
            )

            if (authRepository.isLoggedIn()) {
                loadProfile()
            } else {
                uiState = AuthUiState(
                    message = "Silakan verifikasi email sebelum login."
                )
            }
        }
    }

    private suspend fun loadProfile() {
        val profile = profileRepository.getProfile()

        uiState = AuthUiState(
            isLoggedIn = true,
            profile = profile
        )
    }

    // Mengambil email pengguna aktif
    fun getCurrentEmail(): String {
        return authRepository
            .getCurrentUserEmail()
            .orEmpty()
    }

    // Mengganti mode pengguna
    fun switchRole(targetRole: String) {

        if (targetRole !in listOf("adopter", "volunteer")) {
            return
        }

        if (uiState.profile?.activeRole == targetRole) {
            return
        }

        execute {

            val updatedProfile =
                profileRepository.switchRole(targetRole)

            uiState = uiState.copy(
                isLoggedIn = true,
                profile = updatedProfile,
                error = null,
                message = null
            )
        }
    }

    fun refreshProfile() {
        execute {
            loadProfile()
        }
    }

    fun logout() {
        execute {
            authRepository.logout()
            uiState = AuthUiState()
        }
    }

    fun clearMessage() {
        uiState = uiState.copy(
            error = null,
            message = null
        )
    }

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
                    error = "Proses gagal. Periksa koneksi atau data akun, lalu coba lagi."
                )
            } finally {
                uiState = uiState.copy(
                    isLoading = false
                )
            }
        }
    }
}