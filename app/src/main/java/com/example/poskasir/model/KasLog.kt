package com.example.poskasir.model

import kotlinx.serialization.EncodeDefault
import kotlinx.serialization.ExperimentalSerializationApi
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

@Serializable
data class KasLog(
    val id: String,

    @SerialName("kas_id")
    val kasId: String,

    @SerialName("nama_kas")
    val namaKas: String = "",

    val perubahan: Double,

    @SerialName("saldo_akhir")
    val saldoAkhir: Double,

    val keterangan: String? = null,
    val sumber: String,

    @SerialName("created_at")
    val createdAt: String? = null
)

@OptIn(ExperimentalSerializationApi::class)
@Serializable
data class KasLogInsert(
    @SerialName("kas_id")
    val kasId: String,

    val perubahan: Double,

    @SerialName("saldo_akhir")
    val saldoAkhir: Double,

    val keterangan: String? = null,

    /*
     * @EncodeDefault memaksa field ini selalu disertakan
     * dalam JSON meskipun nilainya sama dengan default.
     * Tanpa ini, Kotlin tidak akan mengirim field "sumber"
     * ke Supabase jika nilainya "manual" (nilai default),
     * menyebabkan error NOT NULL constraint.
     */
    @EncodeDefault
    val sumber: String = "manual"
)