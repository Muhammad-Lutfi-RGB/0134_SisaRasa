package com.sisarasa.app.ui.screens.resep

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.viewmodel.ResepFormViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResepFormScreen(
    resepId: Int,
    viewModel: ResepFormViewModel,
    onNavigateBack: () -> Unit,
    onSaved: (Int) -> Unit
) {
    LaunchedEffect(resepId) {
        viewModel.initForm(resepId)
    }

    LaunchedEffect(viewModel.savedResepId) {
        viewModel.savedResepId?.let { onSaved(it) }
    }

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            TopAppBar(
                title = { Text(if (resepId > 0) "Edit Resep" else "Tambah Resep") },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Kembali")
                    }
                }
            )
        }
    ) { padding ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.padding(padding)) {
                LoadingView("Memuat data resep...")
            }
            return@Scaffold
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            OutlinedTextField(
                value = viewModel.judul,
                onValueChange = { viewModel.judul = it; viewModel.clearError() },
                label = { Text("Judul Resep") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.deskripsi,
                onValueChange = { viewModel.deskripsi = it; viewModel.clearError() },
                label = { Text("Deskripsi Singkat") },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = viewModel.porsi,
                    onValueChange = { viewModel.porsi = it.filter(Char::isDigit) },
                    label = { Text("Porsi") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.waktuMasak,
                    onValueChange = { viewModel.waktuMasak = it.filter(Char::isDigit) },
                    label = { Text("Waktu (menit)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = viewModel.langkahMasak,
                onValueChange = { viewModel.langkahMasak = it; viewModel.clearError() },
                label = { Text("Langkah Memasak") },
                minLines = 4,
                maxLines = 8,
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(4.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Bahan-Bahan Dinamis (${viewModel.bahanRows.size})",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(onClick = { viewModel.addBahanRow() }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Tambah")
                }
            }

            viewModel.bahanRows.forEachIndexed { index, row ->
                key(row.rowId) {
                    Card(
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Bahan #${index + 1}",
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.SemiBold
                                )
                                if (viewModel.bahanRows.size > 1) {
                                    IconButton(
                                        onClick = { viewModel.removeBahanRow(row.rowId) },
                                        modifier = Modifier.size(28.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.Delete,
                                            contentDescription = "Hapus bahan",
                                            tint = MaterialTheme.colorScheme.error,
                                            modifier = Modifier.size(18.dp)
                                        )
                                    }
                                }
                            }
                            OutlinedTextField(
                                value = row.namaBahan,
                                onValueChange = { value ->
                                    viewModel.updateBahanRow(row.rowId) { it.copy(namaBahan = value) }
                                },
                                label = { Text("Nama Bahan") },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = row.jumlah,
                                    onValueChange = { value ->
                                        viewModel.updateBahanRow(row.rowId) { it.copy(jumlah = value) }
                                    },
                                    label = { Text("Jumlah") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = row.satuan,
                                    onValueChange = { value ->
                                        viewModel.updateBahanRow(row.rowId) { it.copy(satuan = value) }
                                    },
                                    label = { Text("Satuan") },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Checkbox(
                                    checked = row.isBahanUtama,
                                    onCheckedChange = { checked ->
                                        viewModel.updateBahanRow(row.rowId) { it.copy(isBahanUtama = checked) }
                                    }
                                )
                                Text("Tandai sebagai bahan utama", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                    }
                }
            }

            viewModel.errorMessage?.let { msg ->
                Text(
                    text = msg,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedButton(
                    onClick = { viewModel.saveResep("PRIVATE") },
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Simpan Draft")
                }
                Button(
                    onClick = { viewModel.saveResep("PENDING") },
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Ajukan Publikasi")
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}