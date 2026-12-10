package com.example.frd_potato.data.api

import com.example.frd_potato.data.model.SimpananModel
import com.example.frd_potato.data.model.SimpananRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.PATCH
import retrofit2.http.POST
import retrofit2.http.Query

interface SimpananApiService {

    // READ: transaksi simpanan milik 1 anggota -> ?username=eq.freddy
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Accept-Profile: mobile")
    @GET("simpanan?select=*&order=created_at.desc")
    suspend fun getSimpananSaya(@Query("username") username: String): List<SimpananModel>

    // CREATE: setor / tarik simpanan
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @POST("simpanan")
    suspend fun tambahSimpanan(@Body data: SimpananRequest): Response<Void>

    // UPDATE: ubah transaksi berdasarkan id -> ?id=eq.5
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @PATCH("simpanan")
    suspend fun ubahSimpanan(@Query("id") id: String, @Body data: SimpananRequest): Response<Void>

    // DELETE: hapus transaksi berdasarkan id -> ?id=eq.5
    @Headers("apikey: " + SupabaseApiClient.API_KEY, "Content-Profile: mobile")
    @DELETE("simpanan")
    suspend fun hapusSimpanan(@Query("id") id: String): Response<Void>
}