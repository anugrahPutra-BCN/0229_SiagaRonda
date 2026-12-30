package com.example.siagaronda.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.PesertaDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.view.ErrorState
import com.example.siagaronda.viewmodel.JadwalDetailViewModel

@Composable
fun JadwalDetailScreen(
    container: AppContainer,
    jadwalId: Long,
    isKetua: Boolean,
    currentUserId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onAjukanTukar: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    val viewModel: JadwalDetailViewModel =
        viewModel(factory = JadwalDetailViewModel.factory(container, jadwalId))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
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
                    Text(
                        text = stringResource(R.string.jadwal_detail_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }

            when {
                state.isLoading && state.jadwal == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.state_area_height)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.jadwal == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.state_area_height))
                    ) {
                        ErrorState(
                            message = state.serverMessage ?: stringResource(state.errorRes ?: R.string.error_generic),
                            onRetry = viewModel::load
                        )
                    }
                }

                else -> {
                    val jadwal = state.jadwal!!
                    Column(
                        modifier = Modifier
                            .padding(horizontal = dimensionResource(R.dimen.screen_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                    ) {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .offset(y = -dimensionResource(R.dimen.profile_overlap_sm)),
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
                                    .fillMaxWidth()
                                    .padding(dimensionResource(R.dimen.card_padding)),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(dimensionResource(R.dimen.avatar_size_large))
                                        .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)))
                                        .background(MaterialTheme.colorScheme.primary),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                        Text(
                                            text = formatNomorTanggal(jadwal.tanggal),
                                            style = MaterialTheme.typography.headlineMedium,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                        Text(
                                            text = formatBulanTanggal(jadwal.tanggal),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = MaterialTheme.colorScheme.onPrimary
                                        )
                                    }
                                }
                                Text(
                                    text = formatHariTanggalJadwal(jadwal.tanggal),
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = stringResource(
                                        R.string.format_dua_bagian,
                                        jadwal.shiftLabel ?: shiftJadwalLabel(jadwal.shift),
                                        jadwal.pos
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                val chipColors = statusJadwalChipColors(jadwal.status)
                                Surface(
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                    color = chipColors.first
                                ) {
                                    Text(
                                        text = statusJadwalLabel(jadwal.status),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = chipColors.second,
                                        modifier = Modifier.padding(
                                            horizontal = dimensionResource(R.dimen.spacing_sm),
                                            vertical = dimensionResource(R.dimen.spacing_xxs)
                                        )
                                    )
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                            ) {
                                JadwalDetailRow(
                                    labelRes = R.string.field_tanggal,
                                    value = formatHariTanggalJadwal(jadwal.tanggal)
                                )
                                JadwalDetailRow(
                                    labelRes = R.string.field_shift,
                                    value = jadwal.shiftLabel ?: shiftJadwalLabel(jadwal.shift)
                                )
                                JadwalDetailRow(labelRes = R.string.field_pos, value = jadwal.pos)
                                JadwalDetailRow(
                                    labelRes = R.string.field_status,
                                    value = statusJadwalLabel(jadwal.status)
                                )
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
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
                                Text(
                                    text = stringResource(
                                        R.string.jadwal_section_peserta,
                                        jadwal.peserta.size
                                    ),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                if (jadwal.peserta.isEmpty()) {
                                    Text(
                                        text = stringResource(R.string.jadwal_empty),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                } else {
                                    jadwal.peserta.forEach { peserta ->
                                        PesertaRow(peserta = peserta)
                                    }
                                }
                            }
                        }

                        state.serverMessage?.let { message ->
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }

                        val isPesertaSendiri = jadwal.peserta.any { peserta ->
                            peserta.userId == currentUserId
                        }
                        val masihBisaDitukar = jadwal.status ==
                            com.example.siagaronda.modeldata.KonstantaStatus.JADWAL_TERJADWAL &&
                            (jadwal.tanggal >= java.time.LocalDate.now().toString())
                        if (!isKetua && isPesertaSendiri && masihBisaDitukar) {
                            OutlinedButton(
                                onClick = { onAjukanTukar(jadwal.id) },
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.SwapHoriz,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                Text(stringResource(R.string.tukar_add))
                            }
                        }

                        if (isKetua) {
                            Button(
                                onClick = { onEdit(jadwal.id) },
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Edit,
                                    contentDescription = null,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                Text(stringResource(R.string.button_edit))
                            }

                            OutlinedButton(
                                onClick = { showDeleteDialog = true },
                                enabled = !state.isDeleting,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                if (state.isDeleting) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = stringResource(
                                            R.string.cd_delete_jadwal,
                                            formatTanggalJadwal(jadwal.tanggal)
                                        ),
                                        tint = MaterialTheme.colorScheme.error,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = stringResource(R.string.button_delete),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                    }
                }
            }
        }
    }

    if (showDeleteDialog) {
        val jadwal = state.jadwal
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.jadwal_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.jadwal_delete_message,
                        formatHariTanggalJadwal(jadwal?.tanggal)
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        jadwal?.let { viewModel.delete(onDeleted) }
                    },
                    enabled = !state.isDeleting
                ) {
                    Text(stringResource(R.string.button_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

@Composable
private fun PesertaRow(peserta: PesertaDto) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.avatar_size))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = peserta.nama.firstOrNull()?.uppercase().orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = peserta.nama,
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                text = peserta.username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun JadwalDetailRow(
    labelRes: Int,
    value: String
) {
    Column {
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xxs)))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge
        )
    }
}
