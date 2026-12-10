package com.example.frd_potato.data.api

import com.example.frd_potato.data.model.UserModel
import com.example.frd_potato.data.model.UserRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.Query

interface UserApiService {
    // POST /users -> Register (menambah 1 baris ke tabel mobile.users)
    @Headers(
        "apikey: " + SupabaseApiClient.API_KEY,
        "Content-Profile: mobile"
    )
    @POST("users")
    suspend fun register(@Body user: UserRequest): Response<Void>

    // GET /users?username=eq.x&password_hash=eq.y -> Login
    // Hasilnya 1 akun kalau cocok, atau list kosong kalau salah
    @Headers(
        "apikey: " + SupabaseApiClient.API_KEY,
        "Accept-Profile: mobile"
    )
    @GET("users?select=id,nama,email,username,role")
    suspend fun login(
        @Query("username") username: String,
        @Query("password_hash") passwordHash: String
    ): List<UserModel>
}