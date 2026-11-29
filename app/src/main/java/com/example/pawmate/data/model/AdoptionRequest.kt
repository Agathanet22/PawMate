package com.example.pawmate.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class AdoptionRequest(
    val id: String,

    @SerialName("adopter_id")
    val adopterId: String,

    @SerialName("animal_id")
    val animalId: String,

    val reason: String,

    val experience: String,

    val status: String = "pending",

    @SerialName("rejection_reason")
    val rejectionReason: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)