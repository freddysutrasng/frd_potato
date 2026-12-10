package com.example.frd_potato.data.model

// Data yang dikirim ke tabel mobile.users saat Register (POST)
data class UserRequest(
    val nama: String,
    val email: String,
    val username: String,
    val password_hash: String
)