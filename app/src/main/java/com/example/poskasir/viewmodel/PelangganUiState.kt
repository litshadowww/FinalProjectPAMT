package com.example.poskasir.viewmodel

import com.example.poskasir.model.Pelanggan
import com.example.poskasir.model.PelangganLog

sealed class PelangganUiState {
    object Loading : PelangganUiState()
    data class Success(val pelangganList: List<Pelanggan>) : PelangganUiState()
    data class Error(val message: String) : PelangganUiState()
}

sealed class PelangganLogUiState {
    object Idle : PelangganLogUiState()
    object Loading : PelangganLogUiState()
    data class Success(val logs: List<PelangganLog>) : PelangganLogUiState()
    data class Error(val message: String) : PelangganLogUiState()
}

sealed class PelangganActionState {
    object Idle : PelangganActionState()
    object Loading : PelangganActionState()
    object Success : PelangganActionState()
    data class Error(val message: String) : PelangganActionState()
}