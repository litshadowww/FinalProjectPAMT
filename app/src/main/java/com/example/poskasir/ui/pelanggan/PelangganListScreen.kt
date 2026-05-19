package com.example.poskasir.ui.pelanggan

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.Pelanggan
import com.example.poskasir.viewmodel.PelangganUiState

@Composable
fun PelangganListScreen(
    uiState: PelangganUiState,
    onPelangganClick: (Pelanggan) -> Unit,
    onTambahClick: () -> Unit,
    onLogClick: () -> Unit,
    onBackClick: () -> Unit
) {
    Scaffold(
        topBar = {
            Row(
                modifier              = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment     = Alignment.CenterVertically
            ) {
                Text(
                    text  = "Data Pelanggan",
                    style = MaterialTheme.typography.headlineMedium
                )
                Row {
                    TextButton(onClick = onLogClick) {
                        Text("Log")
                    }
                    TextButton(onClick = onBackClick) {
                        Text("Kembali")
                    }
                }
            }
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onTambahClick) {
                Icon(Icons.Default.Add, contentDescription = "Tambah Pelanggan")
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
                is PelangganUiState.Loading -> {
                    Box(
                        modifier         = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                is PelangganUiState.Error -> {
                    Text(
                        text  = uiState.message,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                is PelangganUiState.Success -> {
                    if (uiState.pelangganList.isEmpty()) {
                        Box(
                            modifier         = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Belum ada pelanggan. Tekan + untuk menambah.")
                        }
                    } else {
                        LazyColumn(
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            items(uiState.pelangganList) { pelanggan ->
                                PelangganCard(
                                    pelanggan = pelanggan,
                                    onClick   = { onPelangganClick(pelanggan) }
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
fun PelangganCard(pelanggan: Pelanggan, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (pelanggan.isActive)
                MaterialTheme.colorScheme.surface
            else
                MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text  = pelanggan.nama,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text  = pelanggan.noTelp ?: "Tidak ada nomor telepon",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                color = if (pelanggan.isActive)
                    MaterialTheme.colorScheme.primaryContainer
                else
                    MaterialTheme.colorScheme.errorContainer,
                shape = MaterialTheme.shapes.small
            ) {
                Text(
                    text     = if (pelanggan.isActive) "Aktif" else "Non-aktif",
                    style    = MaterialTheme.typography.labelSmall,
                    color    = if (pelanggan.isActive)
                        MaterialTheme.colorScheme.onPrimaryContainer
                    else
                        MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                )
            }
        }
    }
}