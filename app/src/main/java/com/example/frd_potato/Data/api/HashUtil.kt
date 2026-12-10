package com.example.frd_potato.data.api

import java.security.MessageDigest

// Dipakai Register dan Login supaya password diubah dengan cara yang sama
object HashUtil {
    fun sha256(teks: String): String {
        val bytes = MessageDigest.getInstance("SHA-256").digest(teks.toByteArray())
        return bytes.joinToString("") { "%02x".format(it) }
    }
}