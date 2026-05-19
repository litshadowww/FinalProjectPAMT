package com.example.poskasir.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Pelanggan(
    val id: String,
    val nama: String,

    @SerialName("no_telp")
    val noTelp: String? = null,

    @SerialName("is_active")
    val isActive: Boolean = true,

    @SerialName("created_at")
    val createdAt: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class PelangganInsert(
    val nama: String,

    @SerialName("no_telp")
    val noTelp: String? = null,

    @EncodeDefault
    @SerialName("is_active")
    val isActive: Boolean = true
)

@Serializable
data class PelangganUpdate(
    val nama: String,

    @SerialName("no_telp")
    val noTelp: String? = null,

    @SerialName("is_active")
    val isActive: Boolean
)