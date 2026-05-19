package com.example.poskasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poskasir.data.Profile
import com.example.poskasir.repository.AuthRepository
import io.github.jan.supabase.auth.status.SessionStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class AuthViewModel : ViewModel() {

    private val repository = AuthRepository()

    // ── UI State ─────────────────────────────────────────────────────────

    /*
     * State untuk proses login/register.
     * Private MutableStateFlow agar hanya ViewModel yang bisa mengubah.
     * Public StateFlow agar UI hanya bisa membaca.
     */
    private val _uiState = MutableStateFlow<AuthUiState>(AuthUiState.Idle)
    val uiState: StateFlow<AuthUiState> = _uiState

    /*
     * State untuk pengecekan session saat app pertama dibuka.
     */
    private val _authCheckState = MutableStateFlow<AuthCheckState>(AuthCheckState.Checking)
    val authCheckState: StateFlow<AuthCheckState> = _authCheckState

    // ── Input State ───────────────────────────────────────────────────────

    /*
     * State untuk field input form.
     * Disimpan di ViewModel agar tidak hilang saat recomposition.
     */
    private val _email = MutableStateFlow("")
    val email: StateFlow<String> = _email

    private val _password = MutableStateFlow("")
    val password: StateFlow<String> = _password

    private val _nama = MutableStateFlow("")
    val nama: StateFlow<String> = _nama

    /*
     * Role default saat register adalah cashier.
     * Admin hanya bisa dibuat oleh admin lain secara manual.
     */
    private val _role = MutableStateFlow("cashier")
    val role: StateFlow<String> = _role

    // ── Profile State ─────────────────────────────────────────────────────

    /*
     * Profil user yang sedang login.
     * Berisi nama, email, dan role (admin/cashier).
     * Digunakan di Dashboard untuk menampilkan info user.
     */
    private val _currentProfile = MutableStateFlow<Profile?>(null)
    val currentProfile: StateFlow<Profile?> = _currentProfile

    // ── Init ──────────────────────────────────────────────────────────────

    init {
        /*
         * Mulai memantau status session saat ViewModel dibuat.
         * Ini berjalan di background dan akan update authCheckState
         * setiap kali status session berubah.
         */
        observeAuthStatus()
    }

    // ── Observer ──────────────────────────────────────────────────────────

    private fun observeAuthStatus() {
        viewModelScope.launch {
            repository.sessionStatus.collect { status ->
                _authCheckState.value = when (status) {

                    is SessionStatus.Authenticated -> {
                        /*
                         * Session valid → ambil profil user dari tabel profiles.
                         * Dilakukan di coroutine terpisah agar tidak blocking.
                         */
                        loadCurrentProfile()
                        AuthCheckState.Authenticated
                    }

                    is SessionStatus.NotAuthenticated -> {
                        // Bersihkan profil saat logout
                        _currentProfile.value = null
                        AuthCheckState.NotAuthenticated
                    }

                    is SessionStatus.Initializing -> {
                        // Supabase sedang memuat session dari storage lokal
                        AuthCheckState.Checking
                    }

                    is SessionStatus.RefreshFailure -> {
                        /*
                         * Refresh token gagal (misal koneksi putus).
                         * Cek apakah masih ada session yang bisa dipakai.
                         */
                        if (repository.isLoggedIn()) {
                            loadCurrentProfile()
                            AuthCheckState.Authenticated
                        } else {
                            AuthCheckState.NotAuthenticated
                        }
                    }
                }
            }
        }
    }

    // ── Load Profile ──────────────────────────────────────────────────────

    private fun loadCurrentProfile() {
        viewModelScope.launch {
            _currentProfile.value = repository.getCurrentProfile()
        }
    }

    // ── Input Handlers ────────────────────────────────────────────────────

    fun onEmailChange(value: String)    { _email.value    = value }
    fun onPasswordChange(value: String) { _password.value = value }
    fun onNamaChange(value: String)     { _nama.value     = value }
    fun onRoleChange(value: String)     { _role.value     = value }

    // ── Auth Actions ──────────────────────────────────────────────────────

    /*
     * Login menggunakan email dan password yang tersimpan di state.
     * Flow:
     * 1. Set state Loading
     * 2. Panggil repository.login()
     * 3. Jika berhasil → set Success (navigasi dipicu dari UI)
     * 4. Jika gagal   → set Error dengan pesan dari exception
     */
    fun login() {
        viewModelScope.launch {
            try {
                _uiState.value = AuthUiState.Loading
                repository.login(
                    email    = _email.value.trim(),
                    password = _password.value
                )
                _uiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(
                    message = parseErrorMessage(e.message)
                )
            }
        }
    }

    /*
     * Register user baru.
     * Flow:
     * 1. Validasi input (tidak kosong)
     * 2. Set state Loading
     * 3. Panggil repository.register()
     * 4. Trigger handle_new_user() otomatis mengisi tabel profiles
     * 5. Jika berhasil → set Success
     * 6. Jika gagal   → set Error
     */
    fun register() {
        // Validasi input sebelum request ke Supabase
        if (_nama.value.isBlank()) {
            _uiState.value = AuthUiState.Error("Nama tidak boleh kosong")
            return
        }
        if (_email.value.isBlank()) {
            _uiState.value = AuthUiState.Error("Email tidak boleh kosong")
            return
        }
        if (_password.value.length < 8) {
            _uiState.value = AuthUiState.Error("Password minimal 8 karakter")
            return
        }

        viewModelScope.launch {
            try {
                _uiState.value = AuthUiState.Loading
                repository.register(
                    email    = _email.value.trim(),
                    password = _password.value,
                    nama     = _nama.value.trim(),
                    role     = _role.value
                )
                _uiState.value = AuthUiState.Success
            } catch (e: Exception) {
                _uiState.value = AuthUiState.Error(
                    message = parseErrorMessage(e.message)
                )
            }
        }
    }

    /*
     * Logout user.
     * Session dihapus dari Supabase dan storage lokal.
     * State dikembalikan ke Idle.
     */
    fun logout() {
        viewModelScope.launch {
            try {
                repository.logout()
                _uiState.value  = AuthUiState.Idle
                _email.value    = ""
                _password.value = ""
                _nama.value     = ""
            } catch (e: Exception) {
                // Logout tetap lanjut meski ada error
                _uiState.value = AuthUiState.Idle
            }
        }
    }

    /*
     * Reset state ke Idle.
     * Dipanggil setelah navigasi berhasil agar state tidak stuck di Success.
     */
    fun resetState() {
        _uiState.value = AuthUiState.Idle
    }

    // ── Helper ────────────────────────────────────────────────────────────

    /*
     * Mengonversi pesan error dari Supabase menjadi pesan yang
     * lebih mudah dibaca oleh user.
     */
    private fun parseErrorMessage(raw: String?): String {
        return when {
            raw == null                              -> "Terjadi kesalahan. Coba lagi."
            "Invalid login credentials" in raw       -> "Email atau password salah."
            "User already registered" in raw         -> "Email sudah terdaftar."
            "Email not confirmed" in raw             -> "Email belum dikonfirmasi."
            "Password should be at least" in raw     -> "Password minimal 8 karakter."
            "Unable to validate email" in raw        -> "Format email tidak valid."
            "network" in raw.lowercase()             -> "Tidak ada koneksi internet."
            else                                     -> raw
        }
    }

    /*
     * Mengecek apakah user yang login adalah admin.
     * Digunakan di UI untuk menampilkan/menyembunyikan fitur admin.
     */
    fun isAdmin(): Boolean = _currentProfile.value?.role == "admin"
}
