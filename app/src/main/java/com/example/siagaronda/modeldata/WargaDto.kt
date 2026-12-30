package com.example.siagaronda.modeldata

import kotlinx.serialization.Serializable

/** Item daftar/detail warga dari GET /warga dan GET /warga/:id khusus Ketua RT. */
@Serializable
data class WargaDto(
    val id: Long,
    val nama: String,
    val username: String,
    val noHp: String? = null,
    val alamat: String? = null,
    // Daftar dasar untuk Warga (picker calon pengganti) tidak membawa role.
    val role: String = "",
    val isActive: Boolean = true,
    val createdAt: String? = null,
    val updatedAt: String? = null
)

/** Ringkasan warga dari respons POST/PUT /warga. */
@Serializable
data class WargaSummaryDto(
    val id: Long,
    val nama: String,
    val username: String,
    val noHp: String? = null,
    val alamat: String? = null,
    val role: String
)

@Serializable
data class WargaCreateRequest(
    val nama: String,
    val username: String,
    val password: String,
    val noHp: String,
    val alamat: String
)

@Serializable
data class WargaUpdateRequest(
    val nama: String? = null,
    val username: String? = null,
    val noHp: String? = null,
    val alamat: String? = null,
    val password: String? = null
)

/** Data hasil DELETE /warga/:id: { id, mode } — mode "soft" bila warga dinonaktifkan karena riwayat. */
@Serializable
data class WargaDeleteData(
    val id: Long,
    val mode: String
)
