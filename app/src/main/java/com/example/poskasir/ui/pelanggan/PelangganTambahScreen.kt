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
fun PelangganTambahScreen(
    inputNama: String,
    inputNoTelp: String,
    inputIsActive: Boolean,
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
            text  = "Tambah Pelanggan",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value         = inputNama,
            onValueChange = onNamaChange,
            label         = { Text("Nama Pelanggan") },
            enabled       = !isLoading,
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value           = inputNoTelp,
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
                    text  = if (inputIsActive) "Aktif" else "Non-aktif",
                    style = MaterialTheme.typography.bodySmall,
                    color = if (inputIsActive)
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }
            Switch(
                checked         = inputIsActive,
                onCheckedChange = onIsActiveChange,
                enabled         = !isLoading
            )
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
                Text("Simpan")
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