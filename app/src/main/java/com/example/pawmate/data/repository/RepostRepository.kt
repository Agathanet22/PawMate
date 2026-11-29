package com.example.pawmate.data.repository

import com.example.pawmate.data.model.StrayReport
import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put

class ReportRepository {

    private val client = SupabaseClient.client

    private fun getUserId(): String {
        return client.auth.currentUserOrNull()?.id
            ?: error("Pengguna belum login")
    }

    // Menampilkan laporan milik pengguna
    suspend fun getMyReports(): List<StrayReport> {
        return client.from("stray_reports")
            .select {
                filter {
                    eq("reporter_id", getUserId())
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<StrayReport>()
    }

    // Menampilkan laporan yang belum ditangani
    suspend fun getIncomingReports(): List<StrayReport> {
        return client.from("stray_reports")
            .select {
                filter {
                    eq("status", "submitted")
                }
                order("created_at", Order.DESCENDING)
            }
            .decodeList<StrayReport>()
    }

    // Menampilkan laporan yang telah ditangani relawan
    suspend fun getHandledReports(): List<StrayReport> {
        return client.from("stray_reports")
            .select {
                filter {
                    eq("handler_id", getUserId())
                    eq("status", "handled")
                }
                order("updated_at", Order.DESCENDING)
            }
            .decodeList<StrayReport>()
    }

    // Menampilkan detail laporan
    suspend fun getReportById(
        reportId: String
    ): StrayReport {
        return client.from("stray_reports")
            .select {
                filter {
                    eq("id", reportId)
                }
            }
            .decodeSingle<StrayReport>()
    }

    // Mengirim laporan hewan terlantar
    suspend fun submitReport(
        species: String,
        description: String,
        location: String,
        photoPath: String? = null
    ) {
        require(species in listOf("dog", "cat", "other")) {
            "Jenis hewan tidak valid"
        }

        require(description.isNotBlank()) {
            "Deskripsi wajib diisi"
        }

        require(location.isNotBlank()) {
            "Lokasi wajib diisi"
        }

        client.postgrest.rpc(
            "submit_stray_report",
            buildJsonObject {
                put("p_species", species)
                put("p_description", description.trim())
                put("p_location", location.trim())
                put("p_photo_path", photoPath)
            }
        )
    }

    // Menandai laporan sudah ditangani
    suspend fun handleReport(
        reportId: String
    ) {
        client.postgrest.rpc(
            "handle_stray_report",
            buildJsonObject {
                put("p_report_id", reportId)
            }
        )
    }
}