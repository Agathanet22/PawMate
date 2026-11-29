package com.example.pawmate.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.pawmate.R
import com.example.pawmate.ui.components.*
import com.example.pawmate.ui.theme.*
import com.example.pawmate.viewmodel.AuthViewModel

@Composable
fun LoginScreen(
    authViewModel: AuthViewModel,
    onRegisterClick: () -> Unit
) {
    var email by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    val state = authViewModel.uiState

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(PawBackground)
            .systemBarsPadding()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(
                horizontal = 16.dp,
                vertical = 24.dp
            )
    ) {

        // Logo PawMate
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.End
        ) {
            Row(
                modifier = Modifier
                    .background(
                        PawPrimaryLight,
                        CircleShape
                    )
                    .padding(
                        horizontal = 12.dp,
                        vertical = 4.dp
                    ),

                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Image(
                    painter = painterResource(R.drawable.paw_logo),
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )

                Text(
                    text = "PawMate",
                    style = MaterialTheme.typography.titleMedium,
                    color = PawPrimaryDark
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Judul halaman
        Text(
            text = "Selamat Datang Kembali!",
            style = MaterialTheme.typography.headlineMedium,
            color = PawTextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Masuk ke akunmu untuk melanjutkan perjalanan adopsi atau memantau laporan hewan.",
            style = MaterialTheme.typography.bodyMedium,
            color = PawTextSecondary
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Formulir login
        PawCard {

            PawTextField(
                value = email,
                onValueChange = {
                    email = it
                    authViewModel.clearMessage()
                },
                label = "Email",
                placeholder = "Masukkan email",
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading
            )

            PawTextField(
                value = password,
                onValueChange = {
                    password = it
                    authViewModel.clearMessage()
                },
                label = "Kata Sandi",
                placeholder = "Masukkan kata sandi",
                isPassword = true,
                enabled = !state.isLoading
            )

            // Pesan error
            state.error?.let { error ->
                PawErrorMessage(message = error)
            }

            // Pesan berhasil
            state.message?.let { message ->
                PawSuccessMessage(message = message)
            }

            Spacer(modifier = Modifier.height(8.dp))

            PawButton(
                text = "Masuk dengan Email",
                onClick = {
                    authViewModel.login(
                        email = email,
                        password = password
                    )
                },
                isLoading = state.isLoading,
                enabled = !state.isLoading
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Navigasi ke Register
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Belum punya akun?",
                style = MaterialTheme.typography.bodyMedium,
                color = PawTextSecondary
            )

            TextButton(
                onClick = {
                    authViewModel.clearMessage()
                    onRegisterClick()
                },
                enabled = !state.isLoading
            ) {
                Text(
                    text = "Daftar Sekarang",
                    style = MaterialTheme.typography.labelLarge,
                    color = PawPrimary
                )
            }
        }
    }
}