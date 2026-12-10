package com.example.frd_potato.data.api

import com.example.frd_potato.data.model.PinjamanModel
import com.example.frd_potato.data.model.PinjamanRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface PinjamanApiService {

    // READ: 5 pengajuan terbaru semua anggota (dipakai di Beranda)
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Accept-Profile: mobile")
    @GET("pinjaman?select=*&order=created_at.desc&limit=5")
    suspend fun getPinjamanTerbaru(): List<PinjamanModel>

    // READ: pinjaman milik 1 anggota -> ?username=eq.freddy
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Accept-Profile: mobile")
    @GET("pinjaman?select=*&order=created_at.desc")
    suspend fun getPinjamanSaya(@Query("username") username: String): List<PinjamanModel>

    // CREATE: ajukan pinjaman baru
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @POST("pinjaman")
    suspend fun tambahPinjaman(@Body data: PinjamanRequest): Response<Void>

    // UPDATE: ubah pinjaman berdasarkan id -> ?id=eq.5
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @PATCH("pinjaman")
    suspend fun ubahPinjaman(@Query("id") id: String, @Body data: PinjamanRequest): Response<Void>

    // DELETE: hapus pinjaman berdasarkan id -> ?id=eq.5
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @DELETE("pinjaman")
    suspend fun hapusPinjaman(@Query("id") id: String): Response<Void>
}