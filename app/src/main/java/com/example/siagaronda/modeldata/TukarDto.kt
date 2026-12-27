package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

/** Tukar giliran sesuai serializer backend (SRS B.5). */
@Serializable
data class TukarDto(
    val id: Long,
    val jadwalId: Long,
    val pengajuId: Long,
    val penggantiId: Long,
    val alasan: String,
    val status: String,
    val jadwal: JadwalRingkasDto? = null,
    val pengaju: WargaRingkasDto? = null,
    val pengganti: WargaRingkasDto? = null
)
