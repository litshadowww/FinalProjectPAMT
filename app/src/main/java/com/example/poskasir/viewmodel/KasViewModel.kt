package com.example.poskasir.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.poskasir.data.SupabaseClientProvider
import com.example.poskasir.model.Kas
import com.example.poskasir.repository.KasRepository
import io.github.jan.supabase.realtime.PostgresAction
import io.github.jan.supabase.realtime.channel
import io.github.jan.supabase.realtime.postgresChangeFlow
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

class KasViewModel : ViewModel() {

    private val repository = KasRepository()
    private val supabase   = SupabaseClientProvider.client
    private var realtimeJob: Job? = null

    // ── State ─────────────────────────────────────────────────────────────

    private val _uiState =
        MutableStateFlow<KasUiState>(KasUiState.Loading)
    val uiState: StateFlow<KasUiState> = _uiState

    private val _logState =
        MutableStateFlow<KasLogUiState>(KasLogUiState.Idle)
    val logState: StateFlow<KasLogUiState> = _logState

    private val _actionState =
        MutableStateFlow<KasActionState>(KasActionState.Idle)
    val actionState: StateFlow<KasActionState> = _actionState

    private val _selectedKas = MutableStateFlow<Kas?>(null)
    val selectedKas: StateFlow<Kas?> = _selectedKas

    // ── Input: Buat Kas ───────────────────────────────────────────────────

    private val _inputNama      = MutableStateFlow("")
    val inputNama: StateFlow<String> = _inputNama

    private val _inputSaldoAwal = MutableStateFlow("")
    val inputSaldoAwal: StateFlow<String> = _inputSaldoAwal

    fun onInputNamaChange(value: String)      { _inputNama.value      = value }
    fun onInputSaldoAwalChange(value: String) { _inputSaldoAwal.value = value }

    // ── Input: Edit Kas ───────────────────────────────────────────────────

    private val _editNama     = MutableStateFlow("")
    val editNama: StateFlow<String> = _editNama

    private val _editIsActive = MutableStateFlow(true)
    val editIsActive: StateFlow<Boolean> = _editIsActive

    fun onEditNamaChange(value: String)      { _editNama.value     = value }
    fun onEditIsActiveChange(value: Boolean) { _editIsActive.value = value }

    fun prepareEditForm(kas: Kas) {
        _editNama.value     = kas.nama
        _editIsActive.value = kas.isActive
    }

    // ── Input: Transaksi Manual ───────────────────────────────────────────

    private val _inputJumlah     = MutableStateFlow("")
    val inputJumlah: StateFlow<String> = _inputJumlah

    private val _inputKeterangan = MutableStateFlow("")
    val inputKeterangan: StateFlow<String> = _inputKeterangan

    fun onInputJumlahChange(value: String)     { _inputJumlah.value     = value }
    fun onInputKeteranganChange(value: String) { _inputKeterangan.value = value }

    // ── Kas Selection ─────────────────────────────────────────────────────

    fun selectKas(kas: Kas) { _selectedKas.value = kas }
    fun clearSelectedKas()  { _selectedKas.value = null }

    // ── Load Data ─────────────────────────────────────────────────────────

    fun loadKas() {
        viewModelScope.launch {
            try {
                _uiState.value = KasUiState.Loading
                val list = repository.getKas()
                _uiState.value = KasUiState.Success(list)

                // Jika ada kas yang sedang dipilih, update datanya
                // agar saldo di KasDetail ikut terbaru
                _selectedKas.value?.let { selected ->
                    _selectedKas.value = list.find { it.id == selected.id }
                }
            } catch (e: Exception) {
                _uiState.value = KasUiState.Error(
                    parseErrorMessage(e.message)   // ← ganti ini
                )
            }
        }
    }

    /*
     * Load semua log dari semua kas.
     * Tidak perlu kasId lagi.
     */
    fun loadAllKasLog() {
        viewModelScope.launch {
            try {
                _logState.value = KasLogUiState.Loading
                val logs = repository.getAllKasLog()
                _logState.value = KasLogUiState.Success(logs)
            } catch (e: Exception) {
                _logState.value = KasLogUiState.Error(
                    parseErrorMessage(e.message)   // ← ganti ini
                )
            }
        }
    }

    // ── Aksi ─────────────────────────────────────────────────────────────

    fun buatKas() {
        val nama  = _inputNama.value.trim()
        val saldo = _inputSaldoAwal.value.trim().toDoubleOrNull()

        if (nama.isBlank()) {
            _actionState.value = KasActionState.Error("Nama kas tidak boleh kosong")
            return
        }
        if (saldo == null || saldo < 0) {
            _actionState.value = KasActionState.Error("Saldo awal tidak valid")
            return
        }

        viewModelScope.launch {
            try {
                _actionState.value = KasActionState.Loading
                repository.buatKas(nama, saldo)
                _inputNama.value      = ""
                _inputSaldoAwal.value = ""
                _actionState.value    = KasActionState.Success
                loadKas()
            } catch (e: Exception) {
                _actionState.value = KasActionState.Error(
                    parseErrorMessage(e.message)   // ← ganti ini
                )
            }
        }
    }

    fun updateKas(kasId: String) {
        val nama = _editNama.value.trim()

        if (nama.isBlank()) {
            _actionState.value = KasActionState.Error("Nama kas tidak boleh kosong")
            return
        }

        viewModelScope.launch {
            try {
                _actionState.value = KasActionState.Loading
                repository.updateKas(
                    kasId    = kasId,
                    nama     = nama,
                    isActive = _editIsActive.value
                )
                _actionState.value = KasActionState.Success
                loadKas()
            } catch (e: Exception) {
                _actionState.value = KasActionState.Error(
                    parseErrorMessage(e.message)   // ← ganti ini
                )
            }
        }
    }

    fun transaksiManual(kasId: String, isTambah: Boolean) {
        val jumlah     = _inputJumlah.value.trim().toDoubleOrNull()
        val keterangan = _inputKeterangan.value.trim()

        if (jumlah == null || jumlah <= 0) {
            _actionState.value = KasActionState.Error("Jumlah tidak valid")
            return
        }
        if (keterangan.isBlank()) {
            _actionState.value = KasActionState.Error("Keterangan tidak boleh kosong")
            return
        }

        val finalJumlah = if (isTambah) jumlah else -jumlah

        viewModelScope.launch {
            try {
                _actionState.value = KasActionState.Loading
                repository.transaksiManual(kasId, finalJumlah, keterangan)
                _inputJumlah.value     = ""
                _inputKeterangan.value = ""
                _actionState.value     = KasActionState.Success
                loadKas()
            } catch (e: Exception) {
                _actionState.value = KasActionState.Error(
                    parseErrorMessage(e.message)   // ← ganti ini
                )
            }
        }
    }

    fun resetActionState() { _actionState.value = KasActionState.Idle }

    // ── Realtime ──────────────────────────────────────────────────────────

    fun startRealtime() {
        if (realtimeJob != null) return

        realtimeJob = viewModelScope.launch {
            try {
                val channel = supabase.channel("kas-changes")
                val changeFlow = channel.postgresChangeFlow<PostgresAction>(
                    schema = "public"
                ) {
                    table = "kas"
                }
                channel.subscribe()
                changeFlow.collect {
                    loadKas()
                }
            } catch (e: Exception) {
                _uiState.value = KasUiState.Error(
                    e.message ?: "Realtime error"
                )
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        realtimeJob?.cancel()
    }

    // Tambahkan fungsi ini di dalam class KasViewModel
    private fun parseErrorMessage(raw: String?): String {
        if (raw == null) return "Terjadi kesalahan. Coba lagi."
        return when {
            "row-level security" in raw && "kas\"" in raw ->
                "Anda tidak memiliki akses untuk mengubah data kas."
            "row-level security" in raw && "kas_log\"" in raw ->
                "Anda tidak memiliki akses untuk mencatat transaksi kas."
            "row-level security" in raw ->
                "Anda tidak memiliki akses untuk melakukan tindakan ini."
            "not-null constraint" in raw && "sumber" in raw ->
                "Terjadi kesalahan saat mencatat log transaksi."
            "not-null constraint" in raw ->
                "Data tidak lengkap. Pastikan semua field terisi."
            "check constraint" in raw && "saldo" in raw ->
                "Saldo tidak boleh bernilai negatif."
            "Saldo tidak cukup" in raw ->
                raw  // pesan dari kita sendiri, sudah user friendly
            "network" in raw.lowercase() ->
                "Tidak ada koneksi internet. Periksa jaringan Anda."
            "timeout" in raw.lowercase() ->
                "Koneksi timeout. Coba lagi."
            else -> raw
        }
    }
}