package com.example.frd_potato.data.api

import com.example.frd_potato.data.model.KursModel
import retrofit2.http.GET

interface KursApiService {
    // GET https://api.frankfurter.dev/v2/rate/USD/IDR
    @GET("rate/USD/IDR")
    suspend fun getKurs(): KursModel
}