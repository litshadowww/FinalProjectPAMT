package com.example.poskasir.model

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

/*
 * Model untuk data dari RPC get_all_pelanggan_log().
 * Field aksi bertipe JSONB — direpresentasikan sebagai
 * Map<String, Any?> agar bisa dibaca fleksibel.
 *
 * Karena JSONB bisa berisi struktur berbeda-beda
 * (daftar, ubah_profil, ubah_status), kita simpan
 * sebagai Map dan baca key-nya manual.
 */
@Serializable
data class PelangganLog(
    val id: String,

    @SerialName("pelanggan_id")
    val pelangganId: String,

    @SerialName("nama_pelanggan")
    val namaPelanggan: String,

    /*
     * aksi disimpan sebagai Map<String, String?>
     * karena semua value di JSONB kita adalah string.
     * Key yang ada: "tipe", "keterangan", "data_lama", "data_baru"
     * data_lama dan data_baru sendiri adalah object JSON
     * yang kita representasikan sebagai string JSON.
     */
    val aksi: Map<String, kotlinx.serialization.json.JsonElement>,

    @SerialName("created_at")
    val createdAt: String? = null
) {
    /*
     * Helper untuk ambil nilai dari JSONB aksi
     * tanpa perlu parsing manual setiap kali.
     */
    fun getTipe(): String =
        aksi["tipe"]?.toString()?.trim('"') ?: "-"

    fun getKeterangan(): String =
        aksi["keterangan"]?.toString()?.trim('"') ?: "-"

    fun getLabelTipe(): String = when (getTipe()) {
        "daftar"       -> "Pendaftaran"
        "ubah_profil"  -> "Ubah Profil"
        "ubah_status"  -> "Ubah Status"
        else           -> getTipe()
    }
}