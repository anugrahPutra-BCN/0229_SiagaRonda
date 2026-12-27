package com.example.siagaronda.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import com.example.siagaronda.R

/**
 * Navbar bawah utama aplikasi (NavigationBar Material 3, lima tujuan).
 * Tab tengah menyesuaikan peran: Ketua RT melihat Warga, warga melihat Kehadiran.
 * selectedTab: 0 = Beranda, 1 = Jadwal, 2 = Warga/Kehadiran, 3 = Catatan, 4 = Profil.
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

    NavigationBar(
        modifier = modifier.fillMaxWidth(),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = dimensionResource(R.dimen.card_elevation)
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onNavigateTab(0) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = stringResource(R.string.nav_cd_beranda)
                )
            },
            label = { Text(text = stringResource(R.string.nav_beranda)) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onNavigateTab(1) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.CalendarMonth,
                    contentDescription = stringResource(R.string.nav_cd_jadwal)
                )
            },
            label = { Text(text = stringResource(R.string.nav_jadwal)) },
            colors = itemColors
        )
        if (isKetua) {
            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { onNavigateTab(2) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.Groups,
                        contentDescription = stringResource(R.string.nav_cd_warga)
                    )
                },
                label = { Text(text = stringResource(R.string.nav_warga)) },
                colors = itemColors
            )
        } else {
            NavigationBarItem(
                selected = selectedTab == 2,
                onClick = { onNavigateTab(2) },
                icon = {
                    Icon(
                        imageVector = Icons.Filled.HowToReg,
                        contentDescription = stringResource(R.string.nav_cd_kehadiran)
                    )
                },
                label = { Text(text = stringResource(R.string.nav_kehadiran)) },
                colors = itemColors
            )
        }
        NavigationBarItem(
            selected = selectedTab == 3,
            onClick = { onNavigateTab(3) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Description,
                    contentDescription = stringResource(R.string.nav_cd_catatan)
                )
            },
            label = { Text(text = stringResource(R.string.nav_catatan)) },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == 4,
            onClick = { onNavigateTab(4) },
            icon = {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.nav_cd_profil)
                )
            },
            label = { Text(text = stringResource(R.string.nav_profil)) },
            colors = itemColors
        )
    }
}
