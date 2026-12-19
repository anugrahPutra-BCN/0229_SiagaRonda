package com.example.siagaronda.view

import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.Roles
import com.example.siagaronda.viewmodel.BerandaViewModel

private data class MenuEntry(
    @StringRes val titleRes: Int,
    @StringRes val subtitleRes: Int,
    val icon: ImageVector,
    val enabled: Boolean,
    val onClick: () -> Unit
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BerandaScreen(
    container: AppContainer,
    onOpenWarga: () -> Unit,
    onOpenProfil: () -> Unit
) {
    val viewModel: BerandaViewModel = viewModel(factory = BerandaViewModel.factory(container))
    val session by viewModel.session.collectAsStateWithLifecycle(initialValue = null)
    val isLoggingOut by viewModel.isLoggingOut.collectAsStateWithLifecycle()
    var showLogoutDialog by remember { mutableStateOf(false) }

    val isKetua = session?.role == Roles.KETUA_RT

    val menus = listOf(
        MenuEntry(R.string.menu_warga_title, R.string.menu_warga_subtitle, Icons.Filled.Groups, isKetua, onOpenWarga),
        MenuEntry(R.string.menu_jadwal_title, R.string.menu_jadwal_subtitle, Icons.Filled.CalendarMonth, false) {},
        MenuEntry(R.string.menu_kehadiran_title, R.string.menu_kehadiran_subtitle, Icons.Filled.HowToReg, false) {},
        MenuEntry(R.string.menu_tukar_title, R.string.menu_tukar_subtitle, Icons.Filled.SwapHoriz, false) {},
        MenuEntry(R.string.menu_catatan_title, R.string.menu_catatan_subtitle, Icons.Filled.PhotoCamera, false) {},
        MenuEntry(R.string.menu_rekap_title, R.string.menu_rekap_subtitle, Icons.Filled.Assessment, false) {}
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.beranda_title)) },
                actions = {
                    TextButton(
                        onClick = { showLogoutDialog = true },
                        enabled = !isLoggingOut
                    ) {
                        Text(stringResource(R.string.logout_button))
                    }
                }
            )
        },
        bottomBar = {
            bottomBar(
                selectedTab = 0,
                onBerandaClick = {},
                onWargaClick = if (isKetua) onOpenWarga else null,
                onProfilClick = onOpenProfil
            )
        }
    ) { innerPadding ->
        LazyVerticalGrid(
            columns = GridCells.Fixed(3),
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentPadding = PaddingValues(dimensionResource(R.dimen.screen_padding)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
        ) {
            item(span = { GridItemSpan(3) }) {
                HeroHeader()
            }

            item(span = { GridItemSpan(3) }) {
                ProfileOverlapCard(
                    nama = session?.nama.orEmpty(),
                    username = session?.username.orEmpty(),
                    role = session?.role
                )
            }

            item(span = { GridItemSpan(3) }) {
                Column {
                    Text(
                        text = stringResource(R.string.beranda_section_menu),
                        style = MaterialTheme.typography.titleMedium
                    )
                    Text(
                        text = stringResource(
                            if (isKetua) {
                                R.string.menu_section_subtitle_ketua
                            } else {
                                R.string.menu_section_subtitle_warga
                            }
                        ),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            items(menus) { menu ->
                MenuTile(menu = menu)
            }

            item(span = { GridItemSpan(3) }) {
                Column(verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))) {
                    Text(
                        text = stringResource(R.string.beranda_news_title),
                        style = MaterialTheme.typography.titleSmall
                    )
                    ActivityBanner()
                }
            }
        }
    }

    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            title = { Text(stringResource(R.string.logout_dialog_title)) },
            text = { Text(stringResource(R.string.logout_dialog_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showLogoutDialog = false
                        viewModel.logout()
                    },
                    enabled = !isLoggingOut
                ) {
                    Text(stringResource(R.string.logout_button))
                }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

@Composable
private fun HeroHeader() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.hero_height))
            .clip(
                RoundedCornerShape(
                    bottomStart = dimensionResource(R.dimen.corner_radius_xl),
                    bottomEnd = dimensionResource(R.dimen.corner_radius_xl)
                )
            )
            .background(MaterialTheme.colorScheme.primary)
            .padding(dimensionResource(R.dimen.spacing_lg)),
        contentAlignment = Alignment.CenterStart
    ) {
        Column {
            Text(
                text = stringResource(R.string.beranda_hero_kicker),
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = stringResource(R.string.beranda_hero_title),
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onPrimary
            )
            Text(
                text = stringResource(R.string.beranda_hero_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
    }
}

@Composable
private fun ProfileOverlapCard(
    nama: String,
    username: String,
    role: String?
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .offset(y = -dimensionResource(R.dimen.profile_overlap)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.avatar_size_large))
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = nama.firstOrNull()?.uppercase().orEmpty(),
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onPrimaryContainer
                )
            }
            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = stringResource(R.string.greeting, nama),
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = username,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                Surface(
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = roleLabel(role),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(
                            horizontal = dimensionResource(R.dimen.spacing_sm),
                            vertical = dimensionResource(R.dimen.spacing_xxs)
                        )
                    )
                }
            }
        }
    }
}

@Composable
private fun MenuTile(menu: MenuEntry) {
    Card(
        onClick = menu.onClick,
        enabled = menu.enabled,
        modifier = Modifier
            .fillMaxWidth()
            .aspectRatio(1f),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(dimensionResource(R.dimen.spacing_xs)),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs), Alignment.CenterVertically)
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.avatar_size))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius)))
                    .background(
                        if (menu.enabled) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant
                        }
                    ),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = menu.icon,
                    contentDescription = stringResource(menu.titleRes),
                    tint = if (menu.enabled) {
                        MaterialTheme.colorScheme.onPrimaryContainer
                    } else {
                        MaterialTheme.colorScheme.onSurfaceVariant
                    },
                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                )
            }
            Text(
                text = stringResource(menu.titleRes),
                style = MaterialTheme.typography.labelMedium,
                maxLines = 2
            )
            Text(
                text = stringResource(
                    if (menu.enabled) R.string.menu_open else R.string.coming_soon
                ),
                style = MaterialTheme.typography.labelSmall,
                color = if (menu.enabled) {
                    MaterialTheme.colorScheme.primary
                } else {
                    MaterialTheme.colorScheme.tertiary
                }
            )
        }
    }
}

@Composable
private fun ActivityBanner() {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.news_card_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .padding(dimensionResource(R.dimen.card_padding))
            ) {
                Text(
                    text = stringResource(R.string.beranda_news_title),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = stringResource(R.string.beranda_news_subtitle),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Surface(
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(dimensionResource(R.dimen.spacing_sm))
            ) {
                Text(
                    text = stringResource(R.string.menu_open),
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.padding(
                        horizontal = dimensionResource(R.dimen.spacing_sm),
                        vertical = dimensionResource(R.dimen.spacing_xxs)
                    )
                )
            }
        }
    }
}

@Composable
private fun roleLabel(role: String?): String {
    return when (role) {
        Roles.KETUA_RT -> stringResource(R.string.role_ketua_rt)
        Roles.WARGA -> stringResource(R.string.role_warga)
        else -> role.orEmpty()
    }
}
