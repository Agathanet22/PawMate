package com.example.pawmate.data.repository

import com.example.pawmate.data.model.AdoptionRequest
import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class AdoptionRepository {

    private val client = SupabaseClient.client
    private val animalRepository = AnimalRepository()

    private fun getUserId(): String {
        return client.auth.currentUserOrNull()?.id
            ?: error("Pengguna belum login")
    }

    // Menampilkan riwayat adopsi milik Adopter
    suspend fun getMyRequests(): List<AdoptionRequest> {
        return client.from("adoption_requests")
            .select {
                filter {
                    eq("adopter_id", getUserId())
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<AdoptionRequest>()
    }

    // Menampilkan pengajuan untuk hewan milik Relawan
    suspend fun getIncomingRequests(): List<AdoptionRequest> {
        val animalIds = animalRepository
            .getMyAnimals()
            .map { it.id }

        if (animalIds.isEmpty()) {
            return emptyList()
        }

        return client.from("adoption_requests")
            .select {
                filter {
                    isIn("animal_id", animalIds)
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<AdoptionRequest>()
    }

    // Menampilkan detail pengajuan
    suspend fun getRequestById(
        requestId: String
    ): AdoptionRequest {
        return client.from("adoption_requests")
            .select {
                filter {
                    eq("id", requestId)
                }
            }
            .decodeSingle<AdoptionRequest>()
    }

    // Mengirim pengajuan adopsi
    suspend fun submitAdoption(
        animalId: String,
        reason: String,
        experience: String
    ) {
        require(reason.trim().length >= 20) {
            "Alasan adopsi minimal 20 karakter"
        }

        require(experience.isNotBlank()) {
            "Pengalaman wajib diisi"
        }

        client.postgrest.rpc(
            "submit_adoption",
            buildJsonObject {
                put("p_animal_id", animalId)
                put("p_reason", reason.trim())
                put("p_experience", experience.trim())
            }
        )
    }

    // Menyetujui pengajuan
    suspend fun approveAdoption(
        requestId: String
    ) {
        client.postgrest.rpc(
            "approve_adoption",
            buildJsonObject {
                put("p_request_id", requestId)
            }
        )
    }

    // Menolak pengajuan
    suspend fun rejectAdoption(
        requestId: String,
        rejectionReason: String
    ) {
        require(rejectionReason.isNotBlank()) {
            "Alasan penolakan wajib diisi"
        }

        client.postgrest.rpc(
            "reject_adoption",
            buildJsonObject {
                put("p_request_id", requestId)
                put(
                    "p_rejection_reason",
                    rejectionReason.trim()
                )
            }
        )
    }

    // Membatalkan pengajuan
    suspend fun cancelAdoption(
        requestId: String
    ) {
        client.postgrest.rpc(
            "cancel_adoption",
            buildJsonObject {
                put("p_request_id", requestId)
            }
        )
    }
}