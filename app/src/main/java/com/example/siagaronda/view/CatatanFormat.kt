package com.example.siagaronda.view

import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Tanggal kejadian "yyyy-MM-dd" dari waktu kejadian backend, apa pun pemisahnya. */
fun tanggalDariWaktuKejadian(value: String?): String? =
    value?.takeIf { it.length >= 10 }?.substring(0, 10)

/** Jam kejadian "HH:mm" dari waktu kejadian backend "yyyy-MM-dd HH:mm:ss". */
fun jamDariWaktuKejadian(value: String?): String? =
    value?.takeIf { it.length >= 16 }?.substring(11, 16)

fun formatTanggalKejadian(value: String?): String {
    val tanggal = tanggalDariWaktuKejadian(value)
    val parsed = parseTanggalJadwal(tanggal) ?: return value.orEmpty()
    return parsed.format(DateTimeFormatter.ofPattern("EEEE, d MMMM yyyy", Locale("id", "ID")))
}

fun formatTanggalPendekKejadian(value: String?): String {
    val tanggal = tanggalDariWaktuKejadian(value)
    val parsed = parseTanggalJadwal(tanggal) ?: return value.orEmpty()
    return parsed.format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale("id", "ID")))
}

fun formatJamKejadian(value: String?): String = jamDariWaktuKejadian(value).orEmpty()

/** String tanggal ISO untuk state form dari nilai waktu kejadian backend. */
fun tanggalIsoDariWaktuKejadian(value: String?): String =
    tanggalDariWaktuKejadian(value) ?: LocalDate.now().toString()
