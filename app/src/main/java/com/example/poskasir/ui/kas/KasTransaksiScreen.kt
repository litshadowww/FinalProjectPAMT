package com.example.poskasir.ui.kas

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.poskasir.model.Kas
import com.example.poskasir.viewmodel.KasActionState
import java.text.NumberFormat
import java.util.Locale

@Composable
fun KasTransaksiScreen(
    kas: Kas,
    isTambah: Boolean,           // true = tambah saldo, false = kurang saldo
    inputJumlah: String,
    inputKeterangan: String,
    actionState: KasActionState,
    onJumlahChange: (String) -> Unit,
    onKeteranganChange: (String) -> Unit,
    onSimpanClick: () -> Unit,
    onBackClick: () -> Unit
) {
    val formatter = NumberFormat.getCurrencyInstance(Locale("id", "ID"))
    val isLoading = actionState is KasActionState.Loading
    val judul     = if (isTambah) "Tambah Saldo" else "Kurang Saldo"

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
            text  = judul,
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(16.dp))

        // Info kas
        Card(
            modifier = Modifier.fillMaxWidth(),
            colors   = CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer
            )
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    text  = kas.nama,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text  = "Saldo saat ini: ${formatter.format(kas.saldo)}",
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        Spacer(modifier = Modifier.height(24.dp))

        OutlinedTextField(
            value           = inputJumlah,
            onValueChange   = onJumlahChange,
            label           = { Text("Jumlah") },
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Number
            ),
            enabled         = !isLoading,
            prefix          = { Text(if (isTambah) "+ Rp " else "- Rp ") },
            modifier        = Modifier.fillMaxWidth()
        )

        Spacer(modifier = Modifier.height(12.dp))

        OutlinedTextField(
            value         = inputKeterangan,
            onValueChange = onKeteranganChange,
            label         = { Text("Keterangan") },
            enabled       = !isLoading,
            modifier      = Modifier.fillMaxWidth(),
            minLines      = 2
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
            modifier = Modifier.fillMaxWidth(),
            colors   = if (!isTambah) ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.secondary
            ) else ButtonDefaults.buttonColors()
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier    = Modifier.size(20.dp),
                    strokeWidth = 2.dp
                )
            } else {
                Text(judul)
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