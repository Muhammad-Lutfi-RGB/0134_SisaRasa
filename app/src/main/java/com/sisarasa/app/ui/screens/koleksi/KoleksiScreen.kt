package com.sisarasa.app.ui.screens.koleksi

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.data.model.KoleksiDto
import com.sisarasa.app.ui.components.EmptyStateView
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.components.StatusBadge
import com.sisarasa.app.ui.viewmodel.KoleksiViewModel

@Composable
fun KoleksiScreen(
    viewModel: KoleksiViewModel,
    onResepClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    var editingItem by remember { mutableStateOf<KoleksiDto?>(null) }
    var deletingItem by remember { mutableStateOf<KoleksiDto?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadKoleksi()
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel.infoMessage) {
        viewModel.infoMessage?.let {
            onShowSnackbar(it)
            viewModel.clearInfo()
        }
    }

    when {
        viewModel.isLoading && viewModel.koleksiList.isEmpty() -> {
            LoadingView("Memuat koleksi pribadi...")
        }
        viewModel.errorMessage != null && viewModel.koleksiList.isEmpty() -> {
            ErrorStateView(
                message = viewModel.errorMessage ?: "Gagal memuat koleksi.",
                onRetry = { viewModel.loadKoleksi() }
            )
        }
        viewModel.koleksiList.isEmpty() -> {
            EmptyStateView(
                icon = Icons.Default.Bookmark,
                title = "Koleksi masih kosong",
                subtitle = "Tekan ikon bookmark pada resep di Beranda untuk menyimpannya di sini."
            )
        }
        else -> {
            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(viewModel.koleksiList, key = { it.id }) { item ->
                    Card(
                        onClick = { onResepClick(item.resepId) },
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                    ) {
                        Column(modifier = Modifier.padding(16.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusBadge(status = item.statusPublikasi)
                                Text(
                                    text = "oleh ${item.penulis}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = item.judul,
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = item.deskripsi,
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )

                            Spacer(modifier = Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Schedule, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${item.waktuMasakMenit} mnt", style = MaterialTheme.typography.labelMedium)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Icon(Icons.Default.Restaurant, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("${item.porsi} porsi", style = MaterialTheme.typography.labelMedium)
                                }
                            }

                            if (!item.catatanPribadi.isNullOrBlank()) {
                                Spacer(modifier = Modifier.height(8.dp))
                                Surface(
                                    color = MaterialTheme.colorScheme.secondaryContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    modifier = Modifier.fillMaxWidth()
                                ) {
                                    Text(
                                        text = "Catatan pribadi: ${item.catatanPribadi}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                                    )
                                }
                            }

                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(onClick = { editingItem = item }) {
                                    Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(if (item.catatanPribadi.isNullOrBlank()) "Catatan" else "Edit Catatan")
                                }
                                TextButton(
                                    onClick = { deletingItem = item },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Hapus")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    editingItem?.let { target ->
        var catatan by remember(target.id) { mutableStateOf(target.catatanPribadi.orEmpty()) }
        AlertDialog(
            onDismissRequest = { editingItem = null },
            title = { Text("Catatan Pribadi") },
            text = {
                OutlinedTextField(
                    value = catatan,
                    onValueChange = { catatan = it },
                    label = { Text("Catatan untuk \"${target.judul}\"") },
                    placeholder = { Text("Misal: kurangi cabe, tambah kecap") },
                    minLines = 2,
                    maxLines = 4,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.updateCatatan(target.id, catatan) { editingItem = null }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { editingItem = null }) { Text("Batal") }
            }
        )
    }

    deletingItem?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingItem = null },
            title = { Text("Hapus dari Koleksi?") },
            text = { Text("Resep \"${target.judul}\" akan dihapus dari koleksi pribadimu.") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingItem = null
                        viewModel.deleteKoleksi(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingItem = null }) { Text("Batal") }
            }
        )
    }
}