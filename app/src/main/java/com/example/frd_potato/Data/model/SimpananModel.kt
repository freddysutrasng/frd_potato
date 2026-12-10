package com.example.frd_potato.data.model

// Bentuk data satu baris tabel mobile.simpanan (hasil GET)
data class SimpananModel(
    val id: Long,
    val username: String?,
    val nama_anggota: String,
    val jenis: String,       // Pokok / Wajib / Sukarela
    val tipe: String,        // Setor / Tarik
    val nominal: Long,
    val keterangan: String?,
    val created_at: String
)

// Data yang dikirim ke tabel mobile.simpanan (POST tambah / PATCH ubah)
data class SimpananRequest(
    val username: String? = null,
    val nama_anggota: String? = null,
    val jenis: String? = null,
    val tipe: String? = null,
    val nominal: Long? = null,
    val keterangan: String? = null
)