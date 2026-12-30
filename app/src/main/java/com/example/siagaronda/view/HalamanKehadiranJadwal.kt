package com.example.siagaronda.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.PesertaDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.KehadiranJadwalViewModel

/** Daftar peserta satu jadwal beserta status kehadiran masing-masing (Ketua RT). */
@Composable
fun KehadiranJadwalScreen(
    container: AppContainer,
    jadwalId: Long,
    onBack: () -> Unit,
    onOpenRecord: (Long, Long) -> Unit,
    onCatat: (Long, Long) -> Unit
) {
    val viewModel: KehadiranJadwalViewModel =
        viewModel(factory = KehadiranJadwalViewModel.factory(container, jadwalId))
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(Unit) { viewModel.refresh() }

    Scaffold { innerPadding ->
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
                            text = stringResource(R.string.kehadiran_per_jadwal_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Text(
                            text = stringResource(R.string.kehadiran_header_subtitle_ketua),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                }
            }

            when {
                state.isLoading && state.jadwal == null -> {
                    Box(
                        modifier = Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.jadwal == null -> {
                    ErrorState(
                        message = state.serverMessage ?: stringResource(state.errorRes ?: R.string.error_generic),
                        onRetry = viewModel::load
                    )
                }

                else -> {
                    val jadwal = state.jadwal!!
                    val total = jadwal.peserta.size
                    val recordedCount = state.recordsByUserId.size
                    val fraction = if (total == 0) {
                        0f
                    } else {
                        (recordedCount.toFloat() / total).coerceIn(0f, 1f)
                    }
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(dimensionResource(R.dimen.screen_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
                    ) {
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
                                KehadiranJadwalInfoRow(
                                    labelRes = R.string.field_tanggal,
                                    value = formatHariTanggalJadwal(jadwal.tanggal)
                                )
                                KehadiranJadwalInfoRow(
                                    labelRes = R.string.field_shift,
                                    value = jadwal.shiftLabel ?: shiftJadwalLabel(jadwal.shift)
                                )
                                KehadiranJadwalInfoRow(
                                    labelRes = R.string.field_pos,
                                    value = jadwal.pos
                                )
                                KehadiranJadwalInfoRow(
                                    labelRes = R.string.field_status,
                                    value = statusJadwalLabel(jadwal.status)
                                )
                                LinearProgressIndicator(
                                    progress = { fraction },
                                    modifier = Modifier.fillMaxWidth()
                                )
                                Text(
                                    text = if (recordedCount > 0) {
                                        stringResource(
                                            R.string.kehadiran_tercatat_count,
                                            recordedCount,
                                            total
                                        )
                                    } else {
                                        stringResource(R.string.jadwal_participant_count, total)
                                    },
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                    text = stringResource(R.string.jadwal_section_peserta, total),
                                    style = MaterialTheme.typography.titleSmall
                                )
                                jadwal.peserta.forEach { peserta ->
                                    val record = state.recordsByUserId[peserta.userId]
                                    if (record != null) {
                                        PesertaRecordedRow(
                                            peserta = peserta,
                                            status = record.status,
                                            onClick = { onOpenRecord(record.id, jadwal.id) }
                                        )
                                    } else {
                                        PesertaUnrecordedRow(
                                            peserta = peserta,
                                            onCatat = { onCatat(jadwal.id, peserta.userId) }
                                        )
                                    }
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                    }
                }
            }
        }
    }
}

@Composable
private fun KehadiranJadwalInfoRow(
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

@Composable
private fun PesertaRecordedRow(
    peserta: PesertaDto,
    status: String,
    onClick: () -> Unit
) {
    val chipColors = statusKehadiranChipColors(status)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.spacing_xxs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PesertaAvatar(nama = peserta.nama)
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = peserta.nama, style = MaterialTheme.typography.titleSmall)
            Text(
                text = peserta.username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Surface(
            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
            color = chipColors.first
        ) {
            Text(
                text = statusKehadiranLabel(status),
                style = MaterialTheme.typography.labelSmall,
                color = chipColors.second,
                modifier = Modifier.padding(
                    horizontal = dimensionResource(R.dimen.spacing_xs),
                    vertical = dimensionResource(R.dimen.spacing_xxs)
                )
            )
        }
    }
}

@Composable
private fun PesertaUnrecordedRow(
    peserta: PesertaDto,
    onCatat: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.spacing_xxs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        PesertaAvatar(nama = peserta.nama)
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = peserta.nama, style = MaterialTheme.typography.titleSmall)
            Text(
                text = peserta.username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        OutlinedButton(onClick = onCatat) {
            Text(stringResource(R.string.kehadiran_catat_singkat))
        }
    }
}

@Composable
private fun PesertaAvatar(nama: String) {
    Box(
        modifier = Modifier
            .size(dimensionResource(R.dimen.avatar_size))
            .clip(CircleShape)
            .background(MaterialTheme.colorScheme.primary),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nama.firstOrNull()?.uppercase().orEmpty(),
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.onPrimary
        )
    }
}
