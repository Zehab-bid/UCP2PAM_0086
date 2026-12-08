
package com.example.ternakku.ui.screens.hewan

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ternakku.data.remote.HewanRequest
import com.example.ternakku.data.remote.HewanResponse
import com.example.ternakku.ui.viewmodel.HewanViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DashboardScreen(
    viewModel: HewanViewModel,
    onLogout: () -> Unit
) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()

    var showForm by remember { mutableStateOf(false) }
    var selectedHewan by remember { mutableStateOf<HewanResponse?>(null) }
    var deleteTarget by remember { mutableStateOf<HewanResponse?>(null) }

    LaunchedEffect(Unit) {
        viewModel.loadHewan()
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        "TernakKU",
                        fontWeight = FontWeight.Bold
                    )
                },
                actions = {
                    TextButton(onClick = onLogout) {
                        Text("Logout")
                    }
                }
            )
        },
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    selectedHewan = null
                    showForm = true
                }
            ) {
                Text("+")
            }
        }
    ) { padding ->

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
        ) {
            Text(
                "Data Hewan Ternak",
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(12.dp))

            if (state.message.isNotBlank()) {
                Text(
                    text = state.message,
                    color = if (state.isError)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.primary
                )
                Spacer(Modifier.height(8.dp))
            }

            when {
                state.isLoading && state.hewanList.isEmpty() -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        CircularProgressIndicator()
                    }
                }

                state.hewanList.isEmpty() -> {
                    Box(
                        Modifier.fillMaxSize(),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("Belum ada data hewan.")
                            TextButton(onClick = { viewModel.loadHewan() }) {
                                Text("Muat ulang")
                            }
                        }
                    }
                }

                else -> {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(
                            items = state.hewanList,
                            key = { it.id }
                        ) { hewan ->
                            HewanCard(
                                hewan = hewan,
                                onEdit = {
                                    selectedHewan = hewan
                                    showForm = true
                                },
                                onDelete = {
                                    deleteTarget = hewan
                                }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showForm) {
        HewanFormDialog(
            hewan = selectedHewan,
            onDismiss = { showForm = false },
            onSave = { request ->
                val current = selectedHewan

                if (current == null) {
                    viewModel.createHewan(request)
                } else {
                    viewModel.updateHewan(current.id, request)
                }

                showForm = false
            }
        )
    }

    deleteTarget?.let { hewan ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            title = { Text("Hapus Data Hewan") },
            text = {
                Text("Yakin ingin menghapus ${hewan.nama}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        viewModel.deleteHewan(hewan.id)
                        deleteTarget = null
                    }
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) {
                    Text("Batal")
                }
            }
        )
    }
}

@Composable
fun HewanCard(
    hewan: HewanResponse,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(
            defaultElevation = 2.dp
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                hewan.nama,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )

            Spacer(Modifier.height(6.dp))

            Text("Jenis: ${hewan.jenis}")
            Text("Tanggal lahir: ${hewan.tanggal_lahir ?: "-"}")
            Text("Harga: Rp ${hewan.harga}")
            Text("Status: ${hewan.status}")

            Spacer(Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End
            ) {
                TextButton(onClick = onEdit) {
                    Text("Edit")
                }

                TextButton(
                    onClick = onDelete,
                    colors = ButtonDefaults.textButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Text("Hapus")
                }
            }
        }
    }
}

@Composable
fun HewanFormDialog(
    hewan: HewanResponse?,
    onDismiss: () -> Unit,
    onSave: (HewanRequest) -> Unit
) {
    var nama by remember(hewan?.id) {
        mutableStateOf(hewan?.nama ?: "")
    }
    var jenis by remember(hewan?.id) {
        mutableStateOf(hewan?.jenis ?: "")
    }
    var tanggalLahir by remember(hewan?.id) {
        mutableStateOf(hewan?.tanggal_lahir ?: "")
    }
    var harga by remember(hewan?.id) {
        mutableStateOf(hewan?.harga?.toString() ?: "")
    }
    var status by remember(hewan?.id) {
        mutableStateOf(hewan?.status ?: "tersedia")
    }
    var statusExpanded by remember { mutableStateOf(false) }
    var formError by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(if (hewan == null) "Tambah Hewan" else "Edit Hewan")
        },
        text = {
            Column(
                modifier = Modifier
                    .heightIn(max = 450.dp)
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = nama,
                    onValueChange = { nama = it },
                    label = { Text("Nama hewan") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = jenis,
                    onValueChange = { jenis = it },
                    label = { Text("Jenis hewan") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = tanggalLahir,
                    onValueChange = { tanggalLahir = it },
                    label = { Text("Tanggal lahir (YYYY-MM-DD)") },
                    placeholder = { Text("2026-01-15") },
                    singleLine = true
                )

                OutlinedTextField(
                    value = harga,
                    onValueChange = { harga = it.filter(Char::isDigit) },
                    label = { Text("Harga (angka)") },
                    singleLine = true
                )

                Box {
                    OutlinedTextField(
                        value = status,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text("Status") },
                        modifier = Modifier.fillMaxWidth()
                    )

                    Box(
                        Modifier
                            .matchParentSize()
                            .padding(top = 8.dp)
                    ) {
                        TextButton(
                            onClick = { statusExpanded = true },
                            modifier = Modifier.fillMaxSize()
                        ) {
                            Text("")
                        }
                    }

                    DropdownMenu(
                        expanded = statusExpanded,
                        onDismissRequest = { statusExpanded = false }
                    ) {
                        listOf("tersedia", "terjual").forEach { option ->
                            DropdownMenuItem(
                                text = { Text(option) },
                                onClick = {
                                    status = option
                                    statusExpanded = false
                                }
                            )
                        }
                    }
                }

                if (formError.isNotBlank()) {
                    Text(
                        formError,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            TextButton(
                onClick = {
                    val hargaInt = harga.toIntOrNull()

                    when {
                        nama.isBlank() || jenis.isBlank() ->
                            formError = "Nama dan jenis wajib diisi"

                        hargaInt == null ->
                            formError = "Harga harus berupa angka"

                        tanggalLahir.isNotBlank() &&
                                !tanggalLahir.matches(
                                    Regex("""\d{4}-\d{2}-\d{2}""")
                                ) ->
                            formError = "Format tanggal harus YYYY-MM-DD"

                        else -> {
                            onSave(
                                HewanRequest(
                                    nama = nama.trim(),
                                    jenis = jenis.trim(),
                                    tanggal_lahir = tanggalLahir.ifBlank { null },
                                    harga = hargaInt,
                                    status = status
                                )
                            )
                        }
                    }
                }
            ) {
                Text("Simpan")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Batal")
            }
        }
    )
}
