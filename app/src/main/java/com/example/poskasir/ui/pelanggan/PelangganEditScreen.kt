package com.example.poskasir.ui.pelanggan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.poskasir.viewmodel.PelangganActionState

@Composable
fun PelangganEditScreen(
    pelangganId: String,
    editNama: String,
    editNoTelp: String,
    editIsActive: Boolean,
    actionState: PelangganActionState,
    onNamaChange: (String) -> Unit,
    onNoTelpChange: (String) -> Unit,
    onIsActiveChange: (Boolean) -> Unit,
    onSimpanClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val isLoading = actionState is PelangganActionState.Loading

    LaunchedEffect(actionState) {
        if (actionState is PelangganActionState.Success) {
            onBackClick()
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp)
    ) {
        Text(
            text  = "Edit Pelanggan",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value         = editNama,
            onValueChange = onNamaChange,
            label         = { Text("Nama Pelanggan") },
            enabled       = !isLoading,
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value           = editNoTelp,
            onValueChange   = onNoTelpChange,
            label           = { Text("No. Telepon (opsional)") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Phone
            ),
            enabled         = !isLoading,
            modifier        = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(16.dp))

        Row(
            modifier              = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column {
                Text(
                    text  = "Status Pelanggan",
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

        if (!editIsActive) {
            Spacer(modifier = Modifier.height(8.dp))
            Card(
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.errorContainer
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(
                    text     = "Pelanggan yang dinonaktifkan tidak bisa dipilih saat transaksi. Data tetap tersimpan.",
                    color    = MaterialTheme.colorScheme.onErrorContainer,
                    style    = MaterialTheme.typography.bodySmall,
                    modifier = Modifier.padding(12.dp)
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        if (actionState is PelangganActionState.Error) {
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