package com.example.poskasir.viewmodel

// ── AuthUiState ──────────────────────────────────────────────────────────
/*
 * Merepresentasikan kondisi UI saat proses login / register berlangsung.
 *
 * Menggunakan sealed class agar hanya satu state yang aktif sekaligus,
 * menghindari kondisi aneh seperti isLoading=true dan isError=true bersamaan.
 */
sealed class AuthUiState {

    /*
     * Kondisi awal — belum ada proses yang berjalan.
     * Ditampilkan saat form login/register pertama kali dibuka.
     */
    object Idle : AuthUiState()

    /*
     * Proses sedang berjalan (network request ke Supabase).
     * UI harus menampilkan loading indicator dan menonaktifkan tombol.
     */
    object Loading : AuthUiState()

    /*
     * Proses berhasil.
     * Navigation harus dipicu untuk pindah ke Dashboard.
     */
    object Success : AuthUiState()

    /*
     * Proses gagal — berisi pesan error untuk ditampilkan ke user.
     * Contoh: "Invalid login credentials", "User already registered"
     */
    data class Error(val message: String) : AuthUiState()
}

// ── AuthCheckState ───────────────────────────────────────────────────────
/*
 * Merepresentasikan kondisi saat app pertama kali dibuka dan mengecek
 * apakah user masih punya session yang valid.
 *
 * Digunakan di AppNavigation untuk menentukan startDestination:
 * - Checking       → tampilkan splash/loading
 * - Authenticated  → langsung ke Dashboard
 * - NotAuthenticated → ke halaman Login
 */
sealed class AuthCheckState {

    /*
     * Session sedang dicek — Supabase belum selesai inisialisasi.
     * Tampilkan loading screen agar user tidak melihat flicker.
     */
    object Checking : AuthCheckState()

    /*
     * User punya session valid → arahkan ke Dashboard.
     */
    object Authenticated : AuthCheckState()

    /*
     * Tidak ada session → arahkan ke Login.
     */
    object NotAuthenticated : AuthCheckState()
}
