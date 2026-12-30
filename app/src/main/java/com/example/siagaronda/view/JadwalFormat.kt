package com.example.siagaronda.view

import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.example.siagaronda.R
import com.example.siagaronda.modeldata.KonstantaStatus
import com.example.siagaronda.modeldata.PesertaDto
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

fun parseTanggalJadwal(value: String?): LocalDate? =
    runCatching { LocalDate.parse(value) }.getOrNull()

@Composable
fun statusJadwalLabel(status: String): String {
    return when (status) {
        KonstantaStatus.JADWAL_TERJADWAL -> stringResource(R.string.jadwal_status_terjadwal)
        KonstantaStatus.JADWAL_SELESAI -> stringResource(R.string.jadwal_status_selesai)
        KonstantaStatus.JADWAL_DIBATALKAN -> stringResource(R.string.jadwal_status_dibatalkan)
        else -> status
    }
}

/** Pasangan warna chip status jadwal agar tiap status mudah dibedakan sekilas. */
@Composable
fun statusJadwalChipColors(status: String): Pair<Color, Color> {
    val scheme = MaterialTheme.colorScheme
    return when (status) {
        KonstantaStatus.JADWAL_TERJADWAL ->
            scheme.primaryContainer to scheme.onPrimaryContainer
        KonstantaStatus.JADWAL_SELESAI ->
            scheme.secondaryContainer to scheme.onSecondaryContainer
        KonstantaStatus.JADWAL_DIBATALKAN ->
            scheme.errorContainer to scheme.onErrorContainer
        else ->
            scheme.surfaceVariant to scheme.onSurfaceVariant
    }
}

@Composable
fun shiftJadwalLabel(shift: String?): String {
    return when (shift) {
        KonstantaStatus.SHIFT_1 -> stringResource(R.string.jadwal_shift_1)
        KonstantaStatus.SHIFT_2 -> stringResource(R.string.jadwal_shift_2)
        else -> shift.orEmpty()
    }
}

@Composable
fun pesertaRingkasLabel(peserta: List<PesertaDto>): String {
    val names = peserta.map { it.nama }
    return when {
        names.isEmpty() -> ""
        names.size == 1 -> names.first()
        names.size == 2 -> stringResource(R.string.format_dua_bagian, names[0], names[1])
        else -> stringResource(
            R.string.dashboard_participants_short,
            names[0],
            names[1],
            names.size - 2
        )
    }
}

fun formatTanggalJadwal(value: String?): String {
    val parsed = parseTanggalJadwal(value) ?: return value.orEmpty()
    return parsed.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID")))
}

fun formatHariTanggalJadwal(value: String?): String {
    val parsed = parseTanggalJadwal(value) ?: return value.orEmpty()
    return parsed.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID")))
}

fun formatNomorTanggal(value: String?): String =
    parseTanggalJadwal(value)?.dayOfMonth?.toString().orEmpty()

fun formatBulanTanggal(value: String?): String {
    val parsed = parseTanggalJadwal(value) ?: return ""
    return parsed.format(DateTimeFormatter.ofPattern("MMM", Locale("id", "ID")))
        .uppercase(Locale("id", "ID"))
}
