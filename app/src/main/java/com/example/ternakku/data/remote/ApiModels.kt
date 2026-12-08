
package com.example.ternakku.data.remote

// Request Register
data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String
)

// Request Login
data class LoginRequest(
    val email: String,
    val password: String
)

// Response Register
data class RegisterResponse(
    val message: String,
    val data: UserData
)

// Response Login
data class LoginResponse(
    val message: String,
    val token: String,
    val user: UserData
)

// Data User
data class UserData(
    val id: String,
    val username: String,
    val email: String? = null
)

// Response umum CRUD Hewan
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T? = null
)

// Request tambah dan ubah Hewan
data class HewanRequest(
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)

// Response data Hewan
data class HewanResponse(
    val id: Int,
    val nama: String,
    val jenis: String,
    val tanggal_lahir: String?,
    val harga: Int,
    val status: String
)
