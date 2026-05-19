package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.viewmodel.KasActionState

@Composable
fun KasEditScreen(
    kasId: String,
    editNama: String,
    editIsActive: Boolean,
    actionState: KasActionState,
    onNamaChange: (String) -> Unit,
    onIsActiveChange: (Boolean) -> Unit,
    onSimpanClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val isLoading = actionState is KasActionState.Loading

    LaunchedEffect(actionState) {
        if (actionState is KasActionState.Success) {
            onBackClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text  = "Edit Kas",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value         = editNama,
            onValueChange = onNamaChange,
            label         = { Text("Nama Kas") },
            enabled       = !isLoading,
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Toggle aktif/non-aktif
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text  = "Status Kas",
                    style = MaterialTheme.typography.bodyLarge
                )
                Text(
                    text  = if (editIsActive) "Aktif" else "Non-aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (editIsActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
            Switch(
                checked         = editIsActive,
                onCheckedChange = onIsActiveChange,
                enabled         = !isLoading
            )
        }

        Spacer(modifier = Modifier.height(8.dp))

        // Peringatan jika menonaktifkan
        if (!editIsActive) {
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text     = "Kas yang dinonaktifkan tidak bisa digunakan untuk transaksi. Data tetap tersimpan.",
                    color    = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.padding(12.dp),
                    style    = MaterialTheme.typography.bodySmall
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        if (actionState is KasActionState.Error) {
            Text(
                text  = actionState.message,
                color = MaterialTheme.colorScheme.error
            )
            Spacer(modifier = Modifier.height(8.dp))
        }

        Button(
            onClick  = onSimpanClick,
            enabled  = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text("Simpan Perubahan")
            }
        }

        Spacer(modifier = Modifier.height(8.dp))

        TextButton(
            onClick  = onBackClick,
            enabled  = !isLoading,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Batal")
        }
    }
}