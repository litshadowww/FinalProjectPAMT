    package com.example.poskasir.ui

import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.poskasir.data.Profile

@Composable
fun DashboardScreen(
    profile: Profile?,
    onLogoutClick: () -> Unit,
    onPelangganClick: () -> Unit,
    onKasClick: () -> Unit
) {
    Column(
        modifier            = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text  = "Dashboard",
            style = MaterialTheme.typography.headlineMedium
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(text = "Anda berhasil login ke aplikasi.")

        if (profile != null) {
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "Nama  : ${profile.nama}")
            Text(text = "Email : ${profile.email}")
            Text(text = "Role  : ${profile.role}")
        }

        Spacer(modifier = Modifier.height(32.dp))

        // Tombol navigasi ke fitur
        Button(
            onClick  = onPelangganClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data Pelanggan")
        }

        Spacer(modifier = Modifier.height(8.dp))

        Button(
            onClick  = onKasClick,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Data Kas")
        }

        Spacer(modifier = Modifier.height(24.dp))

        Button(
            onClick  = onLogoutClick,
            modifier = Modifier.fillMaxWidth(),
            colors   = ButtonDefaults.buttonColors(
                containerColor = MaterialTheme.colorScheme.error
            )
        ) {
            Text("Logout")
        }
    }
}