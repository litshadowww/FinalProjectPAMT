package com.example.poskasir.repository

import com.example.poskasir.data.Profile
import com.example.poskasir.data.SupabaseClientProvider
import io.github.jan.supabase.auth.auth
import io.github.jan.supabase.auth.providers.builtin.Email
import io.github.jan.supabase.auth.status.SessionStatus
import io.github.jan.supabase.postgrest.postgrest
import io.github.jan.supabase.postgrest.query.Columns
import kotlinx.coroutines.flow.Flow

class AuthRepository {

    private val supabase = SupabaseClientProvider.client

    /*
     * Flow yang memancarkan status session secara real-time.
     * Digunakan oleh ViewModel untuk memantau perubahan login/logout
     * tanpa perlu polling manual.
     */
    val sessionStatus: Flow<SessionStatus> = supabase.auth.sessionStatus

    // ── REGISTER ────────────────────────────────────────────────────────

    /*
     * Mendaftarkan user baru ke Supabase Auth.
     *
     * Parameter data (full_name, role) akan masuk ke user_metadata
     * dan diambil oleh trigger handle_new_user() untuk mengisi
     * tabel public.profiles secara otomatis.
     *
     * Jika trigger belum dipasang, gunakan insertProfileManually()
     * setelah register berhasil.
     */
    suspend fun register(email: String, password: String, nama: String, role: String) {
        supabase.auth.signUpWith(Email) {
            this.email    = email
            this.password = password
            data = buildJsonObject {
                put("full_name", nama)
                put("role", role)
            }
        }
    }

    // ── LOGIN ────────────────────────────────────────────────────────────

    /*
     * Login menggunakan email dan password.
     * Supabase akan menyimpan session ke SharedPreferences secara otomatis.
     */
    suspend fun login(email: String, password: String) {
        supabase.auth.signInWith(Email) {
            this.email    = email
            this.password = password
        }
    }

    // ── LOGOUT ───────────────────────────────────────────────────────────

    /*
     * Logout dan hapus session lokal.
     */
    suspend fun logout() {
        supabase.auth.signOut()
    }

    // ── SESSION ──────────────────────────────────────────────────────────

    /*
     * Cek apakah user masih login.
     * awaitInitialization() memastikan Supabase selesai memuat session
     * dari storage lokal sebelum kita cek.
     */
    suspend fun isLoggedIn(): Boolean {
        return try {
            supabase.auth.awaitInitialization()
            supabase.auth.currentSessionOrNull() != null
        } catch (e: Exception) {
            false
        }
    }

    /*
     * Menunggu inisialisasi Auth selesai.
     * Dipanggil saat app pertama kali dibuka.
     */
    suspend fun awaitAuthInitialization() {
        supabase.auth.awaitInitialization()
    }

    /*
     * Mengambil UUID user yang sedang login.
     * Digunakan untuk mengambil profil dari tabel profiles.
     */
    fun getCurrentUserId(): String? {
        return supabase.auth.currentUserOrNull()?.id
    }

    // ── PROFILE ──────────────────────────────────────────────────────────

    /*
     * Mengambil profil user yang sedang login dari tabel public.profiles.
     * RLS memastikan user hanya bisa membaca profilnya sendiri.
     */
    suspend fun getCurrentProfile(): Profile? {
        val userId = getCurrentUserId() ?: return null
        return try {
            supabase.postgrest["profiles"]
                .select(Columns.ALL) {
                    filter {
                        eq("id", userId)
                    }
                }
                .decodeSingleOrNull<Profile>()
        } catch (e: Exception) {
            null
        }
    }

    /*
     * Insert profil manual ke tabel public.profiles.
     * Digunakan jika trigger handle_new_user() belum dipasang
     * atau sebagai fallback jika trigger gagal.
     */
    suspend fun insertProfileManually(
        userId: String,
        nama: String,
        email: String,
        role: String
    ) {
        supabase.postgrest["profiles"].insert(
            mapOf(
                "id"    to userId,
                "nama"  to nama,
                "email" to email,
                "role"  to role
            )
        )
    }
}

// ── Helper untuk membangun JSON object ──────────────────────────────────

private fun buildJsonObject(block: JsonObjectBuilder.() -> Unit): kotlinx.serialization.json.JsonObject {
    return kotlinx.serialization.json.buildJsonObject(block)
}

private typealias JsonObjectBuilder = kotlinx.serialization.json.JsonObjectBuilder

private fun JsonObjectBuilder.put(key: String, value: String) {
    put(key, kotlinx.serialization.json.JsonPrimitive(value))
}
