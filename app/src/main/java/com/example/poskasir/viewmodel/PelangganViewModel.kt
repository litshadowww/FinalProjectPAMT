package com.example.poskasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poskasir.data.SupabaseClientProvider
import com.example.poskasir.model.Pelanggan
import com.example.poskasir.repository.PelangganRepository
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class PelangganViewModel : ViewModel() {

    private val repository = PelangganRepository()
    private val supabase   = SupabaseClientProvider.client
    private var realtimeJob: Job? = null

    // ── State ─────────────────────────────────────────────────────────────

    private val _uiState =
        MutableStateFlow<PelangganUiState>(PelangganUiState.Loading)
    val uiState: StateFlow<PelangganUiState> = _uiState

    private val _logState =
        MutableStateFlow<PelangganLogUiState>(PelangganLogUiState.Idle)
    val logState: StateFlow<PelangganLogUiState> = _logState

    private val _actionState =
        MutableStateFlow<PelangganActionState>(PelangganActionState.Idle)
    val actionState: StateFlow<PelangganActionState> = _actionState

    private val _selectedPelanggan = MutableStateFlow<Pelanggan?>(null)
    val selectedPelanggan: StateFlow<Pelanggan?> = _selectedPelanggan

    fun selectPelanggan(p: Pelanggan) { _selectedPelanggan.value = p }
    fun clearSelectedPelanggan()      { _selectedPelanggan.value = null }

    // ── Input: Tambah Pelanggan ───────────────────────────────────────────

    private val _inputNama     = MutableStateFlow("")
    val inputNama: StateFlow<String> = _inputNama

    private val _inputNoTelp   = MutableStateFlow("")
    val inputNoTelp: StateFlow<String> = _inputNoTelp

    private val _inputIsActive = MutableStateFlow(true)
    val inputIsActive: StateFlow<Boolean> = _inputIsActive

    fun onInputNamaChange(value: String)       { _inputNama.value     = value }
    fun onInputNoTelpChange(value: String)     { _inputNoTelp.value   = value }
    fun onInputIsActiveChange(value: Boolean)  { _inputIsActive.value = value }

    // ── Input: Edit Pelanggan ─────────────────────────────────────────────

    private val _editNama     = MutableStateFlow("")
    val editNama: StateFlow<String> = _editNama

    private val _editNoTelp   = MutableStateFlow("")
    val editNoTelp: StateFlow<String> = _editNoTelp

    private val _editIsActive = MutableStateFlow(true)
    val editIsActive: StateFlow<Boolean> = _editIsActive

    fun onEditNamaChange(value: String)       { _editNama.value     = value }
    fun onEditNoTelpChange(value: String)     { _editNoTelp.value   = value }
    fun onEditIsActiveChange(value: Boolean)  { _editIsActive.value = value }

    fun prepareEditForm(p: Pelanggan) {
        _editNama.value     = p.nama
        _editNoTelp.value   = p.noTelp ?: ""
        _editIsActive.value = p.isActive
    }

    // ── Load Data ─────────────────────────────────────────────────────────

    fun loadPelanggan() {
        viewModelScope.launch {
            try {
                _uiState.value = PelangganUiState.Loading
                val list = repository.getPelanggan()
                _uiState.value = PelangganUiState.Success(list)

                // Update selectedPelanggan agar data di detail screen fresh
                _selectedPelanggan.value?.let { selected ->
                    _selectedPelanggan.value = list.find { it.id == selected.id }
                }
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(
                    parseErrorMessage(e.message)
                )
            }
        }
    }

    fun loadAllPelangganLog() {
        viewModelScope.launch {
            try {
                _logState.value = PelangganLogUiState.Loading
                val logs = repository.getAllPelangganLog()
                _logState.value = PelangganLogUiState.Success(logs)
            } catch (e: Exception) {
                _logState.value = PelangganLogUiState.Error(
                    parseErrorMessage(e.message)
                )
            }
        }
    }

    // ── Aksi ─────────────────────────────────────────────────────────────

    fun tambahPelanggan() {
        val nama = _inputNama.value.trim()

        if (nama.isBlank()) {
            _actionState.value = PelangganActionState.Error(
                "Nama pelanggan tidak boleh kosong"
            )
            return
        }

        viewModelScope.launch {
            try {
                _actionState.value = PelangganActionState.Loading
                repository.tambahPelanggan(
                    nama     = nama,
                    noTelp   = _inputNoTelp.value.trim(),
                    isActive = _inputIsActive.value
                )
                // Reset form
                _inputNama.value     = ""
                _inputNoTelp.value   = ""
                _inputIsActive.value = true
                _actionState.value   = PelangganActionState.Success
                loadPelanggan()
            } catch (e: Exception) {
                _actionState.value = PelangganActionState.Error(
                    parseErrorMessage(e.message)
                )
            }
        }
    }

    fun updatePelanggan(pelangganId: String) {
        val nama = _editNama.value.trim()

        if (nama.isBlank()) {
            _actionState.value = PelangganActionState.Error(
                "Nama pelanggan tidak boleh kosong"
            )
            return
        }

        viewModelScope.launch {
            try {
                _actionState.value = PelangganActionState.Loading
                repository.updatePelanggan(
                    pelangganId = pelangganId,
                    nama        = nama,
                    noTelp      = _editNoTelp.value.trim(),
                    isActive    = _editIsActive.value
                )
                _actionState.value = PelangganActionState.Success
                loadPelanggan()
            } catch (e: Exception) {
                _actionState.value = PelangganActionState.Error(
                    parseErrorMessage(e.message)
                )
            }
        }
    }

    fun resetActionState() { _actionState.value = PelangganActionState.Idle }

    // ── Realtime ──────────────────────────────────────────────────────────

    fun startRealtime() {
        if (realtimeJob != null) return

        realtimeJob = viewModelScope.launch {
            try {
                val channel = supabase.channel("pelanggan-changes")
                val changeFlow = channel.postgresChangeFlow<PostgresAction>(
                    schema = "public"
                ) {
                    table = "pelanggan"
                }
                channel.subscribe()
                changeFlow.collect {
                    loadPelanggan()
                }
            } catch (e: Exception) {
                _uiState.value = PelangganUiState.Error(
                    e.message ?: "Realtime error"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeJob?.cancel()
    }

    // ── Helper ────────────────────────────────────────────────────────────

    private fun parseErrorMessage(raw: String?): String {
        if (raw == null) return "Terjadi kesalahan. Coba lagi."
        return when {
            "row-level security" in raw ->
                "Anda tidak memiliki akses untuk melakukan tindakan ini."
            "not-null constraint" in raw ->
                "Data tidak lengkap. Pastikan semua field terisi."
            "network" in raw.lowercase() ->
                "Tidak ada koneksi internet. Periksa jaringan Anda."
            "timeout" in raw.lowercase() ->
                "Koneksi timeout. Coba lagi."
            else -> raw
        }
    }
}