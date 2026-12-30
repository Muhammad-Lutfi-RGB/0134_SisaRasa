package com.sisarasa.app.ui.screens.admin

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AdminPanelSettings
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.ui.components.EmptyStateView
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.components.ResepCard
import com.sisarasa.app.ui.theme.*
import com.sisarasa.app.ui.viewmodel.AdminViewModel

@Composable
fun AdminModerasiScreen(
    viewModel: AdminViewModel,
    onResepClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    var targetModerasi by remember { mutableStateOf<Pair<ResepDto, String>?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadAll()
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

    val statusFilters = listOf(
        "PENDING" to "PENDING",
        "APPROVED" to "APPROVED",
        "REJECTED" to "REJECTED",
        "PRIVATE" to "PRIVATE",
        null to "Semua"
    )

    Column(modifier = Modifier.fillMaxSize()) {
        // Ringkasan Statistik
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            StatTile("User", viewModel.stats.totalUsers.toString(), MaterialTheme.colorScheme.surfaceVariant, SlateText, Modifier.weight(1f))
            StatTile("Pending", viewModel.stats.resep.pendingCount.toString(), PendingContainer, PendingBlue, Modifier.weight(1f))
            StatTile("Approved", viewModel.stats.resep.approvedCount.toString(), HerbGreenContainer, HerbGreenDark, Modifier.weight(1f))
            StatTile("Rejected", viewModel.stats.resep.rejectedCount.toString(), DangerContainer, DangerRed, Modifier.weight(1f))
        }

        // Cari resep / penulis
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text("Cari judul / penulis...") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onSearchQueryChange("")
                            viewModel.loadResep(query = "")
                        }) {
                            Icon(Icons.Default.Close, contentDescription = "Reset")
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.loadResep() }),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(
                onClick = { viewModel.loadAll() },
                modifier = Modifier.size(54.dp)
            ) {
                Icon(Icons.Default.Refresh, contentDescription = "Muat ulang")
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 16.dp, vertical = 8.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            statusFilters.forEach { (value, label) ->
                FilterChip(
                    selected = viewModel.selectedStatus == value,
                    onClick = { viewModel.selectStatus(value) },
                    label = { Text(label) }
                )
            }
        }

        when {
            viewModel.isLoading && viewModel.resepList.isEmpty() -> {
                LoadingView("Memuat antrean moderasi...")
            }
            viewModel.errorMessage != null && viewModel.resepList.isEmpty() -> {
                ErrorStateView(
                    message = viewModel.errorMessage ?: "Gagal memuat data.",
                    onRetry = { viewModel.loadAll() }
                )
            }
            viewModel.resepList.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Default.AdminPanelSettings,
                    title = "Antrean kosong",
                    subtitle = "Belum ada resep pada filter status ini."
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 24.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(viewModel.resepList, key = { it.id }) { resep ->
                        Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                            ResepCard(
                                resep = resep,
                                showStatus = true,
                                showModerationNote = true,
                                onClick = { onResepClick(resep.id) }
                            )
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.End
                            ) {
                                TextButton(
                                    onClick = { targetModerasi = resep to "REJECTED" },
                                    colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                ) {
                                    Icon(Icons.Default.Cancel, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Tolak")
                                }
                                TextButton(
                                    onClick = { targetModerasi = resep to "APPROVED" },
                                    colors = ButtonDefaults.textButtonColors(contentColor = HerbGreen)
                                ) {
                                    Icon(Icons.Default.CheckCircle, contentDescription = null, modifier = Modifier.size(16.dp))
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text("Setujui")
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    targetModerasi?.let { (resep, targetStatus) ->
        val isReject = targetStatus == "REJECTED"
        var catatan by remember(resep.id, targetStatus) {
            mutableStateOf(if (isReject) "" else "Layak tayang dan langkah jelas.")
        }

        AlertDialog(
            onDismissRequest = { targetModerasi = null },
            title = { Text(if (isReject) "Tolak Resep" else "Setujui Resep") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "\"${resep.judul}\" oleh ${resep.penulis ?: "-"}",
                        fontWeight = FontWeight.SemiBold
                    )
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text(if (isReject) "Alasan penolakan (wajib)" else "Catatan moderasi (opsional)") },
                        minLines = 2,
                        maxLines = 4,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.moderate(resep.id, targetStatus, catatan) {
                            targetModerasi = null
                        }
                    },
                    enabled = !viewModel.isProcessing,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isReject) MaterialTheme.colorScheme.error else HerbGreen
                    )
                ) {
                    Text(if (isReject) "Tolak" else "Setujui")
                }
            },
            dismissButton = {
                TextButton(onClick = { targetModerasi = null }) { Text("Batal") }
            }
        )
    }
}

@Composable
private fun StatTile(
    label: String,
    value: String,
    bgColor: Color,
    fgColor: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        color = bgColor,
        shape = RoundedCornerShape(12.dp)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = fgColor
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fgColor
            )
        }
    }
}