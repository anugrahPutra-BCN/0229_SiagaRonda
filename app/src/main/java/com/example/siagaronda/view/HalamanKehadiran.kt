package com.example.siagaronda.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KehadiranDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.KehadiranListViewModel

@Composable
fun KehadiranListScreen(
    container: AppContainer,
    isKetua: Boolean,
    onBack: () -> Unit,
    onNavigateTab: (Int) -> Unit,
    onOpenDetail: (Long, Long) -> Unit,
    onOpenJadwal: (Long) -> Unit,
    onAdd: () -> Unit
) {
    val viewModel: KehadiranListViewModel =
        viewModel(factory = KehadiranListViewModel.factory(container))
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold(
        bottomBar = {
            bottomBar(
                selectedTab = 2,
                isKetua = isKetua,
                onNavigateTab = onNavigateTab
            )
        },
        floatingActionButton = {
            if (isKetua) {
                FloatingActionButton(
                    onClick = onAdd,
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary,
                    modifier = Modifier.size(dimensionResource(R.dimen.fab_size))
                ) {
                    Icon(
                        imageVector = Icons.Filled.Add,
                        contentDescription = stringResource(R.string.kehadiran_add)
                    )
                }
            }
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.warga_header_height))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                HeaderGradientTop,
                                HeaderGradientMid,
                                HeaderGradientBottom
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_siluet_header),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.header_siluet_height))
                )
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(dimensionResource(R.dimen.spacing_lg)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Column {
                        Text(
                            text = stringResource(R.string.menu_kehadiran_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                        Text(
                            text = stringResource(
                                if (isKetua) {
                                    R.string.kehadiran_header_subtitle_ketua
                                } else {
                                    R.string.kehadiran_header_subtitle_warga
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                }
            }

            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.screen_padding))
                    .padding(top = dimensionResource(R.dimen.spacing_md)),
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                elevation = CardDefaults.cardElevation(
                    defaultElevation = dimensionResource(R.dimen.card_elevation)
                ),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surface
                )
            ) {
                Column(
                    modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                ) {
                    if (isKetua) {
                        OutlinedTextField(
                            value = state.searchQuery,
                            onValueChange = viewModel::onSearchChange,
                            label = { Text(stringResource(R.string.kehadiran_search_hint)) },
                            leadingIcon = {
                                Icon(imageVector = Icons.Filled.Search, contentDescription = null)
                            },
                            trailingIcon = {
                                if (state.searchQuery.isNotEmpty()) {
                                    IconButton(onClick = { viewModel.onSearchChange("") }) {
                                        Icon(
                                            imageVector = Icons.Filled.Clear,
                                            contentDescription = stringResource(R.string.kehadiran_search_clear)
                                        )
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow,
                                unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLow
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(dimensionResource(R.dimen.field_height))
                        )
                    }
                    Text(
                        text = if (!state.isLoading && state.errorRes == null && state.serverMessage == null) {
                            if (state.searchQuery.isNotBlank()) {
                                stringResource(R.string.kehadiran_search_result_count, state.items.size)
                            } else {
                                stringResource(R.string.kehadiran_result_count, state.items.size)
                            }
                        } else {
                            ""
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            when {
                state.isLoading -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.errorRes != null || state.serverMessage != null -> {
                    ErrorState(
                        message = state.serverMessage ?: stringResource(state.errorRes ?: R.string.error_generic),
                        onRetry = viewModel::retry
                    )
                }

                state.items.isEmpty() -> {
                    EmptyState(
                        messageRes = if (isKetua) {
                            R.string.kehadiran_empty_ketua
                        } else {
                            R.string.kehadiran_empty_warga
                        }
                    )
                }

                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        contentPadding = PaddingValues(
                            start = dimensionResource(R.dimen.screen_padding),
                            end = dimensionResource(R.dimen.screen_padding),
                            top = dimensionResource(R.dimen.screen_padding),
                            bottom = if (isKetua) {
                                dimensionResource(R.dimen.fab_size) + dimensionResource(R.dimen.spacing_md)
                            } else {
                                dimensionResource(R.dimen.screen_padding)
                            }
                        ),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        if (isKetua) {
                            items(state.groups, key = { it.jadwal.id }) { group ->
                                KehadiranGroupRow(
                                    jadwal = group.jadwal,
                                    onClick = { onOpenJadwal(group.jadwal.id) }
                                )
                            }
                        } else {
                            items(state.items, key = { it.id }) { record ->
                                KehadiranListRow(
                                    record = record,
                                    onClick = { onOpenDetail(record.id, record.jadwalId) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun KehadiranListRow(
    record: KehadiranDto,
    onClick: () -> Unit
) {
    val chipColors = statusKehadiranChipColors(record.status)
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.jadwal_card_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.card_padding),
                    vertical = dimensionResource(R.dimen.spacing_sm)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.jadwal_date_box_size))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatNomorTanggal(record.tanggal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatBulanTanggal(record.tanggal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = record.warga?.nama.orEmpty(),
                        style = MaterialTheme.typography.titleMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Surface(
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        color = chipColors.first
                    ) {
                        Text(
                            text = statusKehadiranLabel(record.status),
                            style = MaterialTheme.typography.labelSmall,
                            color = chipColors.second,
                            modifier = Modifier.padding(
                                horizontal = dimensionResource(R.dimen.spacing_xs),
                                vertical = dimensionResource(R.dimen.spacing_xxs)
                            )
                        )
                    }
                }
                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                Text(
                    text = stringResource(
                        R.string.format_dua_bagian,
                        shiftJadwalLabel(record.shift),
                        record.pos.orEmpty()
                    ),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val username = record.warga?.username.orEmpty()
                if (username.isNotBlank()) {
                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
                    Text(
                        text = username,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
            )
        }
    }
}

/** Baris satu jadwal pada daftar Ketua RT. */
@Composable
private fun KehadiranGroupRow(
    jadwal: JadwalDto,
    onClick: () -> Unit
) {
    Card(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(dimensionResource(R.dimen.jadwal_card_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
        elevation = CardDefaults.cardElevation(
            defaultElevation = dimensionResource(R.dimen.card_elevation)
        ),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.card_padding),
                    vertical = dimensionResource(R.dimen.spacing_sm)
                ),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(dimensionResource(R.dimen.jadwal_date_box_size))
                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)))
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(
                        text = formatNomorTanggal(jadwal.tanggal),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                    Text(
                        text = formatBulanTanggal(jadwal.tanggal),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_md)))

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xxs))
            ) {
                Text(
                    text = stringResource(
                        R.string.format_dua_bagian,
                        jadwal.shiftLabel ?: shiftJadwalLabel(jadwal.shift),
                        jadwal.pos
                    ),
                    style = MaterialTheme.typography.titleMedium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                val participants = pesertaRingkasLabel(jadwal.peserta)
                if (participants.isNotBlank()) {
                    Text(
                        text = participants,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
            Icon(
                imageVector = Icons.Filled.ChevronRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
            )
        }
    }
}


