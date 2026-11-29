package com.example.pawmate.data.repository

import com.example.pawmate.data.remote.SupabaseClient
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.storage.storage
import io.ktor.http.ContentType
import java.util.UUID
import kotlin.time.Duration.Companion.minutes

class StorageRepository {

    private val client = SupabaseClient.client

    companion object {
        const val ANIMAL_IMAGES = "animal-images"
        const val REPORT_IMAGES = "report-images"
        const val AVATARS = "avatars"

        const val MAX_FILE_SIZE = 5 * 1024 * 1024
    }

    private fun getUserId(): String {
        return client.auth.currentUserOrNull()?.id
            ?: error("Pengguna belum login")
    }

    private fun validateBucket(bucket: String) {
        require(
            bucket in listOf(
                ANIMAL_IMAGES,
                REPORT_IMAGES,
                AVATARS
            )
        ) {
            "Bucket tidak valid"
        }
    }

    // Upload gambar ke Cloud Storage
    suspend fun uploadImage(
        bucket: String,
        imageBytes: ByteArray,
        mimeType: String = "image/jpeg"
    ): String {
        validateBucket(bucket)

        require(imageBytes.isNotEmpty()) {
            "File gambar kosong"
        }

        require(imageBytes.size <= MAX_FILE_SIZE) {
            "Ukuran gambar maksimal 5 MB"
        }

        val extension = when (mimeType) {
            "image/jpeg" -> "jpg"
            "image/png" -> "png"
            "image/webp" -> "webp"
            else -> error("Format gambar tidak didukung")
        }

        val userId = getUserId()
        val fileName = "${UUID.randomUUID()}.$extension"
        val path = "$userId/$fileName"

        client.storage.from(bucket).upload(
            path,
            imageBytes
        ) {
            upsert = false
            contentType = ContentType.parse(mimeType)
        }

        return path
    }

    // Mendapatkan URL untuk menampilkan gambar
    suspend fun getImageUrl(
        bucket: String,
        path: String
    ): String {
        validateBucket(bucket)

        return client.storage.from(bucket)
            .createSignedUrl(
                path = path,
                expiresIn = 15.minutes
            )
    }

    // Menghapus gambar yang tidak digunakan
    suspend fun deleteImage(
        bucket: String,
        path: String
    ) {
        validateBucket(bucket)

        val userId = getUserId()

        require(path.startsWith("$userId/")) {
            "Tidak dapat menghapus foto pengguna lain"
        }

        client.storage.from(bucket).delete(path)
    }
}