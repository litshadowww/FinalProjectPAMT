package com.example.poskasir.navigation

/*
 * Sealed class untuk mendefinisikan semua route navigasi.
 *
 * Keuntungan dibanding string manual:
 * - Tidak bisa salah ketik (compile-time safety)
 * - Satu sumber kebenaran untuk semua route
 * - Mudah di-refactor
 *
 * Contoh penggunaan:
 *   navController.navigate(Screen.Dashboard.route)   ✅
 *   navController.navigate("dashbord")               ❌ typo tidak terdeteksi
 */
sealed class Screen(val route: String) {

    /*
     * Halaman login — entry point jika belum login.
     */
    object Login : Screen("login")

    /*
     * Halaman register — dari Login → Register.
     */
    object Register : Screen("register")

    /*
     * Halaman dashboard — setelah login berhasil.
     * Ini adalah halaman utama aplikasi POS.
     */
    object Dashboard : Screen("dashboard")

    /*
     * Halaman splash/loading — ditampilkan saat session dicek.
     */
    object Splash : Screen("splash")
    object PelangganList   : Screen("pelanggan_list")
    object PelangganDetail : Screen("pelanggan_detail")
    object PelangganTambah : Screen("pelanggan_tambah")
    object PelangganEdit   : Screen("pelanggan_edit")
    object PelangganLog    : Screen("pelanggan_log")

    object KasList      : Screen("kas_list")
    object KasDetail    : Screen("kas_detail")
    object KasBuat      : Screen("kas_buat")
    object KasEdit      : Screen("kas_edit")
    object KasTambah    : Screen("kas_tambah")   // transaksi tambah saldo
    object KasKurang    : Screen("kas_kurang")   // transaksi kurang saldo
    object KasLog       : Screen("kas_log")
}
