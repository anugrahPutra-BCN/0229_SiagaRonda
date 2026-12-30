package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class RekapRingkasanDto(
    val totalTugas: Int = 0,
    val hadir: Int = 0,
    val izin: Int = 0,
    val sakit: Int = 0,
    val tidakHadir: Int = 0,
    val belumDicatat: Int = 0,
    val totalJadwal: Int = 0,
    val persentaseKehadiran: Double = 0.0,
    val kosong: Boolean = false
)

/** Rekap satu periode: hanya ringkasan total sesuai SRS 3.7 (FR-REK-01/02). */
@Serializable
data class RekapDataDto(
    val periode: String = "",
    val ringkasan: RekapRingkasanDto = RekapRingkasanDto()
)
