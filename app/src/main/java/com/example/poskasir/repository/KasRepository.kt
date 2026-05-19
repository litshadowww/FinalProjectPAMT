package com.example.poskasir.repository

import com.example.poskasir.data.SupabaseClientProvider
import com.example.poskasir.model.Kas
import com.example.poskasir.model.KasInsert
import com.example.poskasir.model.KasLog
import com.example.poskasir.model.KasLogInsert
import com.example.poskasir.model.KasSaldoUpdate
import com.example.poskasir.model.KasUpdate
import io.github.jan.supabase.postgrest.from
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Order

class KasRepository {

    private val supabase = SupabaseClientProvider.client

    // ── READ ──────────────────────────────────────────────────────────────

    suspend fun getKas(): List<Kas> {
        return supabase
            .from("kas")
            .select {
                order("nama", Order.ASCENDING)
            }
            .decodeList<Kas>()
    }

    /*
     * Ambil semua log dari semua kas via RPC.
     * RPC ini join kas_log dengan kas sehingga nama_kas ikut tampil.
     */
    suspend fun getAllKasLog(): List<KasLog> {
        return supabase
            .postgrest
            .rpc("get_all_kas_log")
            .decodeList<KasLog>()
    }

    // ── CREATE ────────────────────────────────────────────────────────────

    suspend fun buatKas(nama: String, saldoAwal: Double): Kas {
        // 1. Insert kas baru
        val kas = supabase
            .from("kas")
            .insert(KasInsert(nama = nama, saldo = saldoAwal)) {
                select()
            }
            .decodeSingle<Kas>()

        // 2. Insert log saldo awal manual
        insertKasLog(
            kasId      = kas.id,
            perubahan  = saldoAwal,
            saldoAkhir = saldoAwal,
            keterangan = "Saldo awal kas",
            sumber     = "manual"
        )

        return kas
    }

    // ── UPDATE ────────────────────────────────────────────────────────────

    /*
     * Update nama dan status aktif kas.
     * Menggunakan eq filter yang benar.
     */
    suspend fun updateKas(kasId: String, nama: String, isActive: Boolean) {
        supabase
            .from("kas")
            .update(KasUpdate(nama = nama, isActive = isActive)) {
                filter {
                    eq("id", kasId)
                }
            }
    }

    /*
     * Transaksi manual tambah atau kurang saldo.
     *
     * Alur yang diperbaiki:
     * 1. Ambil kas terkini untuk dapat saldo sekarang
     * 2. Validasi saldo tidak akan minus
     * 3. Hitung saldo baru
     * 4. Update saldo di tabel kas (tanpa trigger — trigger sudah dimatikan)
     * 5. Insert kas_log manual dengan keterangan dari user
     */
    suspend fun transaksiManual(
        kasId: String,
        jumlah: Double,
        keterangan: String
    ) {
        // 1. Ambil data kas terkini
        val kas = supabase
            .from("kas")
            .select {
                filter { eq("id", kasId) }
                limit(1)
            }
            .decodeSingle<Kas>()

        // 2. Validasi saldo
        val saldoBaru = kas.saldo + jumlah
        if (saldoBaru < 0) {
            throw Exception(
                "Saldo tidak cukup. " +
                        "Saldo saat ini: Rp ${kas.saldo.toLong()}, " +
                        "pengurangan: Rp ${(-jumlah).toLong()}"
            )
        }

        // 3. Update saldo kas
        supabase
            .from("kas")
            .update(KasSaldoUpdate(saldo = saldoBaru)) {
                filter { eq("id", kasId) }
            }

        // 4. Insert log manual dengan keterangan dari user
        insertKasLog(
            kasId      = kasId,
            perubahan  = jumlah,
            saldoAkhir = saldoBaru,
            keterangan = keterangan,
            sumber     = "manual"
        )
    }

    // ── HELPER ────────────────────────────────────────────────────────────

    private suspend fun insertKasLog(
        kasId: String,
        perubahan: Double,
        saldoAkhir: Double,
        keterangan: String,
        sumber: String
    ) {
        supabase
            .from("kas_log")
            .insert(
                KasLogInsert(
                    kasId      = kasId,
                    perubahan  = perubahan,
                    saldoAkhir = saldoAkhir,
                    keterangan = keterangan,
                    sumber     = sumber
                )
            )
    }
}