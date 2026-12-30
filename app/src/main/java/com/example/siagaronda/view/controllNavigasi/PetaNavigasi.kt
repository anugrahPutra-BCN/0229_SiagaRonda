package com.example.siagaronda.view.controllNavigasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.Roles
import com.example.siagaronda.repositori.Session
import com.example.siagaronda.view.BerandaScreen
import com.example.siagaronda.view.LoginScreen
import com.example.siagaronda.view.ProfilScreen
import com.example.siagaronda.view.JadwalDetailScreen
import com.example.siagaronda.view.JadwalFormScreen
import com.example.siagaronda.view.JadwalListScreen
import com.example.siagaronda.view.KehadiranDetailScreen
import com.example.siagaronda.view.KehadiranFormScreen
import com.example.siagaronda.view.KehadiranJadwalScreen
import com.example.siagaronda.view.KehadiranListScreen
import com.example.siagaronda.view.CatatanDetailScreen
import com.example.siagaronda.view.CatatanFormScreen
import com.example.siagaronda.view.CatatanListScreen
import com.example.siagaronda.view.RekapScreen
import com.example.siagaronda.view.TukarDetailScreen
import com.example.siagaronda.view.TukarFormScreen
import com.example.siagaronda.view.TukarListScreen
import com.example.siagaronda.view.WargaDetailScreen
import com.example.siagaronda.view.WargaFormScreen
import com.example.siagaronda.view.WargaListScreen

object Routes {
    const val LOGIN = "login"
    const val BERANDA = "beranda"
    const val JADWAL = "jadwal"
    const val KEHADIRAN = "kehadiran"
    const val CATATAN = "catatan"
    const val TUKAR = "tukar"
    const val REKAP = "rekap"
    const val PROFIL = "profil"
    const val WARGA_LIST = "warga/list"
    const val WARGA_DETAIL = "warga/detail/{id}"
    const val WARGA_ADD = "warga/add"
    const val WARGA_EDIT = "warga/edit/{id}"
    const val JADWAL_DETAIL = "jadwal/detail/{id}"
    const val JADWAL_ADD = "jadwal/add"
    const val JADWAL_EDIT = "jadwal/edit/{id}"
    const val KEHADIRAN_DETAIL = "kehadiran/detail/{id}?jadwalId={jadwalId}"
    const val KEHADIRAN_JADWAL = "kehadiran/jadwal/{jadwalId}"
    const val KEHADIRAN_ADD = "kehadiran/add?jadwalId={jadwalId}&userId={userId}"
    const val KEHADIRAN_EDIT = "kehadiran/edit/{id}?jadwalId={jadwalId}"
    const val TUKAR_DETAIL = "tukar/detail/{id}"
    const val TUKAR_ADD = "tukar/add?jadwalId={jadwalId}"
    const val TUKAR_EDIT = "tukar/edit/{id}"
    const val CATATAN_DETAIL = "catatan/detail/{id}"
    const val CATATAN_ADD = "catatan/add"
    const val CATATAN_EDIT = "catatan/edit/{id}"

    fun wargaDetail(id: Long) = "warga/detail/$id"
    fun wargaEdit(id: Long) = "warga/edit/$id"
    fun jadwalDetail(id: Long) = "jadwal/detail/$id"
    fun jadwalEdit(id: Long) = "jadwal/edit/$id"
    fun kehadiranDetail(id: Long, jadwalId: Long) = "kehadiran/detail/$id?jadwalId=$jadwalId"
    fun kehadiranJadwal(jadwalId: Long) = "kehadiran/jadwal/$jadwalId"
    fun kehadiranAdd(jadwalId: Long, userId: Long = 0L) =
        "kehadiran/add?jadwalId=$jadwalId&userId=$userId"
    fun kehadiranEdit(id: Long, jadwalId: Long) = "kehadiran/edit/$id?jadwalId=$jadwalId"
    fun tukarDetail(id: Long) = "tukar/detail/$id"
    fun tukarAdd(jadwalId: Long) = "tukar/add?jadwalId=$jadwalId"
    fun tukarEdit(id: Long) = "tukar/edit/$id"
    fun catatanDetail(id: Long) = "catatan/detail/$id"
    fun catatanEdit(id: Long) = "catatan/edit/$id"
}

private sealed interface SessionUiState {
    data object Loading : SessionUiState
    data object LoggedOut : SessionUiState
    data class LoggedIn(val session: Session) : SessionUiState
}

@Composable
fun AppNavHost(container: AppContainer) {
    val navController = rememberNavController()

    val sessionUiState by produceState<SessionUiState>(
        initialValue = SessionUiState.Loading,
        container.tokenStore
    ) {
        container.tokenStore.sessionFlow.collect { session ->
            value = if (session == null) {
                SessionUiState.LoggedOut
            } else {
                SessionUiState.LoggedIn(session)
            }
        }
    }

    var startDestination by remember { mutableStateOf<String?>(null) }

    LaunchedEffect(sessionUiState) {
        val state = sessionUiState
        if (startDestination == null && state !is SessionUiState.Loading) {
            startDestination =
                if (state is SessionUiState.LoggedIn) Routes.BERANDA else Routes.LOGIN
        }
    }

    val start = startDestination
    if (start == null) {
        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.Center
        ) {
            CircularProgressIndicator()
            Text(text = stringResource(R.string.loading_text))
        }
        return
    }

    LaunchedEffect(sessionUiState) {
        val currentRoute = navController.currentDestination?.route
        when (sessionUiState) {
            is SessionUiState.LoggedIn -> {
                if (currentRoute == Routes.LOGIN) {
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            }
            SessionUiState.LoggedOut -> {
                if (currentRoute != Routes.LOGIN) {
                    navController.navigate(Routes.LOGIN) {
                        popUpTo(navController.graph.id) { inclusive = true }
                    }
                }
            }
            SessionUiState.Loading -> Unit
        }
    }

    val isKetuaNow =
        (sessionUiState as? SessionUiState.LoggedIn)?.session?.role == Roles.KETUA_RT
    val currentUserId =
        (sessionUiState as? SessionUiState.LoggedIn)?.session?.userId ?: 0L

    // Navigasi tab bawah: Beranda selalu di dasar back stack, tab lain singleTop.
    // Id semantik tab sesuai BottomBar: 1 = Jadwal, 2 = Kehadiran, 3 = Catatan,
    // 4 = Profil, 5 = Warga dan 7 = Rekap (hanya Ketua RT), 6 = Tukar (semua role).
    val navigateTab: (Int) -> Unit = { index ->
        val route = when (index) {
            1 -> Routes.JADWAL
            2 -> Routes.KEHADIRAN
            3 -> Routes.CATATAN
            4 -> Routes.PROFIL
            5 -> Routes.WARGA_LIST
            6 -> Routes.TUKAR
            7 -> Routes.REKAP
            else -> Routes.BERANDA
        }
        // Tab Warga/Rekap hanya untuk Ketua RT; jaga juga di sini agar
        // tidak bisa dibuka lewat state tersimpan.
        val tabTidakSesuaiPeran = (index == 5 && !isKetuaNow) ||
            (index == 7 && !isKetuaNow)
        if (!tabTidakSesuaiPeran) {
            navController.navigate(route) {
                // Tanpa saveState/restoreState: layar yang dibuka dari kartu
                // Profil (Tukar untuk Ketua, Rekap) ikut tersimpan sebagai
                // bagian segmen Profil, sehingga ketuk tab Profil berikutnya
                // malah memulihkan layar itu di puncak, bukan halaman Profil.
                popUpTo(Routes.BERANDA)
                launchSingleTop = true
            }
        }
    }

    NavHost(navController = navController, startDestination = start) {
        composable(Routes.LOGIN) {
            LoginScreen(
                container = container,
                onLoginSuccess = {
                    navController.navigate(Routes.BERANDA) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                }
            )
        }
        composable(Routes.BERANDA) {
            BerandaScreen(
                container = container,
                onNavigateTab = navigateTab
            )
        }
        composable(Routes.JADWAL) {
            JadwalListScreen(
                container = container,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onNavigateTab = navigateTab,
                onOpenDetail = { id ->
                    navController.navigate(Routes.jadwalDetail(id))
                },
                onAdd = {
                    navController.navigate(Routes.JADWAL_ADD)
                }
            )
        }
        composable(
            route = Routes.JADWAL_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val jadwalId = entry.arguments?.getLong("id") ?: 0L
            JadwalDetailScreen(
                container = container,
                jadwalId = jadwalId,
                isKetua = isKetuaNow,
                currentUserId = currentUserId,
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Routes.jadwalEdit(id))
                },
                onAjukanTukar = { id ->
                    navController.navigate(Routes.tukarAdd(id))
                },
                onDeleted = {
                    navController.popBackStack(Routes.JADWAL, false)
                }
            )
        }
        composable(Routes.JADWAL_ADD) {
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                JadwalFormScreen(
                    container = container,
                    jadwalId = null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.JADWAL_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val jadwalId = entry.arguments?.getLong("id") ?: 0L
                JadwalFormScreen(
                    container = container,
                    jadwalId = jadwalId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.KEHADIRAN) {
            KehadiranListScreen(
                container = container,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onNavigateTab = navigateTab,
                onOpenDetail = { id, jadwalId ->
                    navController.navigate(Routes.kehadiranDetail(id, jadwalId))
                },
                onOpenJadwal = { jadwalId ->
                    navController.navigate(Routes.kehadiranJadwal(jadwalId))
                },
                onAdd = {
                    navController.navigate(Routes.kehadiranAdd(0L))
                }
            )
        }
        composable(
            route = Routes.KEHADIRAN_JADWAL,
            arguments = listOf(navArgument("jadwalId") { type = NavType.LongType })
        ) { entry ->
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val jadwalId = entry.arguments?.getLong("jadwalId") ?: 0L
                KehadiranJadwalScreen(
                    container = container,
                    jadwalId = jadwalId,
                    onBack = { navController.popBackStack() },
                    onOpenRecord = { id, jId ->
                        navController.navigate(Routes.kehadiranDetail(id, jId))
                    },
                    onCatat = { jId, userId ->
                        navController.navigate(Routes.kehadiranAdd(jId, userId))
                    }
                )
            }
        }
        composable(
            route = Routes.KEHADIRAN_DETAIL,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("jadwalId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            val kehadiranId = entry.arguments?.getLong("id") ?: 0L
            val jadwalId = entry.arguments?.getLong("jadwalId") ?: 0L
            KehadiranDetailScreen(
                container = container,
                kehadiranId = kehadiranId,
                jadwalId = jadwalId,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onEdit = { id, jId ->
                    navController.navigate(Routes.kehadiranEdit(id, jId))
                },
                onDeleted = {
                    navController.popBackStack(Routes.KEHADIRAN, false)
                }
            )
        }
        composable(
            route = Routes.KEHADIRAN_ADD,
            arguments = listOf(
                navArgument("jadwalId") {
                    type = NavType.LongType
                    defaultValue = 0L
                },
                navArgument("userId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val jadwalId = entry.arguments?.getLong("jadwalId") ?: 0L
                val userId = entry.arguments?.getLong("userId") ?: 0L
                KehadiranFormScreen(
                    container = container,
                    kehadiranId = null,
                    jadwalIdAwal = jadwalId,
                    userIdAwal = userId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.KEHADIRAN_EDIT,
            arguments = listOf(
                navArgument("id") { type = NavType.LongType },
                navArgument("jadwalId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val kehadiranId = entry.arguments?.getLong("id") ?: 0L
                val jadwalId = entry.arguments?.getLong("jadwalId") ?: 0L
                KehadiranFormScreen(
                    container = container,
                    kehadiranId = kehadiranId,
                    jadwalIdAwal = jadwalId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.REKAP) {
            // Rekap dan ekspor CSV khusus Ketua RT (FR-REK-06), dijaga di
            // rute dan ditegakkan ulang oleh backend.
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                RekapScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onNavigateTab = navigateTab
                )
            }
        }
        composable(Routes.TUKAR) {
            TukarListScreen(
                container = container,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onNavigateTab = navigateTab,
                onOpenDetail = { id ->
                    navController.navigate(Routes.tukarDetail(id))
                },
                onAdd = {
                    navController.navigate(Routes.tukarAdd(0L))
                }
            )
        }
        composable(
            route = Routes.TUKAR_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val tukarId = entry.arguments?.getLong("id") ?: 0L
            TukarDetailScreen(
                container = container,
                tukarId = tukarId,
                currentUserId = currentUserId,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Routes.tukarEdit(id))
                },
                onDone = {
                    navController.popBackStack(Routes.TUKAR, false)
                }
            )
        }
        composable(
            route = Routes.TUKAR_ADD,
            arguments = listOf(
                navArgument("jadwalId") {
                    type = NavType.LongType
                    defaultValue = 0L
                }
            )
        ) { entry ->
            // Membuat pengajuan adalah wewenang Warga pengaju (FR-TKG-08).
            if (isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val jadwalId = entry.arguments?.getLong("jadwalId") ?: 0L
                TukarFormScreen(
                    container = container,
                    tukarId = null,
                    jadwalIdAwal = jadwalId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.TUKAR_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            if (isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val tukarId = entry.arguments?.getLong("id") ?: 0L
                TukarFormScreen(
                    container = container,
                    tukarId = tukarId,
                    jadwalIdAwal = 0L,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.CATATAN) {
            CatatanListScreen(
                container = container,
                isKetua = isKetuaNow,
                onBack = { navController.popBackStack() },
                onNavigateTab = navigateTab,
                onOpenDetail = { id ->
                    navController.navigate(Routes.catatanDetail(id))
                },
                onAdd = {
                    navController.navigate(Routes.CATATAN_ADD)
                }
            )
        }
        composable(
            route = Routes.CATATAN_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val catatanId = entry.arguments?.getLong("id") ?: 0L
            CatatanDetailScreen(
                container = container,
                catatanId = catatanId,
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Routes.catatanEdit(id))
                },
                onDeleted = {
                    navController.popBackStack(Routes.CATATAN, false)
                }
            )
        }
        composable(Routes.CATATAN_ADD) {
            // Membuat catatan adalah wewenang Warga pemilik (FR-CKJ-09);
            // Ketua RT hanya memantau (FR-CKJ-10), jadi rute dijaga juga di sini.
            if (isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                CatatanFormScreen(
                    container = container,
                    catatanId = null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.CATATAN_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            if (isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val catatanId = entry.arguments?.getLong("id") ?: 0L
                CatatanFormScreen(
                    container = container,
                    catatanId = catatanId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(Routes.PROFIL) {
            ProfilScreen(
                container = container,
                onNavigateTab = navigateTab
            )
        }
        composable(Routes.WARGA_LIST) {
            // Manajemen Warga khusus Ketua RT (FR-WRG-06), dijaga di rute
            // seperti detail/tambah/ubahnya, bukan hanya disembunyikan.
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                WargaListScreen(
                    container = container,
                    onBack = { navController.popBackStack() },
                    onOpenDetail = { id ->
                        navController.navigate(Routes.wargaDetail(id))
                    },
                    onAdd = {
                        navController.navigate(Routes.WARGA_ADD)
                    },
                    isKetua = isKetuaNow,
                    onNavigateTab = navigateTab
                )
            }
        }
        composable(
            route = Routes.WARGA_DETAIL,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            val isKetuaRt = (sessionUiState as? SessionUiState.LoggedIn)
                ?.session?.role == Roles.KETUA_RT
            if (!isKetuaRt) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val wargaId = entry.arguments?.getLong("id") ?: 0L
                WargaDetailScreen(
                    container = container,
                    wargaId = wargaId,
                    onBack = { navController.popBackStack() },
                    onEdit = { id ->
                        navController.navigate(Routes.wargaEdit(id))
                    },
                    onDeleted = {
                        navController.popBackStack(Routes.WARGA_LIST, false)
                    }
                )
            }
        }
        composable(Routes.WARGA_ADD) {
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                WargaFormScreen(
                    container = container,
                    wargaId = null,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
        composable(
            route = Routes.WARGA_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.LongType })
        ) { entry ->
            if (!isKetuaNow) {
                LaunchedEffect(Unit) { navController.popBackStack() }
            } else {
                val wargaId = entry.arguments?.getLong("id") ?: 0L
                WargaFormScreen(
                    container = container,
                    wargaId = wargaId,
                    onBack = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() }
                )
            }
        }
    }
}
