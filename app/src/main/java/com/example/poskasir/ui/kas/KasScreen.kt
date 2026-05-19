package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.Kas
import com.example.poskasir.viewmodel.KasUiState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KasScreen(
    uiState: KasUiState,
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
                text  = "Data Kas",
                style = MaterialTheme.typography.headlineMedium
            )
            TextButton(onClick = onBackClick) {
                Text("Kembali")
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        when (uiState) {
            is KasUiState.Loading -> {
                Box(
                    modifier         = Modifier.fillMaxWidth(),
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
                    Text("Belum ada data kas.")
                } else {
                    LazyColumn {
                        items(uiState.kasList) { kas ->
                            KasItem(kas = kas)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun KasItem(kas: Kas) {
    val formatter = NumberFormat.getCurrencyInstance(
        Locale("id", "ID")
    )

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(bottom = 8.dp)
    ) {
        Row(
            modifier              = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text  = kas.nama,
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text  = if (kas.isActive) "Aktif" else "Tidak Aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (kas.isActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
            Text(
                text  = formatter.format(kas.saldo),
                style = MaterialTheme.typography.bodyLarge,
                color = MaterialTheme.colorScheme.primary
            )
        }
    }
}