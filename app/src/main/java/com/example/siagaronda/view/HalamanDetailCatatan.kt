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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ImageNotSupported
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
import coil.compose.AsyncImage
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.CatatanDetailViewModel

/**
 * Detail catatan kejadian untuk dipantau semua peran (FR-CKJ-10).
 * Ubah/hapus hanya tampil untuk Warga pemiliknya (FR-CKJ-09).
 */
@Composable
fun CatatanDetailScreen(
    container: AppContainer,
    catatanId: Long,
    onBack: () -> Unit,
    onEdit: (Long) -> Unit,
    onDeleted: () -> Unit
) {
    val viewModel: CatatanDetailViewModel =
        viewModel(factory = CatatanDetailViewModel.factory(container, catatanId))
    val state by viewModel.state.collectAsStateWithLifecycle()
    var showDeleteDialog by remember { mutableStateOf(false) }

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
                        text = stringResource(R.string.catatan_detail_title),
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
                    val fileFoto = remember(record.id, record.fotoNama) {
                        container.catatanRepository.fileFoto(record.fotoNama)
                    }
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
                                modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                            ) {
                                Text(
                                    text = record.judul,
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = formatTanggalKejadian(record.waktuKejadian),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                    val jam = formatJamKejadian(record.waktuKejadian)
                                    if (jam.isNotBlank()) {
                                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                                        Surface(
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                            color = MaterialTheme.colorScheme.primaryContainer
                                        ) {
                                            Text(
                                                text = jam,
                                                style = MaterialTheme.typography.labelMedium,
                                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.spacing_xs),
                                                    vertical = dimensionResource(R.dimen.spacing_xxs)
                                                )
                                            )
                                        }
                                    }
                                    if (record.isMine) {
                                        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                        Surface(
                                            shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                            color = MaterialTheme.colorScheme.secondaryContainer
                                        ) {
                                            Text(
                                                text = stringResource(R.string.catatan_milik_saya),
                                                style = MaterialTheme.typography.labelSmall,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(
                                                    horizontal = dimensionResource(R.dimen.spacing_xs),
                                                    vertical = dimensionResource(R.dimen.spacing_xxs)
                                                )
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        // Foto hanya tampil bila berkasnya ada di perangkat ini (FR-CKJ-10).
                        if (fileFoto != null) {
                            AsyncImage(
                                model = fileFoto,
                                contentDescription = stringResource(R.string.catatan_cd_foto),
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.catatan_foto_height))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)))
                            )
                        } else {
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.catatan_foto_height))
                                    .clip(RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)))
                                    .background(MaterialTheme.colorScheme.surfaceVariant),
                                contentAlignment = Alignment.Center
                            ) {
                                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                    Icon(
                                        imageVector = Icons.Filled.ImageNotSupported,
                                        contentDescription = null,
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size_large))
                                    )
                                    Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        text = if (record.fotoNama.isNullOrBlank()) {
                                            stringResource(R.string.catatan_tanpa_foto)
                                        } else {
                                            stringResource(R.string.catatan_foto_tidak_di_perangkat)
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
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
                                CatatanDetailRow(
                                    labelRes = R.string.catatan_pelapor,
                                    value = if (record.pemilik?.username.isNullOrBlank()) {
                                        record.pemilik?.nama.orEmpty()
                                    } else {
                                        stringResource(
                                            R.string.format_dua_bagian,
                                            record.pemilik?.nama.orEmpty(),
                                            record.pemilik?.username.orEmpty()
                                        )
                                    }
                                )
                                CatatanDetailRow(
                                    labelRes = R.string.field_deskripsi,
                                    value = record.deskripsi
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

                        if (record.isMine) {
                            Button(
                                onClick = { onEdit(record.id) },
                                enabled = !state.isDeleting,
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
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                                        color = MaterialTheme.colorScheme.error
                                    )
                                } else {
                                    Icon(
                                        imageVector = Icons.Filled.Delete,
                                        contentDescription = null,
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
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.catatan_confirm_delete_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.catatan_confirm_delete_message,
                        state.record?.judul.orEmpty()
                    )
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.delete(onDeleted = onDeleted)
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
private fun CatatanDetailRow(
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
