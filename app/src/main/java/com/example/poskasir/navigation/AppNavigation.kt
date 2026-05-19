package com.example.poskasir.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.poskasir.ui.DashboardScreen
import com.example.poskasir.ui.LoginScreen
import com.example.poskasir.ui.RegisterScreen
import com.example.poskasir.viewmodel.AuthCheckState
import com.example.poskasir.viewmodel.AuthUiState
import com.example.poskasir.viewmodel.AuthViewModel
import com.example.poskasir.viewmodel.PelangganViewModel
import com.example.poskasir.viewmodel.KasViewModel
import com.example.poskasir.ui.kas.KasBuatScreen
import com.example.poskasir.ui.kas.KasDetailScreen
import com.example.poskasir.ui.kas.KasEditScreen
import com.example.poskasir.ui.kas.KasListScreen
import com.example.poskasir.ui.kas.KasLogScreen
import com.example.poskasir.ui.kas.KasTransaksiScreen
import com.example.poskasir.ui.pelanggan.PelangganDetailScreen
import com.example.poskasir.ui.pelanggan.PelangganEditScreen
import com.example.poskasir.ui.pelanggan.PelangganListScreen
import com.example.poskasir.ui.pelanggan.PelangganLogScreen
import com.example.poskasir.ui.pelanggan.PelangganTambahScreen

@Composable
fun AppNavigation(
    authViewModel: AuthViewModel = viewModel()
) {
    val authCheckState = authViewModel.authCheckState.collectAsStateWithLifecycle()

    /*
     * Saat app pertama dibuka, Supabase butuh waktu memuat session
     * dari SharedPreferences. Selama itu tampilkan loading screen
     * agar tidak terjadi flicker antara Login dan Dashboard.
     */
    when (authCheckState.value) {

        is AuthCheckState.Checking -> {
            /*
             * Loading screen saat session sedang dicek.
             */
            Box(
                modifier          = Modifier.fillMaxSize(),
                contentAlignment  = Alignment.Center
            ) {
                CircularProgressIndicator()
            }
        }

        is AuthCheckState.Authenticated -> {
            /*
             * User masih punya session valid → langsung ke Dashboard.
             */
            MainNavHost(
                authViewModel    = authViewModel,
                startDestination = Screen.Dashboard.route
            )
        }

        is AuthCheckState.NotAuthenticated -> {
            /*
             * Tidak ada session → ke halaman Login.
             */
            MainNavHost(
                authViewModel    = authViewModel,
                startDestination = Screen.Login.route
            )
        }
    }
}

@Composable
fun MainNavHost(
    authViewModel: AuthViewModel,
    startDestination: String
) {
    val navController = rememberNavController()

    // Collect state dari ViewModel
    val email       = authViewModel.email.collectAsStateWithLifecycle()
    val password    = authViewModel.password.collectAsStateWithLifecycle()
    val nama        = authViewModel.nama.collectAsStateWithLifecycle()
    val role        = authViewModel.role.collectAsStateWithLifecycle()
    val uiState     = authViewModel.uiState.collectAsStateWithLifecycle()
    val profile     = authViewModel.currentProfile.collectAsStateWithLifecycle()
    val isAdmin = profile.value?.role == "admin"

    val kasViewModel = viewModel<KasViewModel>()
    val pelangganViewModel = viewModel<PelangganViewModel>()

    /*
     * LaunchedEffect memantau uiState.
     * Jika state berubah menjadi Success, navigasi ke Dashboard
     * dan hapus halaman Login dari back stack agar user tidak bisa
     * kembali ke Login dengan tombol back.
     */
    LaunchedEffect(uiState.value) {
        if (uiState.value is AuthUiState.Success) {
            navController.navigate(Screen.Dashboard.route) {
                popUpTo(Screen.Login.route) { inclusive = true }
            }
            authViewModel.resetState()
        }
    }

    NavHost(
        navController    = navController,
        startDestination = startDestination
    ) {

        // ── Login ────────────────────────────────────────────────────────
        composable(Screen.Login.route) {
            LoginScreen(
                email               = email.value,
                password            = password.value,
                uiState             = uiState.value,
                onEmailChange       = authViewModel::onEmailChange,
                onPasswordChange    = authViewModel::onPasswordChange,
                onLoginClick        = { authViewModel.login() },
                onNavigateToRegister = {
                    authViewModel.resetState()
                    navController.navigate(Screen.Register.route)
                }
            )
        }

        // ── Register ─────────────────────────────────────────────────────
        composable(Screen.Register.route) {
            RegisterScreen(
                nama                = nama.value,
                email               = email.value,
                password            = password.value,
                uiState             = uiState.value,
                onNamaChange        = authViewModel::onNamaChange,
                onEmailChange       = authViewModel::onEmailChange,
                onPasswordChange    = authViewModel::onPasswordChange,
                onRegisterClick     = { authViewModel.register() },
                onNavigateToLogin   = {
                    authViewModel.resetState()
                    navController.popBackStack()
                }
            )
        }

        // ── Dashboard ────────────────────────────────────────────────────
        composable(Screen.Dashboard.route) {
            DashboardScreen(
                profile          = profile.value,
                onLogoutClick    = {
                    authViewModel.logout()
                    navController.navigate(Screen.Login.route) {
                        popUpTo(Screen.Dashboard.route) { inclusive = true }
                    }
                },
                onPelangganClick = { navController.navigate(Screen.PelangganList.route) },
                onKasClick       = { navController.navigate(Screen.KasList.route) }
            )
        }

// Di dalam NavHost, tambahkan semua route kas:

        // ── KasList ──────────────────────────────────────────────────────
        composable(Screen.KasList.route) {
            val uiStateKas = kasViewModel.uiState.collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                kasViewModel.loadKas()
                kasViewModel.startRealtime()
            }

            KasListScreen(
                uiState          = uiStateKas.value,
                isAdmin          = isAdmin,
                onKasClick       = { kas ->
                    kasViewModel.selectKas(kas)
                    navController.navigate(Screen.KasDetail.route)
                },
                onTambahKasClick = {
                    kasViewModel.resetActionState()
                    navController.navigate(Screen.KasBuat.route)
                },
                onBackClick      = { navController.popBackStack() }
            )
        }

        // ── KasDetail ────────────────────────────────────────────────────
        composable(Screen.KasDetail.route) {
            val selectedKas = kasViewModel.selectedKas.collectAsStateWithLifecycle()

            selectedKas.value?.let { kas ->
                KasDetailScreen(
                    kas                = kas,
                    isAdmin            = isAdmin,
                    onEditClick        = {
                        kasViewModel.prepareEditForm(kas)
                        kasViewModel.resetActionState()
                        navController.navigate(Screen.KasEdit.route)
                    },
                    onTambahSaldoClick = {
                        kasViewModel.resetActionState()
                        navController.navigate(Screen.KasTambah.route)
                    },
                    onKurangSaldoClick = {
                        kasViewModel.resetActionState()
                        navController.navigate(Screen.KasKurang.route)
                    },
                    onLihatLogClick    = {
                        kasViewModel.loadAllKasLog()
                        navController.navigate(Screen.KasLog.route)
                    },
                    onBackClick        = { navController.popBackStack() }
                )
            }
        }

// ── KasBuat ────────────────────────────────────────────────────────────
        composable(Screen.KasBuat.route) {
            val inputNama   = kasViewModel.inputNama.collectAsStateWithLifecycle()
            val inputSaldo  = kasViewModel.inputSaldoAwal.collectAsStateWithLifecycle()
            val actionState = kasViewModel.actionState.collectAsStateWithLifecycle()

            KasBuatScreen(
                inputNama         = inputNama.value,
                inputSaldoAwal    = inputSaldo.value,
                actionState       = actionState.value,
                onNamaChange      = kasViewModel::onInputNamaChange,
                onSaldoAwalChange = kasViewModel::onInputSaldoAwalChange,
                onSimpanClick     = { kasViewModel.buatKas() },
                onBackClick       = { navController.popBackStack() }
            )
        }

// ── KasEdit ────────────────────────────────────────────────────────────
        composable(Screen.KasEdit.route) {
            val selectedKas  = kasViewModel.selectedKas.collectAsStateWithLifecycle()
            val editNama     = kasViewModel.editNama.collectAsStateWithLifecycle()
            val editIsActive = kasViewModel.editIsActive.collectAsStateWithLifecycle()
            val actionState  = kasViewModel.actionState.collectAsStateWithLifecycle()

            selectedKas.value?.let { kas ->
                KasEditScreen(
                    kasId            = kas.id,
                    editNama         = editNama.value,
                    editIsActive     = editIsActive.value,
                    actionState      = actionState.value,
                    onNamaChange     = kasViewModel::onEditNamaChange,
                    onIsActiveChange = kasViewModel::onEditIsActiveChange,
                    onSimpanClick    = { kasViewModel.updateKas(kas.id) },
                    onBackClick      = { navController.popBackStack() }
                )
            }
        }


// ── KasTambah Saldo ────────────────────────────────────────────────────
        composable(Screen.KasTambah.route) {
            val selectedKas    = kasViewModel.selectedKas.collectAsStateWithLifecycle()
            val inputJumlah    = kasViewModel.inputJumlah.collectAsStateWithLifecycle()
            val inputKet       = kasViewModel.inputKeterangan.collectAsStateWithLifecycle()
            val actionState    = kasViewModel.actionState.collectAsStateWithLifecycle()

            selectedKas.value?.let { kas ->
                KasTransaksiScreen(
                    kas                = kas,
                    isTambah           = true,
                    inputJumlah        = inputJumlah.value,
                    inputKeterangan    = inputKet.value,
                    actionState        = actionState.value,
                    onJumlahChange     = kasViewModel::onInputJumlahChange,
                    onKeteranganChange = kasViewModel::onInputKeteranganChange,
                    onSimpanClick      = { kasViewModel.transaksiManual(kas.id, true) },
                    onBackClick        = { navController.popBackStack() }
                )
            }
        }

        // ── KasKurang Saldo ──────────────────────────────────────────────
        composable(Screen.KasKurang.route) {
            val selectedKas    = kasViewModel.selectedKas.collectAsStateWithLifecycle()
            val inputJumlah    = kasViewModel.inputJumlah.collectAsStateWithLifecycle()
            val inputKet       = kasViewModel.inputKeterangan.collectAsStateWithLifecycle()
            val actionState    = kasViewModel.actionState.collectAsStateWithLifecycle()

            selectedKas.value?.let { kas ->
                KasTransaksiScreen(
                    kas                = kas,
                    isTambah           = false,
                    inputJumlah        = inputJumlah.value,
                    inputKeterangan    = inputKet.value,
                    actionState        = actionState.value,
                    onJumlahChange     = kasViewModel::onInputJumlahChange,
                    onKeteranganChange = kasViewModel::onInputKeteranganChange,
                    onSimpanClick      = { kasViewModel.transaksiManual(kas.id, false) },
                    onBackClick        = { navController.popBackStack() }
                )
            }
        }

        // ── KasLog ───────────────────────────────────────────────────────
        composable(Screen.KasLog.route) {
            val logState    = kasViewModel.logState.collectAsStateWithLifecycle()

            KasLogScreen(
                logState    = logState.value,
                onBackClick = { navController.popBackStack() }
            )
        }


        composable(Screen.PelangganList.route) {
            val pelangganUiState = pelangganViewModel.uiState
                .collectAsStateWithLifecycle()

            LaunchedEffect(Unit) {
                pelangganViewModel.loadPelanggan()
                pelangganViewModel.startRealtime()
            }

            PelangganListScreen(
                uiState          = pelangganUiState.value,
                onPelangganClick = { p ->
                    pelangganViewModel.selectPelanggan(p)
                    navController.navigate(Screen.PelangganDetail.route)
                },
                onTambahClick    = {
                    pelangganViewModel.resetActionState()
                    navController.navigate(Screen.PelangganTambah.route)
                },
                onLogClick       = {
                    pelangganViewModel.loadAllPelangganLog()
                    navController.navigate(Screen.PelangganLog.route)
                },
                onBackClick      = { navController.popBackStack() }
            )
        }

        // ── Pelanggan Detail ──────────────────────────────────────────────
        composable(Screen.PelangganDetail.route) {
            val selected = pelangganViewModel.selectedPelanggan
                .collectAsStateWithLifecycle()

            selected.value?.let { p ->
                PelangganDetailScreen(
                    pelanggan   = p,
                    onEditClick = {
                        pelangganViewModel.prepareEditForm(p)
                        pelangganViewModel.resetActionState()
                        navController.navigate(Screen.PelangganEdit.route)
                    },
                    onBackClick = { navController.popBackStack() }
                )
            }
        }

        // ── Pelanggan Tambah ──────────────────────────────────────────────
        composable(Screen.PelangganTambah.route) {
            val inputNama     = pelangganViewModel.inputNama
                .collectAsStateWithLifecycle()
            val inputNoTelp   = pelangganViewModel.inputNoTelp
                .collectAsStateWithLifecycle()
            val inputIsActive = pelangganViewModel.inputIsActive
                .collectAsStateWithLifecycle()
            val actionState   = pelangganViewModel.actionState
                .collectAsStateWithLifecycle()

            PelangganTambahScreen(
                inputNama        = inputNama.value,
                inputNoTelp      = inputNoTelp.value,
                inputIsActive    = inputIsActive.value,
                actionState      = actionState.value,
                onNamaChange     = pelangganViewModel::onInputNamaChange,
                onNoTelpChange   = pelangganViewModel::onInputNoTelpChange,
                onIsActiveChange = pelangganViewModel::onInputIsActiveChange,
                onSimpanClick    = { pelangganViewModel.tambahPelanggan() },
                onBackClick      = { navController.popBackStack() }
            )
        }

        // ── Pelanggan Edit ────────────────────────────────────────────────
        composable(Screen.PelangganEdit.route) {
            val selected     = pelangganViewModel.selectedPelanggan
                .collectAsStateWithLifecycle()
            val editNama     = pelangganViewModel.editNama
                .collectAsStateWithLifecycle()
            val editNoTelp   = pelangganViewModel.editNoTelp
                .collectAsStateWithLifecycle()
            val editIsActive = pelangganViewModel.editIsActive
                .collectAsStateWithLifecycle()
            val actionState  = pelangganViewModel.actionState
                .collectAsStateWithLifecycle()

            selected.value?.let { p ->
                PelangganEditScreen(
                    pelangganId      = p.id,
                    editNama         = editNama.value,
                    editNoTelp       = editNoTelp.value,
                    editIsActive     = editIsActive.value,
                    actionState      = actionState.value,
                    onNamaChange     = pelangganViewModel::onEditNamaChange,
                    onNoTelpChange   = pelangganViewModel::onEditNoTelpChange,
                    onIsActiveChange = pelangganViewModel::onEditIsActiveChange,
                    onSimpanClick    = { pelangganViewModel.updatePelanggan(p.id) },
                    onBackClick      = { navController.popBackStack() }
                )
            }
        }

        // ── Pelanggan Log ─────────────────────────────────────────────────
        composable(Screen.PelangganLog.route) {
            val logState = pelangganViewModel.logState
                .collectAsStateWithLifecycle()

            PelangganLogScreen(
                logState    = logState.value,
                onBackClick = { navController.popBackStack() }
            )
        }


    }
}
