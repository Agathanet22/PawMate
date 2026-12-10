package com.example.pawmate.report

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AnimalReport(
    val id: String,
    @SerialName("user_id") val userId: String,
    @SerialName("animal_type") val animalType: String,
    val description: String,
    val location: String,
    val status: String = ReportStatus.SENT,
    @SerialName("image_url") val imageUrl: String? = null,
    @SerialName("created_at") val createdAt: String? = null
)

@Serializable
data class AnimalReportInsert(
    @SerialName("user_id") val userId: String,
    @SerialName("animal_type") val animalType: String,
    val description: String,
    val location: String,
    val status: String = ReportStatus.SENT,
    @SerialName("image_url") val imageUrl: String? = null
)

object ReportStatus {
    const val SENT = "terkirim"
    const val HANDLED = "ditangani"

    fun label(status: String) = when (status) {
        SENT -> "Terkirim"
        HANDLED -> "Ditangani"
        else -> status.replaceFirstChar { it.uppercase() }
    }
}