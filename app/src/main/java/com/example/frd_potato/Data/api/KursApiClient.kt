package com.example.frd_potato.data.api

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object KursApiClient {
    private const val BASE_URL = "https://api.frankfurter.dev/v2/"

    val apiService: KursApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(KursApiService::class.java)
    }
}