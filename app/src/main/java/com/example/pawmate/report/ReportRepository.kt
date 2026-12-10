package com.example.pawmate.report

import io.github.jan.supabase.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.query.Order
import io.github.jan.supabase.storage.storage
import java.util.UUID

class ReportRepository(private val supabase: SupabaseClient) {

    private val table = "animal_reports"
    private val bucketName = "report-photos"

    fun currentUserId(): String? = supabase.auth.currentUserOrNull()?.id

    // CREATE (foto opsional)
    suspend fun createReport(
        animalType: String,
        description: String,
        location: String,
        photoBytes: ByteArray?
    ): Result<Unit> = runCatching {
        val uid = currentUserId() ?: error("Kamu harus login dulu")
        val imageUrl = photoBytes?.let { uploadPhoto(uid, it) }
        supabase.from(table).insert(
            AnimalReportInsert(
                userId = uid,
                animalType = animalType,
                description = description,
                location = location,
                imageUrl = imageUrl
            )
        )
        Unit
    }

    private suspend fun uploadPhoto(uid: String, bytes: ByteArray): String {
        val ext = if (bytes[0] == 0x89.toByte()) "png" else "jpg"
        val path = "$uid/${UUID.randomUUID()}.$ext"
        val bucket = supabase.storage.from(bucketName)
        bucket.upload(path, bytes)
        return bucket.publicUrl(path)
    }

    // READ: laporan milik user yang login
    suspend fun getMyReports(): Result<List<AnimalReport>> = runCatching {
        val uid = currentUserId() ?: error("Kamu harus login dulu")
        supabase.from(table).select {
            filter { eq("user_id", uid) }
            order("created_at", Order.DESCENDING)
        }.decodeList<AnimalReport>()
    }

    // READ: detail
    suspend fun getReportById(id: String): Result<AnimalReport> = runCatching {
        supabase.from(table).select {
            filter { eq("id", id) }
        }.decodeSingle<AnimalReport>()
    }

    // UPDATE status
    suspend fun updateStatus(id: String, status: String): Result<Unit> = runCatching {
        supabase.from(table).update({ set("status", status) }) {
            filter { eq("id", id) }
        }
        Unit
    }

    // DELETE
    suspend fun deleteReport(id: String): Result<Unit> = runCatching {
        supabase.from(table).delete {
            filter { eq("id", id) }
        }
        Unit
    }
}