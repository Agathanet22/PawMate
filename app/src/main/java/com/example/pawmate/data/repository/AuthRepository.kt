package com.example.pawmate.data.repository

import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AuthRepository {

    private val client = SupabaseClient.client

    // Login pengguna
    suspend fun login(
        email: String,
        password: String
    ) {
        client.auth.signInWith(Email) {
            this.email = email.trim()
            this.password = password
        }
    }

    // Registrasi pengguna baru
    suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String
    ) {
        client.auth.signUpWith(Email) {
            this.email = email.trim()
            this.password = password

            data = buildJsonObject {
                put("full_name", fullName.trim())
                put("phone", phone.trim())
            }
        }
    }

    // Logout pengguna
    suspend fun logout() {
        client.auth.signOut()
    }

    // Mengambil ID pengguna yang login
    fun getCurrentUserId(): String? {
        return client.auth.currentUserOrNull()?.id
    }

    // Mengambil email pengguna
    fun getCurrentUserEmail(): String? {
        return client.auth.currentUserOrNull()?.email
    }

    // Memeriksa sesi pengguna
    fun isLoggedIn(): Boolean {
        return client.auth.currentSessionOrNull() != null
    }
}