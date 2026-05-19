package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.poskasir.viewmodel.KasActionState

@Composable
fun KasBuatScreen(
    inputNama: String,
    inputSaldoAwal: String,
    actionState: KasActionState,
    onNamaChange: (String) -> Unit,
    onSaldoAwalChange: (String) -> Unit,
    onSimpanClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val isLoading = actionState is KasActionState.Loading

    // Navigasi kembali otomatis saat berhasil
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
            text  = "Buat Kas Baru",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value         = inputNama,
            onValueChange = onNamaChange,
            label         = { Text("Nama Kas") },
            enabled       = !isLoading,
            modifier      = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value           = inputSaldoAwal,
            onValueChange   = onSaldoAwalChange,
            label           = { Text("Saldo Awal") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            enabled         = !isLoading,
            prefix          = { Text("Rp ") },
            modifier        = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(24.dp))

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