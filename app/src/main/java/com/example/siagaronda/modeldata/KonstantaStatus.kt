package com.example.siagaronda.modeldata

/**
 * Nilai enum kontrak API sesuai SRS dan konstanta backend.
 * Satu tempat untuk semua literal status agar mudah ditelusuri saat wawancara.
 */
object KonstantaStatus {
    const val KEHADIRAN_HADIR = "hadir"
    const val KEHADIRAN_IZIN = "izin"
    const val KEHADIRAN_SAKIT = "sakit"
    const val KEHADIRAN_TIDAK_HADIR = "tidak_hadir"

    const val JADWAL_TERJADWAL = "terjadwal"
    const val JADWAL_SELESAI = "selesai"
    const val JADWAL_DIBATALKAN = "dibatalkan"

    const val SHIFT_1 = "shift_1"
    const val SHIFT_2 = "shift_2"

    const val TUKAR_MENUNGGU = "menunggu"
    const val TUKAR_DISETUJUI = "disetujui"
    const val TUKAR_DITOLAK = "ditolak"
    const val PERAN_DITERIMA = "diterima"
    const val PERAN_DIAJUKAN = "diajukan"
}
