package com.example.pawmate.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.BorderStroke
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
fun RegisterScreen(
    authViewModel: AuthViewModel,
    onLoginClick: () -> Unit
) {
    var fullName by rememberSaveable {
        mutableStateOf("")
    }

    var email by rememberSaveable {
        mutableStateOf("")
    }

    var phone by rememberSaveable {
        mutableStateOf("")
    }

    var password by remember {
        mutableStateOf("")
    }

    var confirmPassword by remember {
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
                vertical = 16.dp
            )
    ) {

        // Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            OutlinedButton(
                onClick = {
                    authViewModel.clearMessage()
                    onLoginClick()
                },
                modifier = Modifier.size(48.dp),
                shape = CircleShape,
                enabled = !state.isLoading,
                border = BorderStroke(1.dp, PawBorder),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = PawSurface,
                    contentColor = PawTextPrimary
                ),
                contentPadding = PaddingValues(0.dp)
            ) {
                Text(
                    text = "←",
                    style = MaterialTheme.typography.headlineMedium
                )
            }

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

        Spacer(modifier = Modifier.height(16.dp))

        Text(
            text = "Buat Akun Baru",
            style = MaterialTheme.typography.headlineMedium,
            color = PawTextPrimary
        )

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text = "Bergabunglah bersama komunitas peduli hewan untuk mengadopsi dan membantu hewan terlantar.",
            style = MaterialTheme.typography.bodyMedium,
            color = PawTextSecondary
        )

        Spacer(modifier = Modifier.height(48.dp))

        // Formulir pendaftaran
        PawCard {

            PawTextField(
                value = fullName,
                onValueChange = {
                    fullName = it
                    authViewModel.clearMessage()
                },
                label = "Nama Lengkap",
                placeholder = "Masukkan nama lengkap",
                enabled = !state.isLoading
            )

            PawTextField(
                value = email,
                onValueChange = {
                    email = it
                    authViewModel.clearMessage()
                },
                label = "Email",
                placeholder = "nama@email.com",
                keyboardType = KeyboardType.Email,
                enabled = !state.isLoading
            )

            PawTextField(
                value = phone,
                onValueChange = {
                    phone = it
                    authViewModel.clearMessage()
                },
                label = "Nomor Telepon",
                placeholder = "0812-3456-7890",
                keyboardType = KeyboardType.Phone,
                enabled = !state.isLoading
            )

            PawTextField(
                value = password,
                onValueChange = {
                    password = it
                    authViewModel.clearMessage()
                },
                label = "Kata Sandi",
                placeholder = "Minimal 8 karakter",
                isPassword = true,
                enabled = !state.isLoading
            )

            PawTextField(
                value = confirmPassword,
                onValueChange = {
                    confirmPassword = it
                    authViewModel.clearMessage()
                },
                label = "Konfirmasi Kata Sandi",
                placeholder = "Ulangi kata sandi",
                isPassword = true,
                enabled = !state.isLoading,
                isError = confirmPassword.isNotEmpty() &&
                        password != confirmPassword,
                errorMessage = "Kata sandi tidak sesuai"
            )

            // Pesan error
            state.error?.let {
                PawErrorMessage(message = it)
            }

            // Pesan berhasil
            state.message?.let {
                PawSuccessMessage(message = it)
            }

            Spacer(modifier = Modifier.height(4.dp))

            PawButton(
                text = "Daftar Akun",
                onClick = {
                    authViewModel.register(
                        fullName = fullName,
                        email = email,
                        phone = phone,
                        password = password,
                        confirmPassword = confirmPassword
                    )
                },
                isLoading = state.isLoading,
                enabled = !state.isLoading
            )
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Kembali ke Login
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Sudah memiliki akun?",
                style = MaterialTheme.typography.bodyMedium,
                color = PawTextSecondary
            )

            TextButton(
                onClick = {
                    authViewModel.clearMessage()
                    onLoginClick()
                },
                enabled = !state.isLoading
            ) {
                Text(
                    text = "Masuk",
                    style = MaterialTheme.typography.labelLarge,
                    color = PawPrimary
                )
            }
        }
    }
}