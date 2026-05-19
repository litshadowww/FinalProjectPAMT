package com.example.poskasir.viewmodel

import com.example.poskasir.model.Kas
import com.example.poskasir.model.KasLog

sealed class KasUiState {
    object Loading : KasUiState()
    data class Success(val kasList: List<Kas>) : KasUiState()
    data class Error(val message: String) : KasUiState()
}

// Tidak perlu kasId lagi — log sudah semua kas
sealed class KasLogUiState {
    object Idle : KasLogUiState()
    object Loading : KasLogUiState()
    data class Success(val logs: List<KasLog>) : KasLogUiState()
    data class Error(val message: String) : KasLogUiState()
}

sealed class KasActionState {
    object Idle : KasActionState()
    object Loading : KasActionState()
    object Success : KasActionState()
    data class Error(val message: String) : KasActionState()
}