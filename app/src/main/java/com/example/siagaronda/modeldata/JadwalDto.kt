package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

/** Ringkasan warga yang dipakai di beberapa respons (kehadiran, tukar, catatan). */
@Serializable
data class WargaRingkasDto(
    val id: Long,
    val nama: String,
    val username: String
)

/** Peserta jadwal sesuai serializer backend (SRS B.5). */
@Serializable
data class PesertaDto(
    val userId: Long,
    val nama: String,
    val username: String,
    val noHp: String? = null
)

/** Jadwal ronda sesuai serializer backend (SRS B.5). */
@Serializable
data class JadwalDto(
    val id: Long,
    val tanggal: String,
    val shift: String,
    val shiftLabel: String? = null,
    val pos: String,
    val status: String,
    val peserta: List<PesertaDto> = emptyList()
)

/** Ringkasan jadwal yang ditempel pada respons tukar giliran. */
@Serializable
data class JadwalRingkasDto(
    val id: Long,
    val tanggal: String,
    val shift: String,
    val pos: String,
    val status: String
)

/** Body POST /jadwal khusus Ketua RT. Server memvalidasi peserta aktif dan anti-bentrok tanggal+shift. */
@Serializable
data class JadwalCreateRequest(
    val tanggal: String,
    val shift: String,
    val pos: String,
    val status: String? = null,
    val peserta: List<Long>
)

/** Body PUT /jadwal/:id khusus Ketua RT. Bidang null berarti tidak diubah di server. */
@Serializable
data class JadwalUpdateRequest(
    val tanggal: String? = null,
    val shift: String? = null,
    val pos: String? = null,
    val status: String? = null,
    val peserta: List<Long>? = null
)
