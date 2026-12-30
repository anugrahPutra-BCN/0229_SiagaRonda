package com.example.siagaronda.view

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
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
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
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
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.WargaDto
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.viewmodel.JadwalFormViewModel
import java.time.LocalDate

/** Milidetik per hari untuk konversi tanggal pemilih (UTC) tanpa API baru. */
private const val MILLIS_PER_DAY = 86_400_000L

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JadwalFormScreen(
    container: AppContainer,
    jadwalId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: JadwalFormViewModel =
        viewModel(factory = JadwalFormViewModel.factory(container, jadwalId))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isEdit = jadwalId != null
    var showDatePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = parseTanggalJadwal(state.tanggal)
            ?.let { it.toEpochDay() * MILLIS_PER_DAY }
    )
    val openDatePicker: () -> Unit = {
        datePickerState.selectedDateMillis = parseTanggalJadwal(state.tanggal)
            ?.let { it.toEpochDay() * MILLIS_PER_DAY }
        showDatePicker = true
    }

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
                                if (isEdit) R.string.jadwal_edit else R.string.jadwal_add
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Text(
                            text = stringResource(R.string.jadwal_form_subtitle),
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
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.form_field_gap))
                    ) {
                        Text(
                            text = stringResource(R.string.jadwal_section_form),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(onClick = openDatePicker)
                        ) {
                            OutlinedTextField(
                                value = formatHariTanggalJadwal(state.tanggal)
                                    .ifBlank { state.tanggal },
                                onValueChange = {},
                                readOnly = true,
                                enabled = false,
                                label = { Text(stringResource(R.string.field_tanggal)) },
                                leadingIcon = {
                                    Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
                                },
                                trailingIcon = {
                                    IconButton(onClick = openDatePicker) {
                                        Icon(
                                            imageVector = Icons.Filled.CalendarMonth,
                                            contentDescription = stringResource(R.string.jadwal_tanggal_pick)
                                        )
                                    }
                                },
                                supportingText = state.tanggalErrorRes?.let { errorRes ->
                                    {
                                        Text(
                                            text = stringResource(errorRes),
                                            color = MaterialTheme.colorScheme.error
                                        )
                                    }
                                },
                                isError = state.tanggalErrorRes != null,
                                singleLine = true,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                colors = OutlinedTextFieldDefaults.colors(
                                    disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                    disabledBorderColor = MaterialTheme.colorScheme.outline,
                                    disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledContainerColor = MaterialTheme.colorScheme.surface,
                                    disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                ),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(dimensionResource(R.dimen.field_height))
                            )
                        }
                        Text(
                            text = stringResource(R.string.field_shift),
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                            SegmentedButton(
                                selected = state.shift == KonstantaStatus.SHIFT_1,
                                onClick = { viewModel.onShiftChange(KonstantaStatus.SHIFT_1) },
                                shape = SegmentedButtonDefaults.itemShape(index = 0, count = 2),
                                label = { Text(stringResource(R.string.jadwal_shift_1)) }
                            )
                            SegmentedButton(
                                selected = state.shift == KonstantaStatus.SHIFT_2,
                                onClick = { viewModel.onShiftChange(KonstantaStatus.SHIFT_2) },
                                shape = SegmentedButtonDefaults.itemShape(index = 1, count = 2),
                                label = { Text(stringResource(R.string.jadwal_shift_2)) }
                            )
                        }
                        Text(
                            text = stringResource(
                                if (state.shift == KonstantaStatus.SHIFT_2) {
                                    R.string.jadwal_shift_2_jam
                                } else {
                                    R.string.jadwal_shift_1_jam
                                }
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.shiftErrorRes?.let { errorRes ->
                            Text(
                                text = stringResource(errorRes),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                        AppTextField(
                            value = state.pos,
                            onValueChange = viewModel::onPosChange,
                            labelRes = R.string.field_pos,
                            errorRes = state.posErrorRes,
                            leadingIcon = Icons.Filled.Home
                        )
                        if (isEdit) {
                            Text(
                                text = stringResource(R.string.field_status),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth()) {
                                val statuses = listOf(
                                    KonstantaStatus.JADWAL_TERJADWAL to R.string.jadwal_status_terjadwal,
                                    KonstantaStatus.JADWAL_SELESAI to R.string.jadwal_status_selesai,
                                    KonstantaStatus.JADWAL_DIBATALKAN to R.string.jadwal_status_dibatalkan
                                )
                                statuses.forEachIndexed { index, (value, labelRes) ->
                                    SegmentedButton(
                                        selected = state.status == value,
                                        onClick = { viewModel.onStatusChange(value) },
                                        shape = SegmentedButtonDefaults.itemShape(
                                            index = index,
                                            count = statuses.size
                                        ),
                                        label = { Text(stringResource(labelRes)) }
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
                    ),
                    border = if (state.pesertaErrorRes != null) {
                        BorderStroke(
                            dimensionResource(R.dimen.spacing_xxs),
                            MaterialTheme.colorScheme.error
                        )
                    } else {
                        null
                    }
                ) {
                    Column(
                        modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                    ) {
                        Text(
                            text = stringResource(
                                R.string.jadwal_section_peserta,
                                state.pesertaIds.size
                            ),
                            style = MaterialTheme.typography.titleSmall
                        )
                        Text(
                            text = stringResource(
                                R.string.format_dua_bagian,
                                formatHariTanggalJadwal(state.tanggal),
                                shiftJadwalLabel(state.shift)
                            ),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        state.pesertaErrorRes?.let { errorRes ->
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
                        } else if (state.wargaOptions.isEmpty()) {
                            Text(
                                text = stringResource(R.string.warga_empty),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        } else {
                            val available = state.wargaOptions.filter { warga ->
                                warga.id !in state.conflictUserIds
                            }
                            val conflicts = state.wargaOptions.filter { warga ->
                                warga.id in state.conflictUserIds
                            }
                            available.forEach { warga ->
                                PesertaSelectableRow(
                                    warga = warga,
                                    checked = warga.id in state.pesertaIds,
                                    conflict = false,
                                    onToggle = {
                                        viewModel.onPesertaChecked(
                                            warga.id,
                                            warga.id !in state.pesertaIds
                                        )
                                    }
                                )
                            }
                            if (conflicts.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
                                Text(
                                    text = stringResource(R.string.jadwal_peserta_bentrok),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.secondary
                                )
                                Text(
                                    text = stringResource(R.string.jadwal_bentrok_info, conflicts.size),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                conflicts.forEach { warga ->
                                    PesertaSelectableRow(
                                        warga = warga,
                                        checked = false,
                                        conflict = true,
                                        onToggle = {}
                                    )
                                }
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

                val fieldErrors = listOfNotNull(
                    state.tanggalErrorRes,
                    state.posErrorRes,
                    state.pesertaErrorRes
                ).map { errorRes -> stringResource(errorRes) }
                AnimatedVisibility(
                    visible = fieldErrors.isNotEmpty(),
                    enter = fadeIn() + expandVertically(),
                    exit = fadeOut()
                ) {
                    Surface(
                        color = MaterialTheme.colorScheme.errorContainer,
                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Filled.ErrorOutline,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onErrorContainer,
                                modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                            )
                            Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
                            Text(
                                text = fieldErrors.joinToString(" • "),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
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

    if (showDatePicker) {
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = LocalDate.ofEpochDay(
                                Math.floorDiv(millis, MILLIS_PER_DAY)
                            )
                            viewModel.onTanggalChange(picked.toString())
                        }
                        showDatePicker = false
                    }
                ) {
                    Text(stringResource(R.string.button_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

/** Baris peserta yang bisa diketuk seluruhnya; yang bentrok tampil redup dan nonaktif. */
@Composable
private fun PesertaSelectableRow(
    warga: WargaDto,
    checked: Boolean,
    conflict: Boolean,
    onToggle: () -> Unit
) {
    val animatedBackground by animateColorAsState(
        targetValue = if (checked) {
            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
        } else {
            androidx.compose.ui.graphics.Color.Transparent
        },
        label = "pesertaBackground"
    )
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(
                color = animatedBackground,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius))
            )
            .clickable(enabled = !conflict, onClick = onToggle)
            .padding(
                horizontal = dimensionResource(R.dimen.spacing_sm),
                vertical = dimensionResource(R.dimen.spacing_xs)
            ),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(dimensionResource(R.dimen.avatar_size))
                .clip(CircleShape)
                .background(
                    if (conflict) {
                        MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)
                    } else {
                        MaterialTheme.colorScheme.primary
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = warga.nama.firstOrNull()?.uppercase().orEmpty(),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onPrimary
            )
        }
        Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_sm)))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = warga.nama,
                style = MaterialTheme.typography.titleSmall,
                color = if (conflict) {
                    MaterialTheme.colorScheme.onSurfaceVariant
                } else {
                    MaterialTheme.colorScheme.onSurface
                }
            )
            Text(
                text = warga.username,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Checkbox(
            checked = checked,
            enabled = !conflict,
            onCheckedChange = { onToggle() }
        )
    }
}
