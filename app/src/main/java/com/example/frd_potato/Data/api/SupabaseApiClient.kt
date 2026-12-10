package com.example.frd_potato.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object SupabaseApiClient {
    // GANTI dengan Project URL Supabase-mu, lalu tambahkan /rest/v1/ di belakangnya
    private const val BASE_URL = "https://vyclpeqjwjawvmduyted.supabase.co/rest/v1/"

    // GANTI dengan Publishable Key dari Supabase (Project Settings › API Keys)
    const val API_KEY = "sb_publishable_oczbuMmipyJyGqpW7D3JrA_fNee8j8u"

    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    // Satu Retrofit dipakai untuk 3 tabel
    val userService: UserApiService by lazy { retrofit.create(UserApiService::class.java) }
    val pinjamanService: PinjamanApiService by lazy { retrofit.create(PinjamanApiService::class.java) }
    val simpananService: SimpananApiService by lazy { retrofit.create(SimpananApiService::class.java) }
}