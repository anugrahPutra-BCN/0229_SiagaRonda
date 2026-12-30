package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

/** Kehadiran sesuai serializer backend (SRS B.5). */
@Serializable
data class KehadiranDto(
    val id: Long,
    val jadwalId: Long,
    val userId: Long,
    val status: String,
    val statusLabel: String? = null,
    val waktuPencatatan: String? = null,
    val tanggal: String? = null,
    val shift: String? = null,
    val pos: String? = null,
    val jadwalStatus: String? = null,
    val warga: WargaRingkasDto? = null
)

/** Body POST /kehadiran khusus Ketua RT. Server memvalidasi peserta dan duplikasi. */
@Serializable
data class KehadiranCreateRequest(
    val jadwalId: Long,
    val userId: Long,
    val status: String
)

/** Body PUT /kehadiran/:id khusus Ketua RT. */
@Serializable
data class KehadiranUpdateRequest(
    val status: String
)
