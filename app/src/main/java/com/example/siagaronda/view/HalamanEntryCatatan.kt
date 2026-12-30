package com.example.siagaronda.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.ImageNotSupported
import androidx.compose.material.icons.filled.PhotoLibrary
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.platform.LocalContext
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
import com.example.siagaronda.viewmodel.CatatanEntryViewModel
import java.time.LocalDate

/**
 * Form buat/ubah catatan kejadian untuk Warga pemilik (FR-CKJ-01, FR-CKJ-03).
 * Foto dipilih lewat Photo Picker (FR-CKJ-06) dan disalin ke penyimpanan
 * lokal perangkat; hanya nama berkasnya yang dikirim ke backend (FR-CKJ-07).
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CatatanFormScreen(
    container: AppContainer,
    catatanId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: CatatanEntryViewModel = viewModel(
        factory = CatatanEntryViewModel.factory(container, catatanId)
    )
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isEdit = catatanId != null
    val context = LocalContext.current

    var showDatePicker by remember { mutableStateOf(false) }
    var showTimePicker by remember { mutableStateOf(false) }
    val datePickerState = rememberDatePickerState(
        initialSelectedDateMillis = parseTanggalJadwal(state.tanggal)
            ?.let { it.toEpochDay() * MILLIS_PER_DAY }
    )
    val jamAwal = state.jam.split(":").mapNotNull { it.toIntOrNull() }
    val timePickerState = rememberTimePickerState(
        initialHour = jamAwal.getOrElse(0) { 0 },
        initialMinute = jamAwal.getOrElse(1) { 0 },
        is24Hour = true
    )

    val openDatePicker: () -> Unit = {
        datePickerState.selectedDateMillis = parseTanggalJadwal(state.tanggal)
            ?.let { it.toEpochDay() * MILLIS_PER_DAY }
        showDatePicker = true
    }
    val openTimePicker: () -> Unit = {
        val bagianJam = state.jam.split(":").mapNotNull { it.toIntOrNull() }
        timePickerState.hour = bagianJam.getOrElse(0) { 0 }
        timePickerState.minute = bagianJam.getOrElse(1) { 0 }
        showTimePicker = true
    }

    val pickFoto = rememberLauncherForActivityResult(
        ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            viewModel.onFotoDipilih(context.contentResolver, uri)
        }
    }
    val pilihFoto: () -> Unit = {
        pickFoto.launch(
            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
        )
    }

    val fileFoto = remember(state.fotoNama) {
        container.catatanRepository.fileFoto(state.fotoNama)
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
                                if (isEdit) R.string.catatan_edit_title else R.string.catatan_add
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Text(
                            text = stringResource(R.string.catatan_header_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                }
            }

            if (state.isLoading) {
                Box(
                    modifier = Modifier.fillMaxSize(),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator()
                }
            } else {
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
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(
                                text = stringResource(R.string.catatan_section_isi),
                                style = MaterialTheme.typography.titleSmall
                            )
                            OutlinedTextField(
                                value = state.judul,
                                onValueChange = viewModel::onJudulChange,
                                label = { Text(stringResource(R.string.field_judul)) },
                                placeholder = { Text(stringResource(R.string.catatan_judul_hint)) },
                                supportingText = state.judulErrorRes?.let { errorRes ->
                                    { Text(stringResource(errorRes)) }
                                },
                                isError = state.judulErrorRes != null,
                                singleLine = true,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                modifier = Modifier.fillMaxWidth()
                            )
                            OutlinedTextField(
                                value = state.deskripsi,
                                onValueChange = viewModel::onDeskripsiChange,
                                label = { Text(stringResource(R.string.field_deskripsi)) },
                                placeholder = { Text(stringResource(R.string.catatan_deskripsi_hint)) },
                                supportingText = state.deskripsiErrorRes?.let { errorRes ->
                                    { Text(stringResource(errorRes)) }
                                },
                                isError = state.deskripsiErrorRes != null,
                                minLines = 4,
                                maxLines = 8,
                                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                modifier = Modifier.fillMaxWidth()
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
                                    label = { Text(stringResource(R.string.field_waktu_kejadian)) },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Filled.CalendarMonth, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = openDatePicker) {
                                            Icon(
                                                imageVector = Icons.Filled.CalendarMonth,
                                                contentDescription = stringResource(R.string.catatan_waktu_pilih)
                                            )
                                        }
                                    },
                                    isError = state.waktuErrorRes != null,
                                    singleLine = true,
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = openTimePicker)
                            ) {
                                OutlinedTextField(
                                    value = state.jam,
                                    onValueChange = {},
                                    readOnly = true,
                                    enabled = false,
                                    label = { Text(stringResource(R.string.field_jam_kejadian)) },
                                    leadingIcon = {
                                        Icon(imageVector = Icons.Filled.Schedule, contentDescription = null)
                                    },
                                    trailingIcon = {
                                        IconButton(onClick = openTimePicker) {
                                            Icon(
                                                imageVector = Icons.Filled.Schedule,
                                                contentDescription = stringResource(R.string.catatan_open_time)
                                            )
                                        }
                                    },
                                    singleLine = true,
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                    colors = androidx.compose.material3.OutlinedTextFieldDefaults.colors(
                                        disabledTextColor = MaterialTheme.colorScheme.onSurface,
                                        disabledBorderColor = MaterialTheme.colorScheme.outline,
                                        disabledContainerColor = MaterialTheme.colorScheme.surface,
                                        disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledLeadingIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                        disabledTrailingIconColor = MaterialTheme.colorScheme.onSurfaceVariant
                                    ),
                                    modifier = Modifier.fillMaxWidth()
                                )
                            }
                            state.waktuErrorRes?.let { errorRes ->
                                Text(
                                    text = stringResource(errorRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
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
                            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                        ) {
                            Text(
                                text = stringResource(R.string.catatan_section_foto),
                                style = MaterialTheme.typography.titleSmall
                            )
                            if (state.isCopyingFoto) {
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
                            } else if (fileFoto != null) {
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
                                            text = if (state.fotoNama.isNullOrBlank()) {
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
                            Text(
                                text = stringResource(R.string.catatan_foto_hint),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            state.fotoErrorRes?.let { errorRes ->
                                Text(
                                    text = stringResource(errorRes),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.error
                                )
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_sm))
                            ) {
                                Button(
                                    onClick = pilihFoto,
                                    enabled = !state.isCopyingFoto && !state.isSaving,
                                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(dimensionResource(R.dimen.button_height))
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PhotoLibrary,
                                        contentDescription = null,
                                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size))
                                    )
                                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                                    Text(
                                        stringResource(
                                            if (state.fotoNama.isNullOrBlank()) {
                                                R.string.catatan_pilih_foto
                                            } else {
                                                R.string.catatan_ganti_foto
                                            }
                                        )
                                    )
                                }
                                if (!state.fotoNama.isNullOrBlank()) {
                                    OutlinedButton(
                                        onClick = viewModel::onFotoDihapus,
                                        enabled = !state.isCopyingFoto && !state.isSaving,
                                        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                                        colors = androidx.compose.material3.ButtonDefaults.outlinedButtonColors(
                                            contentColor = MaterialTheme.colorScheme.error
                                        ),
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(dimensionResource(R.dimen.button_height))
                                    ) {
                                        Text(
                                            text = stringResource(R.string.catatan_hapus_foto),
                                            color = MaterialTheme.colorScheme.error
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
                        state.judulErrorRes,
                        state.deskripsiErrorRes,
                        state.waktuErrorRes,
                        state.fotoErrorRes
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
                        enabled = !state.isSaving && !state.isCopyingFoto && !state.isLoading,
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

    if (showTimePicker) {
        AlertDialog(
            onDismissRequest = { showTimePicker = false },
            title = { Text(stringResource(R.string.catatan_time_pick_title)) },
            text = {
                Box(contentAlignment = Alignment.Center) {
                    TimePicker(state = timePickerState)
                }
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        val jam = "%02d:%02d".format(timePickerState.hour, timePickerState.minute)
                        viewModel.onJamChange(jam)
                        showTimePicker = false
                    }
                ) {
                    Text(stringResource(R.string.button_ok))
                }
            },
            dismissButton = {
                TextButton(onClick = { showTimePicker = false }) {
                    Text(stringResource(R.string.button_cancel))
                }
            }
        )
    }
}

private const val MILLIS_PER_DAY = 86_400_000L
