package com.example.poskasir.data

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Data class ini merepresentasikan satu baris dari tabel public.profiles.
 * Anotasi @Serializable diperlukan agar Supabase bisa mengonversi
 * JSON response menjadi object Kotlin secara otomatis.
 *
 * @SerialName("nama_kolom") digunakan jika nama field Kotlin
 * berbeda dengan nama kolom di database.
 */
@Serializable
data class Profile(
    val id: String,
    val nama: String,
    val email: String,
    val role: String,           // "admin" atau "cashier"

    @SerialName("is_active")
    val isActive: Boolean = true,

    @SerialName("created_at")
    val createdAt: String? = null,

    @SerialName("updated_at")
    val updatedAt: String? = null
)
