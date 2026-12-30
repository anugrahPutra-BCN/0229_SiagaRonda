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

/** Body POST /tukar-giliran dari Warga pengaju (FR-TKG-01, FR-TKG-09). */
@Serializable
data class TukarCreateRequest(
    val jadwalId: Long,
    val penggantiId: Long,
    val alasan: String
)

/** Body PUT /tukar-giliran/:id dari pengaju selama masih menunggu. */
@Serializable
data class TukarUpdateRequest(
    val penggantiId: Long? = null,
    val alasan: String? = null
)

/** Body PUT /tukar-giliran/:id/keputusan dari calon pengganti. */
@Serializable
data class TukarKeputusanRequest(
    val keputusan: String
)
