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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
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
import com.example.siagaronda.modeldata.JadwalDto
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.KehadiranEntryViewModel

@Composable
fun KehadiranFormScreen(
    container: AppContainer,
    kehadiranId: Long?,
    jadwalIdAwal: Long,
    userIdAwal: Long = 0L,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: KehadiranEntryViewModel = viewModel(
        factory = KehadiranEntryViewModel.factory(container, kehadiranId, jadwalIdAwal, userIdAwal)
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isEdit = kehadiranId != null

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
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
                            text = stringResource(
                                if (isEdit) R.string.kehadiran_edit_title else R.string.kehadiran_add
                            ),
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

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.screen_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                if (!isEdit) {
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
                                text = stringResource(R.string.kehadiran_section_pilih_jadwal),
                                style = MaterialTheme.typography.titleSmall
                            )
                            state.jadwalErrorRes?.let { errorRes ->
                                Text(
                                    text = stringResource(errorRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            if (state.isLoadingOptions) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = dimensionResource(R.dimen.spacing_md)),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.Center
                                ) {
                                    CircularProgressIndicator(
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                    Text(stringResource(R.string.loading_text))
                                }
                            } else if (state.jadwalOptions.isEmpty()) {
                                Text(
                                    text = stringResource(
                                        if (state.allJadwalComplete) {
                                            R.string.kehadiran_semua_jadwal_tercatat
                                        } else {
                                            R.string.kehadiran_jadwal_kosong
                                        }
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            } else {
                                state.jadwalOptions.forEach { jadwal ->
                                    JadwalRadioRow(
                                        jadwal = jadwal,
                                        selected = state.selectedJadwal?.id == jadwal.id,
                                        recordedCount = state.recordedCountByJadwal[jadwal.id] ?: 0,
                                        onClick = { viewModel.onJadwalSelected(jadwal) }
                                    )
                                }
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
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        Text(
                            text = stringResource(
                                if (isEdit) R.string.field_peserta else R.string.kehadiran_section_pilih_peserta
                            ),
                            style = MaterialTheme.typography.titleSmall
                        )
                        state.wargaErrorRes?.let { errorRes ->
                            Text(
                                text = stringResource(errorRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        if (isEdit) {
                            val existing = state.existing
                            if (existing != null) {
                                PesertaInfoRow(
                                    nama = existing.warga?.nama.orEmpty(),
                                    username = existing.warga?.username.orEmpty()
                                )
                            }
                        } else if (state.selectedJadwal == null) {
                            Text(
                                text = stringResource(R.string.kehadiran_pilih_jadwal_dulu),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            state.selectedJadwal?.peserta.orEmpty().forEach { peserta ->
                                val alreadyRecorded = peserta.userId in state.recordedUserIds
                                PesertaRadioRow(
                                    nama = peserta.nama,
                                    username = peserta.username,
                                    selected = state.selectedUserId == peserta.userId,
                                    enabled = !alreadyRecorded,
                                    noteRes = if (alreadyRecorded) R.string.kehadiran_sudah_tercatat else null,
                                    onClick = { viewModel.onUserSelected(peserta.userId) }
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
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_xs))
                    ) {
                        Text(
                            text = stringResource(R.string.kehadiran_section_status),
                            style = MaterialTheme.typography.titleSmall
                        )
                        state.statusErrorRes?.let { errorRes ->
                            Text(
                                text = stringResource(errorRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        val statuses = listOf(
                            KonstantaStatus.KEHADIRAN_HADIR,
                            KonstantaStatus.KEHADIRAN_IZIN,
                            KonstantaStatus.KEHADIRAN_SAKIT,
                            KonstantaStatus.KEHADIRAN_TIDAK_HADIR
                        )
                        statuses.forEach { statusValue ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable { viewModel.onStatusChange(statusValue) }
                                    .padding(vertical = dimensionResource(R.dimen.spacing_xxs)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                RadioButton(
                                    selected = state.status == statusValue,
                                    onClick = { viewModel.onStatusChange(statusValue) }
                                )
                                Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = statusKehadiranLabel(statusValue),
                                    style = MaterialTheme.typography.bodyLarge
                                )
                            }
                        }
                    }
                }

                val serverMessage = state.serverMessage
                if (serverMessage != null) {
                    Text(
                        text = serverMessage,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (state.errorRes != null) {
                    Text(
                        text = stringResource(state.errorRes!!),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                } else if (state.successRes != null) {
                    Text(
                        text = stringResource(state.successRes!!),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.secondary
                    )
                }

                Button(
                    onClick = { viewModel.save(onSaved) },
                    enabled = !state.isSaving && !state.isLoadingOptions,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.button_height))
                ) {
                    if (state.isSaving) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                            color = MaterialTheme.colorScheme.onPrimary
                        )
                    } else {
                        Text(stringResource(R.string.button_save))
                    }
                }

                OutlinedButton(
                    onClick = onBack,
                    enabled = !state.isSaving,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.button_height))
                ) {
                    Text(stringResource(R.string.button_cancel))
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
            }
        }
    }
}

@Composable
private fun JadwalRadioRow(
    jadwal: JadwalDto,
    selected: Boolean,
    recordedCount: Int,
    onClick: () -> Unit
) {
    val complete = jadwal.peserta.isNotEmpty() && recordedCount >= jadwal.peserta.size
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = !complete, onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.spacing_xxs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = selected, onClick = onClick, enabled = !complete)
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = formatHariTanggalJadwal(jadwal.tanggal),
                style = MaterialTheme.typography.bodyLarge,
                maxLines = 1
            )
            Text(
                text = stringResource(
                    R.string.format_dua_bagian,
                    jadwal.shiftLabel ?: shiftJadwalLabel(jadwal.shift),
                    jadwal.pos
                ),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 1
            )
            Text(
                text = stringResource(R.string.jadwal_participant_count, jadwal.peserta.size),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            if (recordedCount > 0) {
                Text(
                    text = if (complete) {
                        stringResource(R.string.kehadiran_semua_tercatat)
                    } else {
                        stringResource(
                            R.string.kehadiran_tercatat_count,
                            recordedCount,
                            jadwal.peserta.size
                        )
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
    }
}

@Composable
private fun PesertaRadioRow(
    nama: String,
    username: String,
    selected: Boolean,
    enabled: Boolean,
    noteRes: Int?,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = enabled, onClick = onClick)
            .padding(vertical = dimensionResource(R.dimen.spacing_xxs)),
        verticalAlignment = Alignment.CenterVertically
    ) {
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
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = nama, style = MaterialTheme.typography.titleSmall)
            Text(
                text = username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            noteRes?.let { res ->
                Text(
                    text = stringResource(res),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.secondary
                )
            }
        }
        RadioButton(selected = selected, onClick = onClick, enabled = enabled)
    }
}

@Composable
private fun PesertaInfoRow(
    nama: String,
    username: String
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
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
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column {
            Text(text = nama, style = MaterialTheme.typography.titleSmall)
            Text(
                text = username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}
