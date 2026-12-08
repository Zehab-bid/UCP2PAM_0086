
package com.example.ternakku.data.repository

import android.content.Context
import com.example.ternakku.data.remote.ApiService
import com.example.ternakku.data.remote.LoginRequest
import com.example.ternakku.data.remote.LoginResponse
import com.example.ternakku.data.remote.RegisterRequest
import com.google.gson.JsonParser

class AuthRepository(
    private val apiService: ApiService,
    context: Context
) {
    private val preferences = context.getSharedPreferences(
        "ternakku_session",
        Context.MODE_PRIVATE
    )

    suspend fun register(request: RegisterRequest): Result<String> {
        return try {
            val response = apiService.register(request)

            if (response.isSuccessful) {
                Result.success(
                    response.body()?.message ?: "Registrasi berhasil"
                )
            } else {
                Result.failure(Exception(getErrorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun login(request: LoginRequest): Result<LoginResponse> {
        return try {
            val response = apiService.login(request)

            if (response.isSuccessful) {
                val result = response.body()
                    ?: return Result.failure(Exception("Respons login kosong"))

                // Simpan JWT untuk digunakan pada fitur CRUD Hewan
                preferences.edit()
                    .putString("token", result.token)
                    .putString("user_id", result.user.id)
                    .putString("username", result.user.username)
                    .apply()

                Result.success(result)
            } else {
                Result.failure(Exception(getErrorMessage(response.errorBody()?.string())))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun getToken(): String? {
        return preferences.getString("token", null)
    }

    fun logout() {
        preferences.edit().clear().apply()
    }

    private fun getErrorMessage(errorBody: String?): String {
        if (errorBody.isNullOrBlank()) {
            return "Terjadi kesalahan pada server"
        }

        return try {
            val json = JsonParser.parseString(errorBody).asJsonObject
            json.get("message")?.asString ?: "Permintaan gagal"
        } catch (e: Exception) {
            "Permintaan gagal"
        }
    }
}
