package com.example.poskasir.ui.pelanggan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.PelangganLog
import com.example.poskasir.viewmodel.PelangganLogUiState
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun PelangganLogScreen(
    logState: PelangganLogUiState,
    onBackClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text  = "Log Aktivitas Pelanggan",
                style = MaterialTheme.typography.headlineMedium
            )
            TextButton(onClick = onBackClick) {
                Text("Kembali")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text  = "Riwayat interaksi seluruh pelanggan",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (logState) {
            is PelangganLogUiState.Idle,
            is PelangganLogUiState.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is PelangganLogUiState.Error -> {
                Text(
                    text  = logState.message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is PelangganLogUiState.Success -> {
                if (logState.logs.isEmpty()) {
                    Box(
                        modifier         = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada aktivitas pelanggan.")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(logState.logs) { log ->
                            PelangganLogItem(log = log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun PelangganLogItem(log: PelangganLog) {
    val tipeColor = when (log.getTipe()) {
        "daftar"      -> MaterialTheme.colorScheme.primary
        "ubah_profil" -> MaterialTheme.colorScheme.secondary
        "ubah_status" -> MaterialTheme.colorScheme.tertiary
        else          -> MaterialTheme.colorScheme.outline
    }

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Baris 1: nama pelanggan + badge tipe
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text       = log.namaPelanggan,
                    style      = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Surface(
                    color = tipeColor.copy(alpha = 0.15f),
                    shape = MaterialTheme.shapes.small
                ) {
                    Text(
                        text     = log.getLabelTipe(),
                        style    = MaterialTheme.typography.labelSmall,
                        color    = tipeColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(
                            horizontal = 8.dp,
                            vertical   = 4.dp
                        )
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Keterangan
            Text(
                text  = log.getKeterangan(),
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Tanggal
            Text(
                text  = formatTanggal(log.createdAt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

private fun formatTanggal(raw: String?): String {
    if (raw.isNullOrBlank()) return "-"
    return try {
        val input  = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.getDefault())
        val output = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id", "ID"))
        input.timeZone  = TimeZone.getTimeZone("UTC")
        output.timeZone = TimeZone.getDefault()
        output.format(input.parse(raw)!!)
    } catch (e: Exception) {
        raw
    }
}