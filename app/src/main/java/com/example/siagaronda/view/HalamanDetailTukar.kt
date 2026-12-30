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
import androidx.compose.material.icons.filled.ArrowForward
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Edit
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
import androidx.compose.runtime.LaunchedEffect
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
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.TukarDetailViewModel

/**
 * Detail pengajuan tukar. Aksi mengikuti relasi pengguna terhadap pengajuan:
 * pengaju mengubah/membatalkan, calon pengganti menyetujui/menolak,
 * Ketua RT hanya memantau (FR-TKG-08).
 */
@Composable
fun TukarDetailScreen(
    container: AppContainer,
    tukarId: Long,
    currentUserId: Long,
    isKetua: Boolean,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDone: () -> Unit
) {
    val viewModel: TukarDetailViewModel =
        viewModel(factory = TukarDetailViewModel.factory(container, tukarId))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showApproveDialog by remember { mutableStateOf(false) }
    var showRejectDialog by remember { mutableStateOf(false) }
    var showCancelDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.refresh() }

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
                        text = stringResource(R.string.tukar_detail_title),
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.inverseOnSurface
                    )
                }
            }

            when {
                state.isLoading && state.record == null -> {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(dimensionResource(R.dimen.state_area_height)),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.record == null -> {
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
                    val record = state.record!!
                    val chipColors = statusTukarChipColors(record.status)
                    val isPengaju = !isKetua && record.pengajuId == currentUserId
                    val isPengganti = !isKetua && record.penggantiId == currentUserId
                    val isMenunggu = record.status == KonstantaStatus.TUKAR_MENUNGGU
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
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.SpaceEvenly
                                ) {
                                    TukarPerson(
                                        labelRes = R.string.tukar_pengaju,
                                        nama = record.pengaju?.nama.orEmpty(),
                                        username = record.pengaju?.username.orEmpty()
                                    )
                                    Icon(
                                        imageVector = Icons.Filled.ArrowForward,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                    TukarPerson(
                                        labelRes = R.string.tukar_pengganti,
                                        nama = record.pengganti?.nama.orEmpty(),
                                        username = record.pengganti?.username.orEmpty()
                                    )
                                }
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Surface(
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                        color = chipColors.first
                                    ) {
                                        Text(
                                            text = statusTukarLabel(record.status),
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
                                TukarDetailRow(
                                    labelRes = R.string.field_tanggal,
                                    value = formatHariTanggalJadwal(record.jadwal?.tanggal)
                                )
                                TukarDetailRow(
                                    labelRes = R.string.field_shift,
                                    value = shiftJadwalLabel(record.jadwal?.shift)
                                )
                                TukarDetailRow(
                                    labelRes = R.string.field_pos,
                                    value = record.jadwal?.pos.orEmpty()
                                )
                                TukarDetailRow(
                                    labelRes = R.string.field_status,
                                    value = statusJadwalLabel(record.jadwal?.status.orEmpty())
                                )
                                TukarDetailRow(
                                    labelRes = R.string.field_alasan,
                                    value = record.alasan
                                )
                            }
                        }

                        state.serverMessage?.let { message ->
                            Text(
                                text = message,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        state.successRes?.let { successRes ->
                            Text(
                                text = stringResource(successRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.secondary
                            )
                        }

                        if (isPengganti && isMenunggu) {
                            Button(
                                onClick = { showApproveDialog = true },
                                enabled = !state.isProcessing,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                if (state.isProcessing) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                                        color = MaterialTheme.colorScheme.onPrimary
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Check,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                    Text(stringResource(R.string.tukar_action_setujui))
                                }
                            }
                            OutlinedButton(
                                onClick = { showRejectDialog = true },
                                enabled = !state.isProcessing,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.error,
                                    modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                Text(
                                    text = stringResource(R.string.tukar_action_tolak),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }

                        if (isPengaju && isMenunggu) {
                            Button(
                                onClick = { onEdit(record.id) },
                                enabled = !state.isProcessing,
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
                                onClick = { showCancelDialog = true },
                                enabled = !state.isProcessing,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                colors = ButtonDefaults.outlinedButtonColors(
                                    contentColor = MaterialTheme.colorScheme.error
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.button_height))
                            ) {
                                Text(
                                    text = stringResource(R.string.tukar_action_batalkan),
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                    }
                }
            }
        }
    }

    if (showApproveDialog) {
        AlertDialog(
            onDismissRequest = { showApproveDialog = false },
            title = { Text(stringResource(R.string.tukar_confirm_setujui_title)) },
            text = { Text(stringResource(R.string.tukar_confirm_setujui_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showApproveDialog = false
                        viewModel.keputusan(disetujui = true, onDone = onDone)
                    },
                    enabled = !state.isProcessing
                ) {
                    Text(stringResource(R.string.tukar_action_setujui))
                }
            },
            dismissButton = {
                TextButton(onClick = { showApproveDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }

    if (showRejectDialog) {
        AlertDialog(
            onDismissRequest = { showRejectDialog = false },
            title = { Text(stringResource(R.string.tukar_confirm_tolak_title)) },
            text = { Text(stringResource(R.string.tukar_confirm_tolak_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showRejectDialog = false
                        viewModel.keputusan(disetujui = false, onDone = onDone)
                    },
                    enabled = !state.isProcessing
                ) {
                    Text(stringResource(R.string.tukar_action_tolak))
                }
            },
            dismissButton = {
                TextButton(onClick = { showRejectDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }

    if (showCancelDialog) {
        AlertDialog(
            onDismissRequest = { showCancelDialog = false },
            title = { Text(stringResource(R.string.tukar_confirm_batal_title)) },
            text = { Text(stringResource(R.string.tukar_confirm_batal_message)) },
            confirmButton = {
                TextButton(
                    onClick = {
                        showCancelDialog = false
                        viewModel.batalkan(onDone = onDone)
                    },
                    enabled = !state.isProcessing
                ) {
                    Text(stringResource(R.string.tukar_action_batalkan))
                }
            },
            dismissButton = {
                TextButton(onClick = { showCancelDialog = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

@Composable
private fun TukarPerson(
    labelRes: Int,
    nama: String,
    username: String
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.avatar_size_large))
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.primary),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = nama.firstOrNull()?.uppercase().orEmpty(),
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
        Text(
            text = stringResource(labelRes),
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = nama,
            style = MaterialTheme.typography.titleSmall,
            maxLines = 1
        )
        Text(
            text = username,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun TukarDetailRow(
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
