package com.example.pawmate.data.repository

import com.example.pawmate.data.model.Animal
import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AnimalRepository {

    private val client = SupabaseClient.client

    private fun getUserId(): String {
        return client.auth.currentUserOrNull()?.id
            ?: error("Pengguna belum login")
    }

    // Menampilkan katalog hewan yang tersedia
    suspend fun getAvailableAnimals(): List<Animal> {
        return client.from("animals")
            .select {
                filter {
                    eq("status", "available")
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Animal>()
    }

    // Menampilkan detail hewan
    suspend fun getAnimalById(
        animalId: String
    ): Animal {
        return client.from("animals")
            .select {
                filter {
                    eq("id", animalId)
                }
            }
            .decodeSingle<Animal>()
    }

    // Menampilkan hewan milik relawan
    suspend fun getMyAnimals(): List<Animal> {
        return client.from("animals")
            .select {
                filter {
                    eq("volunteer_id", getUserId())
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<Animal>()
    }

    // Menambahkan hewan baru
    suspend fun addAnimal(
        name: String,
        species: String,
        breed: String?,
        ageMonths: Int,
        gender: String,
        location: String,
        description: String,
        photoPath: String
    ): Animal {
        val userId = getUserId()

        require(photoPath.startsWith("$userId/")) {
            "Lokasi foto tidak valid"
        }

        return client.from("animals")
            .insert(
                buildJsonObject {
                    put("volunteer_id", userId)
                    put("name", name.trim())
                    put("species", species)
                    put("breed", breed)
                    put("age_months", ageMonths)
                    put("gender", gender)
                    put("location", location.trim())
                    put("description", description.trim())
                    put("photo_path", photoPath)
                }
            ) {
                select()
            }
            .decodeSingle<Animal>()
    }

    // Mengedit data hewan
    suspend fun updateAnimal(
        animalId: String,
        name: String,
        species: String,
        breed: String?,
        ageMonths: Int,
        gender: String,
        location: String,
        description: String,
        photoPath: String
    ): Animal {
        val userId = getUserId()

        require(photoPath.startsWith("$userId/")) {
            "Lokasi foto tidak valid"
        }

        return client.from("animals")
            .update(
                buildJsonObject {
                    put("name", name.trim())
                    put("species", species)
                    put("breed", breed)
                    put("age_months", ageMonths)
                    put("gender", gender)
                    put("location", location.trim())
                    put("description", description.trim())
                    put("photo_path", photoPath)
                }
            ) {
                filter {
                    eq("id", animalId)
                    eq("volunteer_id", userId)
                }
                select()
            }
            .decodeSingle<Animal>()
    }

    // Menghapus hewan milik relawan
    suspend fun deleteAnimal(
        animalId: String
    ) {
        val deleted = client.from("animals")
            .delete {
                filter {
                    eq("id", animalId)
                    eq("volunteer_id", getUserId())
                    eq("status", "available")
                }
                select()
            }
            .decodeList<Animal>()

        check(deleted.isNotEmpty()) {
            "Hewan tidak dapat dihapus"
        }
    }
}