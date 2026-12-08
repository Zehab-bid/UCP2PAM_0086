
package com.example.ternakku.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.ternakku.data.repository.HewanRepository

class HewanViewModelFactory(
    private val repository: HewanRepository
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(HewanViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return HewanViewModel(repository) as T
        }

        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
