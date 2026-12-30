package com.example.siagaronda.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.KonstantaStatus

@Composable
fun statusKehadiranLabel(status: String): String {
    return when (status) {
        KonstantaStatus.KEHADIRAN_HADIR -> stringResource(R.string.status_kehadiran_hadir)
        KonstantaStatus.KEHADIRAN_IZIN -> stringResource(R.string.status_kehadiran_izin)
        KonstantaStatus.KEHADIRAN_SAKIT -> stringResource(R.string.status_kehadiran_sakit)
        KonstantaStatus.KEHADIRAN_TIDAK_HADIR -> stringResource(R.string.status_kehadiran_tidak_hadir)
        else -> status
    }
}

/** Pasangan warna chip status: latar dan teksnya mengikuti tema aplikasi. */
@Composable
fun statusKehadiranChipColors(status: String): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (status) {
        KonstantaStatus.KEHADIRAN_HADIR ->
            scheme.primaryContainer to scheme.onPrimaryContainer
        KonstantaStatus.KEHADIRAN_IZIN ->
            scheme.secondaryContainer to scheme.onSecondaryContainer
        KonstantaStatus.KEHADIRAN_SAKIT ->
            scheme.tertiaryContainer to scheme.onTertiaryContainer
        KonstantaStatus.KEHADIRAN_TIDAK_HADIR ->
            scheme.errorContainer to scheme.onErrorContainer
        else ->
            scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}

/** "2026-12-07 21:15:00" menjadi "7 Des 2026 · 21:15". */
fun formatWaktuPencatatan(value: String?): String {
    val raw = value.orEmpty()
    if (raw.isBlank()) return ""
    val dateLabel = formatTanggalJadwal(raw.take(10))
    val timeLabel = if (raw.length >= 16) raw.substring(11, 16) else ""
    return if (timeLabel.isBlank()) dateLabel else "$dateLabel · $timeLabel"
}
