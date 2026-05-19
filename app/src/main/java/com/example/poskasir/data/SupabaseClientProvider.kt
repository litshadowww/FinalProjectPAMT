package com.example.poskasir.data

import io.github.jan.supabase.createSupabaseClient
import io.github.jan.supabase.auth.Auth
import io.github.jan.supabase.postgrest.Postgrest
import io.github.jan.supabase.realtime.Realtime

object SupabaseClientProvider {

    /*
     * Supabase client dibuat sekali sebagai singleton.
     * Ganti supabaseUrl dan supabaseKey dengan nilai dari
     * Project Settings > Data API di dashboard Supabase kamu.
     */
    val client = createSupabaseClient(
        supabaseUrl = "https://egsxtjdqneurypldzkft.supabase.co",
        supabaseKey = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJpc3MiOiJzdXBhYmFzZSIsInJlZiI6ImVnc3h0amRxbmV1cnlwbGR6a2Z0Iiwicm9sZSI6ImFub24iLCJpYXQiOjE3NzM4MjgyNTMsImV4cCI6MjA4OTQwNDI1M30.x2FWc8Xd_4dHQPUUpPYktHTj0NfOLLZzp035-CdakT8"
    ) {
        /*
         * install(Auth)    → untuk fitur login, register, logout, session
         * install(Postgrest) → untuk akses tabel (kas, pelanggan, produk, dll)
         */
        install(Auth)
        install(Postgrest)
        install(Realtime)
    }
}
