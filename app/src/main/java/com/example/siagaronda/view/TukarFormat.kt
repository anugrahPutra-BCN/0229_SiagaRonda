package com.example.siagaronda.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.KonstantaStatus

@Composable
fun statusTukarLabel(status: String): String {
    return when (status) {
        KonstantaStatus.TUKAR_MENUNGGU -> stringResource(R.string.status_tukar_menunggu)
        KonstantaStatus.TUKAR_DISETUJUI -> stringResource(R.string.status_tukar_disetujui)
        KonstantaStatus.TUKAR_DITOLAK -> stringResource(R.string.status_tukar_ditolak)
        else -> status
    }
}

/** Pasangan warna chip status tukar agar mudah dibedakan sekilas. */
@Composable
fun statusTukarChipColors(status: String): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (status) {
        KonstantaStatus.TUKAR_MENUNGGU ->
            scheme.primaryContainer to scheme.onPrimaryContainer
        KonstantaStatus.TUKAR_DISETUJUI ->
            scheme.secondaryContainer to scheme.onSecondaryContainer
        KonstantaStatus.TUKAR_DITOLAK ->
            scheme.errorContainer to scheme.onErrorContainer
        else ->
            scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}
