
package com.example.ternakku.data.repository

import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.ApiResponse
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.remote.HewanResponse
import com.google.gson.JsonParser

class HewanRepository(
    private val apiService: ApiService,
    private val authRepository: AuthRepository
) {

    private fun authorizationToken(): String {
        val token = authRepository.getToken()
            ?: throw Exception("Sesi login berakhir. Silakan login kembali.")

        return "Bearer $token"
    }

    suspend fun getAllHewan(): Result<List<HewanResponse>> {
        return try {
            val response = apiService.getAllHewan(authorizationToken())

            if (response.isSuccessful) {
                val data = response.body()?.data
                    ?: emptyList()

                Result.success(data)
            } else {
                Result.failure(Exception(errorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun createHewan(request: HewanRequest): Result<String> {
        return try {
            val response = apiService.createHewan(
                authorizationToken(),
                request
            )

            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Hewan berhasil ditambahkan")
            } else {
                Result.failure(Exception(errorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateHewan(
        id: Int,
        request: HewanRequest
    ): Result<String> {
        return try {
            val response = apiService.updateHewan(
                authorizationToken(),
                id,
                request
            )

            if (response.isSuccessful) {
                Result.success(response.body()?.message ?: "Data hewan berhasil diperbarui")
            } else {
                Result.failure(Exception(errorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteHewan(id: Int): Result<String> {
        return try {
            val response = apiService.deleteHewan(
                authorizationToken(),
                id
            )

            if (response.isSuccessful) {
                Result.success("Data hewan berhasil dihapus")
            } else {
                Result.failure(Exception(errorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private fun errorMessage(body: String?): String {
        if (body.isNullOrBlank()) return "Terjadi kesalahan pada server"

        return try {
            val json = JsonParser.parseString(body).asJsonObject
            json.get("message")?.asString ?: "Permintaan gagal"
        } catch (e: Exception) {
            "Permintaan gagal"
        }
    }
}
