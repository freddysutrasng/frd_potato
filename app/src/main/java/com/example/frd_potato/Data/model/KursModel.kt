package com.example.frd_potato.data.model

// Bentuk data JSON dari https://api.frankfurter.dev/v2/rate/USD/IDR
// Contoh: { "date": "2026-12-09", "base": "USD", "quote": "IDR", "rate": 16650.5 }
data class KursModel(
    val date: String,
    val base: String,
    val quote: String,
    val rate: Double
)