package com.sisarasa.app.ui.screens.resep

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Restaurant
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Send
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.R
import com.sisarasa.app.data.model.UserDto
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.components.StatusBadge
import com.sisarasa.app.ui.theme.*
import com.sisarasa.app.ui.viewmodel.ResepDetailViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResepDetailScreen(
    resepId: Int,
    currentUser: UserDto?,
    viewModel: ResepDetailViewModel,
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit
) {
    val snackbarHostState = remember { SnackbarHostState() }
    var showDeleteDialog by remember { mutableStateOf(false) }
    var showMealPlanDialog by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, resepId) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadDetail(resepId)
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    LaunchedEffect(viewModel.infoMessage) {
        viewModel.infoMessage?.let {
            snackbarHostState.showSnackbar(it)
            viewModel.clearInfo()
        }
    }

    LaunchedEffect(viewModel.deletedSuccess) {
        if (viewModel.deletedSuccess) onNavigateBack()
    }

    val resep = viewModel.resep
    val isOwner = resep != null && currentUser != null && resep.userId == currentUser.id
    val isAdmin = currentUser?.role == "admin"

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        snackbarHost = { SnackbarHost(snackbarHostState) },
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.detail_topbar)) },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                },
                actions = {
                    if (resep != null) {
                        IconButton(onClick = { viewModel.toggleBookmark() }, enabled = !viewModel.isProcessing) {
                            Icon(
                                imageVector = if (resep.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                contentDescription = stringResource(R.string.cd_bookmark),
                                tint = if (resep.isBookmarked) WarmAmber else MaterialTheme.colorScheme.onSurface
                            )
                        }
                        if (isOwner || isAdmin) {
                            IconButton(onClick = { onEditClick(resep.id) }) {
                                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.action_edit))
                            }
                            IconButton(onClick = { showDeleteDialog = true }) {
                                Icon(
                                    Icons.Default.Delete,
                                    contentDescription = stringResource(R.string.action_delete),
                                    tint = MaterialTheme.colorScheme.error
                                )
                            }
                        }
                    }
                }
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            when {
                viewModel.isLoading && resep == null -> LoadingView(stringResource(R.string.detail_loading))
                viewModel.errorMessage != null && resep == null -> ErrorStateView(
                    message = viewModel.errorMessage ?: stringResource(R.string.detail_error),
                    onRetry = { viewModel.loadDetail(resepId) }
                )
                resep != null -> {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            StatusBadge(resep.statusPublikasi)
                            resep.penulis?.takeIf { it.isNotBlank() }?.let { penulis ->
                                Text(
                                    text = stringResource(R.string.label_author, penulis),
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.primary
                                )
                            }
                        }

                        Text(
                            text = resep.judul,
                            style = MaterialTheme.typography.headlineSmall,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = resep.deskripsi,
                            style = MaterialTheme.typography.bodyLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )

                        Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                            AssistChip(
                                onClick = {},
                                label = { Text(stringResource(R.string.label_minutes_full, resep.waktuMasakMenit)) },
                                leadingIcon = { Icon(Icons.Default.Schedule, null, modifier = Modifier.size(18.dp)) }
                            )
                            AssistChip(
                                onClick = {},
                                label = { Text(stringResource(R.string.label_portions, resep.porsi)) },
                                leadingIcon = { Icon(Icons.Default.Restaurant, null, modifier = Modifier.size(18.dp)) }
                            )
                        }

                        resep.catatanModerasi?.takeIf { it.isNotBlank() }?.let { note ->
                            Surface(
                                color = if (resep.statusPublikasi == "REJECTED") DangerContainer else HerbGreenContainer,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_moderation_note, note),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (resep.statusPublikasi == "REJECTED") DangerRed else HerbGreenDark,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = { showMealPlanDialog = true },
                                modifier = Modifier.weight(1f)
                            ) {
                                Icon(Icons.Default.CalendarMonth, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(stringResource(R.string.action_schedule))
                            }
                            if (isOwner && (resep.statusPublikasi == "PRIVATE" || resep.statusPublikasi == "REJECTED")) {
                                FilledTonalButton(
                                    onClick = { viewModel.submitForModeration() },
                                    enabled = !viewModel.isProcessing,
                                    modifier = Modifier.weight(1f)
                                ) {
                                    Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(18.dp))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(stringResource(R.string.action_submit))
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_ingredients_title, resep.bahan.size),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                resep.bahan.forEach { b ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.SpaceBetween,
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            modifier = Modifier.weight(1f)
                                        ) {
                                            if (b.isBahanUtama) {
                                                Icon(
                                                    imageVector = Icons.Default.Star,
                                                    contentDescription = stringResource(R.string.cd_main_ingredient),
                                                    tint = WarmAmber,
                                                    modifier = Modifier.size(16.dp)
                                                )
                                                Spacer(modifier = Modifier.width(4.dp))
                                            }
                                            Text(text = b.namaBahan, style = MaterialTheme.typography.bodyMedium)
                                        }
                                        Text(
                                            text = "${b.jumlah} ${b.satuan}",
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.SemiBold,
                                            color = MaterialTheme.colorScheme.primary
                                        )
                                    }
                                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f))
                                }
                            }
                        }

                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface)
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = stringResource(R.string.detail_steps_title),
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = resep.langkahMasak.replace("\\n", "\n"),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showDeleteDialog && resep != null) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text(stringResource(R.string.dialog_delete_resep_title)) },
            text = { Text(stringResource(R.string.dialog_delete_detail_msg, resep.judul)) },
            confirmButton = {
                Button(
                    onClick = {
                        showDeleteDialog = false
                        viewModel.deleteCurrentResep()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

    if (showMealPlanDialog && resep != null) {
        var tanggal by remember { mutableStateOf(viewModel.todayString()) }
        var waktuMakan by remember { mutableStateOf("Siang") }
        var catatan by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showMealPlanDialog = false },
            title = { Text(stringResource(R.string.dialog_schedule_title)) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text(stringResource(R.string.label_date_format)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Text(stringResource(R.string.label_meal_time), style = MaterialTheme.typography.labelLarge)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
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
                        label = { Text(stringResource(R.string.label_note_optional)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        viewModel.addToMealPlan(tanggal, waktuMakan, catatan) {
                            showMealPlanDialog = false
                        }
                    },
                    enabled = !viewModel.isProcessing
                ) {
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showMealPlanDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}