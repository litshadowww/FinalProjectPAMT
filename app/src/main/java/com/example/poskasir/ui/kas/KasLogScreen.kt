package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.KasLog
import com.example.poskasir.viewmodel.KasLogUiState
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Locale
import java.util.TimeZone

@Composable
fun KasLogScreen(
    logState: KasLogUiState,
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
                text  = "Log Transaksi Kas",
                style = MaterialTheme.typography.headlineMedium
            )
            TextButton(onClick = onBackClick) {
                Text("Kembali")
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Text(
            text  = "Semua transaksi dari seluruh kas",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )

        Spacer(modifier = Modifier.height(16.dp))

        when (logState) {
            is KasLogUiState.Idle,
            is KasLogUiState.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            }

            is KasLogUiState.Error -> {
                Text(
                    text  = logState.message,
                    color = MaterialTheme.colorScheme.error
                )
            }

            is KasLogUiState.Success -> {
                if (logState.logs.isEmpty()) {
                    Box(
                        modifier         = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("Belum ada transaksi kas.")
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        items(logState.logs) { log ->
                            KasLogItem(log = log)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KasLogItem(log: KasLog) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val isTambah  = log.perubahan >= 0
    val warnaSaldo = if (isTambah)
        MaterialTheme.colorScheme.primary
    else
        MaterialTheme.colorScheme.error

    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {

            // Baris 1: nama kas + jumlah perubahan
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                // Badge nama kas
                Surface(
                    color        = MaterialTheme.colorScheme.secondaryContainer,
                    shape        = MaterialTheme.shapes.small
                ) {
                    Text(
                        text     = log.namaKas,
                        style    = MaterialTheme.typography.labelSmall,
                        color    = MaterialTheme.colorScheme.onSecondaryContainer,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                    )
                }

                // Jumlah perubahan
                Text(
                    text       = "${if (isTambah) "+" else ""}${formatter.format(log.perubahan)}",
                    style      = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color      = warnaSaldo
                )
            }

            Spacer(modifier = Modifier.height(6.dp))

            // Baris 2: keterangan
            Text(
                text  = log.keterangan ?: log.sumber,
                style = MaterialTheme.typography.bodyMedium
            )

            Spacer(modifier = Modifier.height(4.dp))

            // Baris 3: saldo akhir + tanggal
            Row(
                modifier              = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text  = "Saldo akhir: ${formatter.format(log.saldoAkhir)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text  = formatTanggal(log.createdAt),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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