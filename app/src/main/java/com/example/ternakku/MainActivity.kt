
package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.data.repository.HewanRepository
import com.example.ternakku.ui.screens.auth.AuthScreen
import com.example.ternakku.ui.screens.hewan.DashboardScreen
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.AuthViewModelFactory
import com.example.ternakku.ui.viewmodel.HewanViewModel
import com.example.ternakku.ui.viewmodel.HewanViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            TernakKuTheme {

                // Repository Authentication
                val repository = remember {
                    AuthRepository(
                        apiService = ApiClient.apiService,
                        context = applicationContext
                    )
                }

                // Factory Authentication
                val factory = remember {
                    AuthViewModelFactory(repository)
                }

                // ViewModel Authentication
                val authViewModel: AuthViewModel =
                    viewModel(factory = factory)

                // Repository Hewan
                val hewanRepository = remember {
                    HewanRepository(
                        apiService = ApiClient.apiService,
                        authRepository = repository
                    )
                }

                // Factory Hewan
                val hewanFactory = remember {
                    HewanViewModelFactory(hewanRepository)
                }

                // ViewModel Hewan
                val hewanViewModel: HewanViewModel =
                    viewModel(factory = hewanFactory)

                // Mengatur perpindahan halaman
                var isLoggedIn by remember {
                    mutableStateOf(false)
                }

                if (isLoggedIn) {

                    // Halaman Dashboard Hewan
                    DashboardScreen(
                        viewModel = hewanViewModel,
                        onLogout = {
                            authViewModel.logout()
                            isLoggedIn = false
                        }
                    )

                } else {

                    // Halaman Login dan Register
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .safeDrawingPadding()
                    ) {
                        AuthScreen(
                            viewModel = authViewModel,
                            onLoginSuccess = {
                                isLoggedIn = true
                            }
                        )
                    }
                }
            }
        }
    }
}
