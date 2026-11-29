package com.example.pawmate.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class StrayReport(
    val id: String,

    @SerialName("reporter_id")
    val reporterId: String,

    @SerialName("handler_id")
    val handlerId: String? = null,

    val species: String,

    val description: String,

    val location: String,

    @SerialName("photo_path")
    val photoPath: String? = null,

    val status: String = "submitted",

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)