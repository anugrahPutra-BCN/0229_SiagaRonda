package com.example.siagaronda.view.controllNavigasi

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.HowToReg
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
import com.example.siagaronda.view.SegeraHadirScreen
import com.example.siagaronda.view.WargaDetailScreen
import com.example.siagaronda.view.WargaFormScreen
import com.example.siagaronda.view.WargaListScreen

object Routes {
    const val LOGIN = "login"
    const val BERANDA = "beranda"
    const val JADWAL = "jadwal"
    const val KEHADIRAN = "kehadiran"
    const val CATATAN = "catatan"
    const val PROFIL = "profil"
    const val WARGA_LIST = "warga/list"
    const val WARGA_DETAIL = "warga/detail/{id}"
    const val WARGA_ADD = "warga/add"
    const val WARGA_EDIT = "warga/edit/{id}"
    const val JADWAL_DETAIL = "jadwal/detail/{id}"
    const val JADWAL_ADD = "jadwal/add"
    const val JADWAL_EDIT = "jadwal/edit/{id}"

    fun wargaDetail(id: Long) = "warga/detail/$id"
    fun wargaEdit(id: Long) = "warga/edit/$id"
    fun jadwalDetail(id: Long) = "jadwal/detail/$id"
    fun jadwalEdit(id: Long) = "jadwal/edit/$id"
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

    // Navigasi tab bawah: Beranda selalu di dasar back stack, tab lain singleTop.
    // Id semantik tab sesuai BottomBar: 1 = Jadwal, 2 = Kehadiran, 3 = Catatan,
    // 4 = Profil, 5 = Warga (hanya dirender untuk Ketua RT).
    val navigateTab: (Int) -> Unit = { index ->
        val route = when (index) {
            1 -> Routes.JADWAL
            2 -> Routes.KEHADIRAN
            3 -> Routes.CATATAN
            4 -> Routes.PROFIL
            5 -> Routes.WARGA_LIST
            else -> Routes.BERANDA
        }
        navController.navigate(route) {
            popUpTo(Routes.BERANDA) { saveState = true }
            launchSingleTop = true
            restoreState = true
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
                onBack = { navController.popBackStack() },
                onEdit = { id ->
                    navController.navigate(Routes.jadwalEdit(id))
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
            SegeraHadirScreen(
                titleRes = R.string.menu_kehadiran_title,
                bodyRes = R.string.segera_body,
                icon = Icons.Filled.HowToReg,
                selectedTab = 2,
                isKetua = isKetuaNow,
                onNavigateTab = navigateTab
            )
        }
        composable(Routes.CATATAN) {
            SegeraHadirScreen(
                titleRes = R.string.menu_catatan_title,
                bodyRes = R.string.segera_body,
                icon = Icons.Filled.Description,
                selectedTab = 3,
                isKetua = isKetuaNow,
                onNavigateTab = navigateTab
            )
        }
        composable(Routes.PROFIL) {
            ProfilScreen(
                container = container,
                onNavigateTab = navigateTab
            )
        }
        composable(Routes.WARGA_LIST) {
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
