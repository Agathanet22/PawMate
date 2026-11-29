package com.example.pawmate.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Animal(
    val id: String,

    @SerialName("volunteer_id")
    val volunteerId: String,

    val name: String,

    val species: String,

    val breed: String? = null,

    @SerialName("age_months")
    val ageMonths: Int,

    val gender: String,

    val location: String,

    val description: String,

    @SerialName("photo_path")
    val photoPath: String,

    val status: String = "available",

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)