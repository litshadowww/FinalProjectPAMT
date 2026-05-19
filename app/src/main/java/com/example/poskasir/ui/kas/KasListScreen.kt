package com.example.poskasir.ui.kas

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.Kas
import com.example.poskasir.viewmodel.KasUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KasListScreen(
    uiState: KasUiState,
    isAdmin: Boolean,                // tambahkan parameter ini
    onKasClick: (Kas) -> Unit,
    onTambahKasClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    Scaffold(
        topBar = {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text  = "Data Kas",
                    style = MaterialTheme.typography.headlineMedium
                )
                TextButton(onClick = onBackClick) {
                    Text("Kembali")
                }
            }
        },
        floatingActionButton = {
            /*
             * FAB hanya ditampilkan untuk admin.
             * Cashier tidak perlu lihat tombol yang tidak bisa dipakai.
             */
            if (isAdmin) {
                FloatingActionButton(onClick = onTambahKasClick) {
                    Icon(Icons.Default.Add, contentDescription = "Tambah Kas")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp)
        ) {
            when (uiState) {
                is KasUiState.Loading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is KasUiState.Error -> {
                    Text(
                        text  = uiState.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is KasUiState.Success -> {
                    if (uiState.kasList.isEmpty()) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada data kas. Tekan + untuk menambah.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.kasList) { kas ->
                                KasCard(
                                    kas     = kas,
                                    onClick = { onKasClick(kas) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KasCard(kas: Kas, onClick: () -> Unit) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (kas.isActive)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text  = kas.nama,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text  = if (kas.isActive) "Aktif" else "Non-aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (kas.isActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
            Text(
                text  = formatter.format(kas.saldo),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}