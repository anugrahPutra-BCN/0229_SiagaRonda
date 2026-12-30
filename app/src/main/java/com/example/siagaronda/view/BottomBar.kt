package com.example.siagaronda.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import com.example.siagaronda.R

/** Satu tujuan navbar: ikon, label, dan id semantik tabnya. */
private data class NavDestination(
    val tab: Int,
    val icon: ImageVector,
    val labelRes: Int,
    val contentDescriptionRes: Int
)

/**
 * Navbar bawah utama aplikasi (NavigationBar Material 3).
 * Urutan untuk Ketua RT: Beranda, Warga, Jadwal, Kehadiran, Tukar, Rekap, Catatan, Profil.
 * Urutan untuk Warga: Beranda, Jadwal, Kehadiran, Tukar, Catatan, Profil.
 * (Manajemen Warga dan Rekap hanya untuk Ketua RT; tab Tukar tampil
 * untuk kedua role — Ketua memantau, Warga mengajukan/memutuskan.)
 * Id semantik tab: 0 = Beranda, 5 = Warga, 1 = Jadwal,
 * 2 = Kehadiran, 7 = Rekap, 6 = Tukar, 3 = Catatan, 4 = Profil.
 */
@Composable
fun bottomBar(
    selectedTab: Int,
    isKetua: Boolean,
    onNavigateTab: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val itemColors = NavigationBarItemDefaults.colors(
        selectedIconColor = MaterialTheme.colorScheme.onPrimaryContainer,
        selectedTextColor = MaterialTheme.colorScheme.onPrimaryContainer,
        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
        unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
        unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant
    )

    val destinations = buildList {
        add(
            NavDestination(
                tab = 0,
                icon = Icons.Filled.Home,
                labelRes = R.string.nav_beranda,
                contentDescriptionRes = R.string.nav_cd_beranda
            )
        )
        if (isKetua) {
            add(
                NavDestination(
                    tab = 5,
                    icon = Icons.Filled.Groups,
                    labelRes = R.string.nav_warga,
                    contentDescriptionRes = R.string.nav_cd_warga
                )
            )
        }
        add(
            NavDestination(
                tab = 1,
                icon = Icons.Filled.CalendarMonth,
                labelRes = R.string.nav_jadwal,
                contentDescriptionRes = R.string.nav_cd_jadwal
            )
        )
        add(
            NavDestination(
                tab = 2,
                icon = Icons.Filled.HowToReg,
                labelRes = R.string.nav_kehadiran,
                contentDescriptionRes = R.string.nav_cd_kehadiran
            )
        )
        add(
            NavDestination(
                tab = 6,
                icon = Icons.Filled.SwapHoriz,
                labelRes = R.string.nav_tukar,
                contentDescriptionRes = R.string.nav_cd_tukar
            )
        )
        if (isKetua) {
            add(
                NavDestination(
                    tab = 7,
                    icon = Icons.Filled.Assessment,
                    labelRes = R.string.nav_rekap,
                    contentDescriptionRes = R.string.nav_cd_rekap
                )
            )
        }
        add(
            NavDestination(
                tab = 3,
                icon = Icons.Filled.Description,
                labelRes = R.string.nav_catatan,
                contentDescriptionRes = R.string.nav_cd_catatan
            )
        )
        add(
            NavDestination(
                tab = 4,
                icon = Icons.Filled.Person,
                labelRes = R.string.nav_profil,
                contentDescriptionRes = R.string.nav_cd_profil
            )
        )
    }

    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = dimensionResource(R.dimen.card_elevation)
    ) {
        destinations.forEach { destination ->
            NavigationBarItem(
                selected = selectedTab == destination.tab,
                onClick = { onNavigateTab(destination.tab) },
                icon = {
                    Icon(
                        imageVector = destination.icon,
                        contentDescription = stringResource(destination.contentDescriptionRes)
                    )
                },
                label = {
                    Text(
                        text = stringResource(destination.labelRes),
                        style = MaterialTheme.typography.labelSmall,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                },
                colors = itemColors
            )
        }
    }
}
