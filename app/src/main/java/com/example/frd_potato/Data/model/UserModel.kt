package com.example.frd_potato.data.model

// Data akun dari tabel mobile.users (hasil GET saat Login)
// password_hash sengaja tidak diambil supaya tidak ikut terkirim ke HP
data class UserModel(
    val id: Long,
    val nama: String,
    val email: String,
    val username: String,
    val role: String
)