package com.example.poskasir

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import com.example.poskasir.navigation.AppNavigation

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /*
         * enableEdgeToEdge() membuat konten UI extend ke area
         * status bar dan navigation bar untuk tampilan lebih modern.
         */
        enableEdgeToEdge()

        setContent {
            MaterialTheme {
                Surface {
                    /*
                     * AppNavigation adalah root dari seluruh aplikasi.
                     * Ia menentukan halaman mana yang ditampilkan pertama
                     * berdasarkan status session user.
                     */
                    AppNavigation()
                }
            }
        }
    }
}
