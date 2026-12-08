package com.example.ternakku.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object ApiClient {

    // Alamat backend untuk Android Emulator
    private const val BASE_URL = "http://10.0.2.2:3000/api/v1/"

    // Menampilkan request dan response di Logcat
    private val logging = HttpLoggingInterceptor().apply {
        level = HttpLoggingInterceptor.Level.BODY
    }

    // Konfigurasi OkHttp
    private val client = OkHttpClient.Builder()
        .addInterceptor(logging)
        .build()

    // Konfigurasi Retrofit
    val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(BASE_URL)
        .client(client)
        .addConverterFactory(GsonConverterFactory.create())
        .build()
}