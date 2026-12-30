package com.sisarasa.app.ui.screens.resep

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Send
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.R
import com.sisarasa.app.data.model.ResepDto
import com.sisarasa.app.ui.components.EmptyStateView
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.components.ResepCard
import com.sisarasa.app.ui.viewmodel.MyResepViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MyResepScreen(
    viewModel: MyResepViewModel,
    onResepClick: (Int) -> Unit,
    onCreateClick: () -> Unit,
    onEditClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    var pendingDelete by remember { mutableStateOf<ResepDto?>(null) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadMyResep()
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

    val allLabel = stringResource(R.string.filter_all)
    val statusFilters = listOf(
        null to allLabel,
        "PRIVATE" to "PRIVATE",
        "PENDING" to "PENDING",
        "APPROVED" to "APPROVED",
        "REJECTED" to "REJECTED"
    )

    Box(modifier = Modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 16.dp, vertical = 10.dp),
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
                    LoadingView(stringResource(R.string.my_resep_loading))
                }
                viewModel.errorMessage != null && viewModel.resepList.isEmpty() -> {
                    ErrorStateView(
                        message = viewModel.errorMessage ?: stringResource(R.string.error_load_default),
                        onRetry = { viewModel.loadMyResep() }
                    )
                }
                viewModel.resepList.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.AutoMirrored.Filled.MenuBook,
                        title = stringResource(R.string.my_resep_empty_title),
                        subtitle = stringResource(R.string.my_resep_empty_subtitle),
                        actionLabel = stringResource(R.string.action_add_resep),
                        onAction = onCreateClick
                    )
                }
                else -> {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, bottom = 88.dp),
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
                                    if (resep.statusPublikasi == "PRIVATE" || resep.statusPublikasi == "REJECTED") {
                                        TextButton(onClick = { viewModel.submitResep(resep.id) }) {
                                            Icon(Icons.Default.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(stringResource(R.string.action_submit))
                                        }
                                    }
                                    TextButton(onClick = { onEditClick(resep.id) }) {
                                        Icon(Icons.Default.Edit, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_edit))
                                    }
                                    TextButton(
                                        onClick = { pendingDelete = resep },
                                        colors = ButtonDefaults.textButtonColors(contentColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Icon(Icons.Default.Delete, contentDescription = null, modifier = Modifier.size(16.dp))
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(stringResource(R.string.action_delete))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        FloatingActionButton(
            onClick = onCreateClick,
            modifier = Modifier
                .align(androidx.compose.ui.Alignment.BottomEnd)
                .padding(16.dp)
        ) {
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add_resep))
        }
    }

    pendingDelete?.let { target ->
        AlertDialog(
            onDismissRequest = { pendingDelete = null },
            title = { Text(stringResource(R.string.dialog_delete_resep_title)) },
            text = { Text(stringResource(R.string.dialog_delete_resep_msg, target.judul)) },
            confirmButton = {
                Button(
                    onClick = {
                        pendingDelete = null
                        viewModel.deleteResep(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingDelete = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }
}