package com.example.pawmate.data.repository

import com.example.pawmate.data.model.Profile
import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ProfileRepository {

    private val client = SupabaseClient.client

    private fun getUserId(): String {
        return client.auth.currentUserOrNull()?.id
            ?: error("Pengguna belum login")
    }

    // Mengambil profil pengguna
    suspend fun getProfile(): Profile {
        val userId = getUserId()

        return client.from("profiles")
            .select {
                filter {
                    eq("id", userId)
                }
            }
            .decodeSingle<Profile>()
    }

    // Mengedit nama dan nomor telepon
    suspend fun updateProfile(
        fullName: String,
        phone: String
    ) {
        val userId = getUserId()

        require(fullName.isNotBlank()) {
            "Nama lengkap wajib diisi"
        }

        client.from("profiles")
            .update({
                set("full_name", fullName.trim())
                set("phone", phone.trim())
            }) {
                filter {
                    eq("id", userId)
                }
            }
    }

    // Memperbarui lokasi foto profil
    suspend fun updateAvatar(
        avatarPath: String
    ) {
        val userId = getUserId()

        require(avatarPath.startsWith("$userId/")) {
            "Lokasi foto profil tidak valid"
        }

        client.from("profiles")
            .update({
                set("avatar_path", avatarPath)
            }) {
                filter {
                    eq("id", userId)
                }
            }
    }

    // Beralih mode Adopter atau Relawan
    suspend fun switchRole(
        targetRole: String
    ): Profile {
        require(
            targetRole == "adopter" ||
                    targetRole == "volunteer"
        ) {
            "Role tidak valid"
        }

        client.postgrest.rpc(
            "switch_role",
            buildJsonObject {
                put("p_role", targetRole)
            }
        )

        return getProfile()
    }
}