
package com.example.ternakku

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

import androidx.compose.ui.unit.dp
import com.example.ternakku.data.remote.ApiClient
import com.example.ternakku.data.repository.AuthRepository
import com.example.ternakku.ui.screens.auth.AuthScreen
import com.example.ternakku.ui.theme.TernakKuTheme
import com.example.ternakku.ui.viewmodel.AuthViewModel
import com.example.ternakku.ui.viewmodel.AuthViewModelFactory

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        enableEdgeToEdge()

        setContent {
            TernakKuTheme {

                // Membuat repository untuk komunikasi dengan backend
                val repository = remember {
                    AuthRepository(
                        apiService = ApiClient.apiService,
                        context = applicationContext
                    )
                }

                // Membuat ViewModel menggunakan Factory
                val factory = remember {
                    AuthViewModelFactory(repository)
                }

                val authViewModel: AuthViewModel =
                    viewModel(factory = factory)

                // Mengatur perpindahan halaman
                var isLoggedIn by remember {
                    mutableStateOf(false)
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize()
                ) { innerPadding ->

                    if (isLoggedIn) {

                        DashboardScreen(
                            modifier = Modifier.padding(innerPadding)
                        )

                    } else {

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

// Halaman sementara setelah login berhasil
@Composable
fun DashboardScreen(
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Selamat Datang di TernakKU!",
            style = MaterialTheme.typography.headlineSmall
        )

        Spacer(modifier = Modifier.height(12.dp))

        Text(
            text = "Login berhasil. Anda sudah terhubung dengan backend."
        )
    }
}
