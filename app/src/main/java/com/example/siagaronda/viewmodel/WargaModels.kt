package com.example.siagaronda.viewmodel

import com.example.siagaronda.modeldata.WargaDto

/** Baris daftar warga untuk LazyColumn modul Manajemen Warga. */
data class WargaListItem(
    val warga: WargaDto
)

fun WargaDto.toListItem(): WargaListItem = WargaListItem(warga = this)
