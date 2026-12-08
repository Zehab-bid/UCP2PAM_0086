
package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.remote.HewanResponse
import com.example.ternakku.data.repository.HewanRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

data class HewanUiState(
    val isLoading: Boolean = false,
    val hewanList: List<HewanResponse> = emptyList(),
    val message: String = "",
    val isError: Boolean = false
)

class HewanViewModel(
    private val repository: HewanRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(HewanUiState())
    val uiState: StateFlow<HewanUiState> = _uiState

    fun loadHewan() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                message = ""
            )

            val result = repository.getAllHewan()

            _uiState.value = result.fold(
                onSuccess = {
                    HewanUiState(hewanList = it)
                },
                onFailure = {
                    HewanUiState(
                        message = it.message ?: "Gagal mengambil data",
                        isError = true
                    )
                }
            )
        }
    }

    fun createHewan(request: HewanRequest) {
        executeMutation { repository.createHewan(request) }
    }

    fun updateHewan(id: Int, request: HewanRequest) {
        executeMutation { repository.updateHewan(id, request) }
    }

    fun deleteHewan(id: Int) {
        executeMutation { repository.deleteHewan(id) }
    }

    private fun executeMutation(
        action: suspend () -> Result<String>
    ) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(
                isLoading = true,
                message = ""
            )

            val result = action()

            result.fold(
                onSuccess = { message ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = message,
                        isError = false
                    )
                    loadHewan()
                },
                onFailure = { error ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        message = error.message ?: "Operasi gagal",
                        isError = true
                    )
                }
            )
        }
    }

    fun clearMessage() {
        _uiState.value = _uiState.value.copy(message = "")
    }
}
