package com.example.poskasir.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class Kas(
    val id: String,
    val nama: String,
    val saldo: Double,

    @SerialName("is_active")
    val isActive: Boolean = true,

    @SerialName("created_at")
    val createdAt: String? = null
)

@Serializable
data class KasInsert(
    val nama: String,
    val saldo: Double,

    @SerialName("is_active")
    val isActive: Boolean = true
)

// Pastikan @SerialName is_active ada di sini
@Serializable
data class KasUpdate(
    val nama: String,

    @SerialName("is_active")
    val isActive: Boolean
)

@Serializable
data class KasSaldoUpdate(
    val saldo: Double
)