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
    val isMine: Boolean = false,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/**
 * Body POST /catatan dari Warga pemilik (FR-CKJ-01).
 * [fotoNama] hanya nama berkas foto di penyimpanan lokal perangkat;
 * berkasnya sendiri tidak pernah diunggah ke server (FR-CKJ-07).
 */
@Serializable
data class CatatanCreateRequest(
    val judul: String,
    val deskripsi: String,
    val waktuKejadian: String,
    val fotoNama: String? = null
)

/** Body PUT /catatan/:id dari Warga pemilik (FR-CKJ-03). */
@Serializable
data class CatatanUpdateRequest(
    val judul: String? = null,
    val deskripsi: String? = null,
    val waktuKejadian: String? = null,
    val fotoNama: String? = null
)
