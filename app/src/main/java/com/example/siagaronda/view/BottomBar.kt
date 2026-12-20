package com.example.siagaronda.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Home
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
 * Navbar bawah utama aplikasi (NavigationBar Material 3).
 * Ketiga tab selalu tampil; tab Warga dibatasi role di pemanggilnya.
 * selectedTab: 0 = Beranda, 1 = Warga, 2 = Profil.
 */
@Composable
fun bottomBar(
    selectedTab: Int,
    onBerandaClick: () -> Unit,
    onProfilClick: (() -> Unit)? = null,
    onWargaClick: (() -> Unit)? = null,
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
        modifier = modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.navbar_height)),
        containerColor = MaterialTheme.colorScheme.surface,
        contentColor = MaterialTheme.colorScheme.onSurface,
        tonalElevation = dimensionResource(R.dimen.card_elevation)
    ) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = onBerandaClick,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Home,
                    contentDescription = stringResource(R.string.nav_cd_beranda)
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_beranda))
            },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = { onWargaClick?.invoke() },
            enabled = onWargaClick != null,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Groups,
                    contentDescription = stringResource(R.string.nav_cd_warga)
                )
            },
            label = {
                Text(text = stringResource(R.string.warga_title))
            },
            colors = itemColors
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = { onProfilClick?.invoke() },
            enabled = onProfilClick != null,
            icon = {
                Icon(
                    imageVector = Icons.Filled.Person,
                    contentDescription = stringResource(R.string.nav_cd_profil)
                )
            },
            label = {
                Text(text = stringResource(R.string.nav_profil))
            },
            colors = itemColors
        )
    }
}
