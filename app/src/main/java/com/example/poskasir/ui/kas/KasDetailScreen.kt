package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.Kas
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KasDetailScreen(
    kas: Kas,
    isAdmin: Boolean,                // tambahkan parameter ini
    onEditClick: () -> Unit,
    onTambahSaldoClick: () -> Unit,
    onKurangSaldoClick: () -> Unit,
    onLihatLogClick: () -> Unit,
    onBackClick: () -> Unit,
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment     = Alignment.CenterVertically
        ) {
            Text(
                text  = "Detail Kas",
                style = MaterialTheme.typography.headlineMedium
            )
            TextButton(onClick = onBackClick) {
                Text("Kembali")
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        // Info Kas
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.primaryContainer
            )
        ) {
            Column(
                modifier            = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text  = kas.nama,
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text  = formatter.format(kas.saldo),
                    style = MaterialTheme.typography.displaySmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text  = if (kas.isActive) "Aktif" else "Non-aktif",
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (kas.isActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
        }

        Spacer(modifier = Modifier.height(32.dp))

        if (isAdmin) {
            Button(
                onClick  = onTambahSaldoClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("+ Tambah Saldo")
            }

            Spacer(modifier = Modifier.height(8.dp))

            Button(
                onClick  = onKurangSaldoClick,
                modifier = Modifier.fillMaxWidth(),
                colors   = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.secondary
                )
            ) {
                Text("- Kurang Saldo")
            }

            Spacer(modifier = Modifier.height(8.dp))

            OutlinedButton(
                onClick  = onEditClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Edit Kas")
            }

            Spacer(modifier = Modifier.height(8.dp))
        }

        OutlinedButton(
            onClick  = onLihatLogClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Lihat Semua Log Transaksi")
        }
    }
}