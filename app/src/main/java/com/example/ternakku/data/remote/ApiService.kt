
package com.example.ternakku.data.remote

import com.google.gson.JsonObject
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Header
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface ApiService {

    // =========================
    // AUTHENTICATION
    // =========================

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<RegisterResponse>

    @POST("auth/login")
    suspend fun login(
        @Body request: LoginRequest
    ): Response<LoginResponse>


    // =========================
    // CRUD HEWAN
    // =========================

    @GET("hewan")
    suspend fun getAllHewan(
        @Header("Authorization") token: String
    ): Response<ApiResponse<List<HewanResponse>>>

    @GET("hewan/{id}")
    suspend fun getHewanById(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<ApiResponse<HewanResponse>>

    @POST("hewan")
    suspend fun createHewan(
        @Header("Authorization") token: String,
        @Body request: HewanRequest
    ): Response<ApiResponse<HewanResponse>>

    @PUT("hewan/{id}")
    suspend fun updateHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int,
        @Body request: HewanRequest
    ): Response<ApiResponse<HewanResponse>>

    @DELETE("hewan/{id}")
    suspend fun deleteHewan(
        @Header("Authorization") token: String,
        @Path("id") id: Int
    ): Response<JsonObject>
}
