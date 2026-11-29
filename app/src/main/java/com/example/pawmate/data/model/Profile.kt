package com.example.pawmate.data.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Profile(
    val id: String,

    @SerialName("full_name")
    val fullName: String = "",

    val phone: String? = null,

    val role: String = "adopter",

    @SerialName("active_role")
    val activeRole: String = "adopter",

    @SerialName("avatar_path")
    val avatarPath: String? = null,

    @SerialName("created_at")
    val createdAt: String? = null
)