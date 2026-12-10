package com.example.frd_potato.data.model

// Bentuk data satu baris tabel mobile.pinjaman di Supabase
// Nama variabel sama persis dengan nama kolom supaya Gson bisa membacanya
data class PinjamanModel(
    val id: Long,
    val nama_anggota: String,
    val nominal: Long,
    val tenor: Int,
    val keperluan: String,
    val status: String,      // Menunggu / Disetujui / Ditolak / Lunas (sesuai grand design)
    val created_at: String
)