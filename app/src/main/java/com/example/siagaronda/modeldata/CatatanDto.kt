package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

/** Catatan kejadian sesuai serializer backend (SRS B.5). */
@Serializable
data class CatatanDto(
    val id: Long,
    val userId: Long,
    val judul: String,
    val deskripsi: String,
    val waktuKejadian: String? = null,
    val tanggalKejadian: String? = null,
    val fotoNama: String? = null,
    val pemilik: WargaRingkasDto? = null,
    val isMine: Boolean = false
)
