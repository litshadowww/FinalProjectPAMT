package com.example.poskasir.repository

import com.example.poskasir.data.SupabaseClientProvider
import com.example.poskasir.model.Pelanggan
import com.example.poskasir.model.PelangganInsert
import com.example.poskasir.model.PelangganLog
import com.example.poskasir.model.PelangganUpdate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

class PelangganRepository {

    private val supabase = SupabaseClientProvider.client

    // ── READ ──────────────────────────────────────────────────────────────

    suspend fun getPelanggan(): List<Pelanggan> {
        return supabase
            .from("pelanggan")
            .select {
                order("nama", Order.ASCENDING)
            }
            .decodeList<Pelanggan>()
    }

    /*
     * Ambil semua log pelanggan via RPC.
     * Sudah include nama_pelanggan dari join.
     * Trigger trg_log_pelanggan otomatis mengisi
     * tabel ini saat INSERT atau UPDATE pelanggan.
     */
    suspend fun getAllPelangganLog(): List<PelangganLog> {
        return supabase
            .postgrest
            .rpc("get_all_pelanggan_log")
            .decodeList<PelangganLog>()
    }

    // ── CREATE ────────────────────────────────────────────────────────────

    /*
     * Tambah pelanggan baru.
     * Trigger trg_log_pelanggan otomatis mencatat
     * log dengan tipe "daftar" ke pelanggan_log.
     */
    suspend fun tambahPelanggan(
        nama: String,
        noTelp: String?,
        isActive: Boolean
    ) {
        supabase
            .from("pelanggan")
            .insert(
                PelangganInsert(
                    nama     = nama,
                    noTelp   = noTelp.takeIf { !it.isNullOrBlank() },
                    isActive = isActive
                )
            )
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    /*
     * Update data pelanggan.
     * Trigger trg_log_pelanggan otomatis mencatat
     * perubahan ke pelanggan_log dengan data_lama dan data_baru.
     */
    suspend fun updatePelanggan(
        pelangganId: String,
        nama: String,
        noTelp: String?,
        isActive: Boolean
    ) {
        supabase
            .from("pelanggan")
            .update(
                PelangganUpdate(
                    nama     = nama,
                    noTelp   = noTelp.takeIf { !it.isNullOrBlank() },
                    isActive = isActive
                )
            ) {
                filter {
                    eq("id", pelangganId)
                }
            }
    }
}