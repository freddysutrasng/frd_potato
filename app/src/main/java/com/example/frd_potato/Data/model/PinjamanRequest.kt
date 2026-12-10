package com.example.frd_potato.data.model

// Data yang dikirim ke tabel mobile.pinjaman (POST tambah / PATCH ubah)
// Field yang null tidak ikut dikirim, jadi PATCH hanya mengubah field yang diisi
data class PinjamanRequest(
    val username: String? = null,
    val nama_anggota: String? = null,
    val nominal: Long? = null,
    val tenor: Int? = null,
    val keperluan: String? = null,
    val status: String? = null
)