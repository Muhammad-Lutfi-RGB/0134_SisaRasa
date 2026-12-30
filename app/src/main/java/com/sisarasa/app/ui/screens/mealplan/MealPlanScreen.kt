package com.sisarasa.app.ui.screens.mealplan

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.data.model.MealPlanDto
import com.sisarasa.app.ui.components.EmptyStateView
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.viewmodel.MealPlanViewModel

@Composable
fun MealPlanScreen(
    viewModel: MealPlanViewModel,
    onResepClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val context = LocalContext.current
    var showFormDialog by remember { mutableStateOf(false) }
    var editingPlan by remember { mutableStateOf<MealPlanDto?>(null) }
    var deletingPlan by remember { mutableStateOf<MealPlanDto?>(null) }

    val saveDocumentLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/plain")
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.openOutputStream(uri)?.use { out ->
                    out.write(viewModel.previewText.toByteArray(Charsets.UTF_8))
                }
                viewModel.setInfo("File daftar belanja berhasil disimpan ke folder pilihan.")
            } catch (e: Exception) {
                viewModel.setInfo("Gagal menyimpan file: ${e.localizedMessage}")
            }
        }
    }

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

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Panel filter rentang tanggal + Export & Baca .txt
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(
                            value = viewModel.startDate,
                            onValueChange = { viewModel.onStartDateChange(it) },
                            label = { Text("Dari") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = viewModel.endDate,
                            onValueChange = { viewModel.onEndDateChange(it) },
                            label = { Text("Sampai") },
                            placeholder = { Text("YYYY-MM-DD") },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { viewModel.loadMealPlans() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Terapkan")
                        }
                        OutlinedButton(
                            onClick = { viewModel.clearDateFilter() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text("Semua")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { viewModel.exportGroceryAndSaveLocal(context) },
                            enabled = !viewModel.isExporting,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Download, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(if (viewModel.isExporting) "Proses..." else "Export .txt")
                        }
                        OutlinedButton(
                            onClick = { viewModel.readSavedLocalTxt(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Baca .txt")
                        }
                    }
                }
            }

            when {
                viewModel.isLoading && viewModel.mealPlans.isEmpty() -> {
                    LoadingView("Memuat jadwal makan...")
                }
                viewModel.errorMessage != null && viewModel.mealPlans.isEmpty() -> {
                    ErrorStateView(
                        message = viewModel.errorMessage ?: "Gagal memuat Meal Plan.",
                        onRetry = { viewModel.loadMealPlans() }
                    )
                }
                viewModel.mealPlans.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.CalendarMonth,
                        title = "Belum ada jadwal masak",
                        subtitle = "Tambahkan resep ke tanggal tertentu atau tekan \"Semua\" untuk melihat seluruh jadwal.",
                        actionLabel = "Tambah Jadwal",
                        onAction = {
                            editingPlan = null
                            showFormDialog = true
                        }
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        items(viewModel.mealPlans, key = { it.id }) { plan ->
                            Card(
                                onClick = { onResepClick(plan.resepId) },
                                modifier = Modifier.fillMaxWidth(),
                                shape = RoundedCornerShape(16.dp),
                                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                                border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f))
                            ) {
                                Column(modifier = Modifier.padding(14.dp)) {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(
                                            text = plan.tanggalMasak,
                                            style = MaterialTheme.typography.labelLarge,
                                            fontWeight = FontWeight.Bold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                        Surface(
                                            color = MaterialTheme.colorScheme.secondaryContainer,
                                            shape = RoundedCornerShape(8.dp)
                                        ) {
                                            Text(
                                                text = plan.waktuMakan,
                                                style = MaterialTheme.typography.labelSmall,
                                                fontWeight = FontWeight.Bold,
                                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = plan.judulResep,
                                        style = MaterialTheme.typography.titleMedium,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Schedule, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.primary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${plan.waktuMasakMenit} mnt", style = MaterialTheme.typography.labelMedium)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Restaurant, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("${plan.porsi} porsi", style = MaterialTheme.typography.labelMedium)
                                        }
                                    }
                                    if (!plan.catatan.isNullOrBlank()) {
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = "Catatan: ${plan.catatan}",
                                            style = MaterialTheme.typography.bodySmall,
                                            color = MaterialTheme.colorScheme.onSurfaceVariant
                                        )
                                    }
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.End
                                    ) {
                                        TextButton(onClick = {
                                            editingPlan = plan
                                            showFormDialog = true
                                        }) {
                                            Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text("Edit")
                                        }
                                        TextButton(
                                            onClick = { deletingPlan = plan },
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
        }

        FloatingActionButton(
            onClick = {
                editingPlan = null
                showFormDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = "Tambah jadwal")
        }
    }

    // Dialog Tambah / Edit Meal Plan
    if (showFormDialog) {
        var selectedResepId by remember(editingPlan) {
            mutableIntStateOf(editingPlan?.resepId ?: viewModel.availableResep.firstOrNull()?.id ?: -1)
        }
        var tanggal by remember(editingPlan) {
            mutableStateOf(editingPlan?.tanggalMasak ?: viewModel.dateOffset(0))
        }
        var waktuMakan by remember(editingPlan) {
            mutableStateOf(editingPlan?.waktuMakan ?: "Siang")
        }
        var catatan by remember(editingPlan) {
            mutableStateOf(editingPlan?.catatan.orEmpty())
        }
        var showResepPicker by remember { mutableStateOf(false) }

        val selectedResepLabel = viewModel.availableResep.find { it.id == selectedResepId }?.judul
            ?: editingPlan?.judulResep
            ?: "Pilih resep..."

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = { Text(if (editingPlan != null) "Edit Jadwal Makan" else "Tambah Jadwal Makan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedCard(
                        onClick = { showResepPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text("Resep", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                            Text(selectedResepLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text("Tanggal (YYYY-MM-DD)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(onClick = { tanggal = viewModel.dateOffset(0) }, label = { Text("Hari Ini") })
                        AssistChip(onClick = { tanggal = viewModel.dateOffset(1) }, label = { Text("Besok") })
                    }
                    Text("Waktu Makan", style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf("Pagi", "Siang", "Malam").forEach { slot ->
                            FilterChip(
                                selected = waktuMakan == slot,
                                onClick = { waktuMakan = slot },
                                label = { Text(slot) }
                            )
                        }
                    }
                    OutlinedTextField(
                        value = catatan,
                        onValueChange = { catatan = it },
                        label = { Text("Catatan (opsional)") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(onClick = {
                    viewModel.saveMealPlan(
                        editId = editingPlan?.id,
                        resepId = selectedResepId,
                        tanggal = tanggal,
                        waktuMakan = waktuMakan,
                        catatan = catatan
                    ) {
                        showFormDialog = false
                    }
                }) {
                    Text("Simpan")
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) { Text("Batal") }
            }
        )

        if (showResepPicker) {
            AlertDialog(
                onDismissRequest = { showResepPicker = false },
                title = { Text("Pilih Resep") },
                text = {
                    if (viewModel.availableResep.isEmpty()) {
                        Text("Belum ada resep yang tersedia.")
                    } else {
                        LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                            items(viewModel.availableResep, key = { it.id }) { resep ->
                                Column(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .clickable {
                                            selectedResepId = resep.id
                                            showResepPicker = false
                                        }
                                        .padding(vertical = 10.dp, horizontal = 4.dp)
                                ) {
                                    Text(resep.judul, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${resep.statusPublikasi} • ${resep.waktuMasakMenit} mnt • ${resep.porsi} porsi",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                HorizontalDivider()
                            }
                        }
                    }
                },
                confirmButton = {
                    TextButton(onClick = { showResepPicker = false }) { Text("Tutup") }
                }
            )
        }
    }

    // Dialog Konfirmasi Hapus
    deletingPlan?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPlan = null },
            title = { Text("Hapus Jadwal Makan?") },
            text = { Text("Hapus \"${target.judulResep}\" pada ${target.tanggalMasak} (${target.waktuMakan})?") },
            confirmButton = {
                Button(
                    onClick = {
                        deletingPlan = null
                        viewModel.deleteMealPlan(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Hapus")
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlan = null }) { Text("Batal") }
            }
        )
    }

    // Dialog Preview & Simpan/Bagikan File .txt
    viewModel.previewTitle?.let { title ->
        AlertDialog(
            onDismissRequest = { viewModel.closePreview() },
            title = { Text(title) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    viewModel.previewMeta?.let { meta ->
                        Text(
                            text = meta,
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        shape = RoundedCornerShape(10.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(max = 280.dp)
                    ) {
                        Text(
                            text = viewModel.previewText,
                            style = MaterialTheme.typography.bodySmall.copy(fontFamily = FontFamily.Monospace),
                            modifier = Modifier
                                .verticalScroll(rememberScrollState())
                                .padding(10.dp)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { saveDocumentLauncher.launch(MealPlanViewModel.LOCAL_TXT_FILENAME) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Simpan ke...")
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, "Daftar Belanja SisaRasa")
                                    putExtra(Intent.EXTRA_TEXT, viewModel.previewText)
                                }
                                context.startActivity(Intent.createChooser(sendIntent, "Bagikan Daftar Belanja"))
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Bagikan")
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.closePreview() }) {
                    Text("Tutup")
                }
            }
        )
    }
}