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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.R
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
                viewModel.setInfo(context.getString(R.string.msg_saf_saved))
            } catch (e: Exception) {
                viewModel.setInfo(context.getString(R.string.msg_saf_failed, e.localizedMessage.orEmpty()))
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
                            label = { Text(stringResource(R.string.mealplan_from)) },
                            placeholder = { Text(stringResource(R.string.date_hint)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = viewModel.endDate,
                            onValueChange = { viewModel.onEndDateChange(it) },
                            label = { Text(stringResource(R.string.mealplan_to)) },
                            placeholder = { Text(stringResource(R.string.date_hint)) },
                            singleLine = true,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalButton(
                            onClick = { viewModel.loadMealPlans() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.action_apply))
                        }
                        OutlinedButton(
                            onClick = { viewModel.clearDateFilter() },
                            modifier = Modifier.weight(1f)
                        ) {
                            Text(stringResource(R.string.filter_all))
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
                            Text(
                                stringResource(
                                    if (viewModel.isExporting) R.string.action_export_progress
                                    else R.string.action_export_txt
                                )
                            )
                        }
                        OutlinedButton(
                            onClick = { viewModel.readSavedLocalTxt(context) },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Description, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(stringResource(R.string.action_read_txt))
                        }
                    }
                }
            }

            when {
                viewModel.isLoading && viewModel.mealPlans.isEmpty() -> {
                    LoadingView(stringResource(R.string.mealplan_loading))
                }
                viewModel.errorMessage != null && viewModel.mealPlans.isEmpty() -> {
                    ErrorStateView(
                        message = viewModel.errorMessage ?: stringResource(R.string.mealplan_error),
                        onRetry = { viewModel.loadMealPlans() }
                    )
                }
                viewModel.mealPlans.isEmpty() -> {
                    EmptyStateView(
                        icon = Icons.Default.CalendarMonth,
                        title = stringResource(R.string.mealplan_empty_title),
                        subtitle = stringResource(R.string.mealplan_empty_subtitle),
                        actionLabel = stringResource(R.string.action_add_schedule),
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
                                            Text(
                                                stringResource(R.string.label_minutes_short, plan.waktuMasakMenit),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Icon(Icons.Default.Restaurant, null, modifier = Modifier.size(16.dp), tint = MaterialTheme.colorScheme.secondary)
                                            Spacer(modifier = Modifier.width(4.dp))
                                            Text(
                                                stringResource(R.string.label_portions, plan.porsi),
                                                style = MaterialTheme.typography.labelMedium
                                            )
                                        }
                                    }
                                    plan.catatan?.takeIf { it.isNotBlank() }?.let { note ->
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Text(
                                            text = stringResource(R.string.label_note, note),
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
                                            Text(stringResource(R.string.action_edit))
                                        }
                                        TextButton(
                                            onClick = { deletingPlan = plan },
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
            Icon(Icons.Default.Add, contentDescription = stringResource(R.string.cd_add_schedule))
        }
    }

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
            ?: stringResource(R.string.placeholder_pick_resep)

        AlertDialog(
            onDismissRequest = { showFormDialog = false },
            title = {
                Text(
                    stringResource(
                        if (editingPlan != null) R.string.dialog_mealplan_edit_title
                        else R.string.dialog_mealplan_add_title
                    )
                )
            },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    OutlinedCard(
                        onClick = { showResepPicker = true },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(modifier = Modifier.padding(12.dp)) {
                            Text(
                                stringResource(R.string.label_resep),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary
                            )
                            Text(selectedResepLabel, style = MaterialTheme.typography.bodyMedium, fontWeight = FontWeight.SemiBold)
                        }
                    }
                    OutlinedTextField(
                        value = tanggal,
                        onValueChange = { tanggal = it },
                        label = { Text(stringResource(R.string.label_date_format)) },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        AssistChip(
                            onClick = { tanggal = viewModel.dateOffset(0) },
                            label = { Text(stringResource(R.string.chip_today)) }
                        )
                        AssistChip(
                            onClick = { tanggal = viewModel.dateOffset(1) },
                            label = { Text(stringResource(R.string.chip_tomorrow)) }
                        )
                    }
                    Text(stringResource(R.string.label_meal_time), style = MaterialTheme.typography.labelLarge)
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
                        label = { Text(stringResource(R.string.label_note_optional)) },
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
                    Text(stringResource(R.string.action_save))
                }
            },
            dismissButton = {
                TextButton(onClick = { showFormDialog = false }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )

        if (showResepPicker) {
            AlertDialog(
                onDismissRequest = { showResepPicker = false },
                title = { Text(stringResource(R.string.dialog_pick_resep_title)) },
                text = {
                    if (viewModel.availableResep.isEmpty()) {
                        Text(stringResource(R.string.dialog_pick_resep_empty))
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
                                        text = "${resep.statusPublikasi} • ${
                                            stringResource(R.string.label_minutes_short, resep.waktuMasakMenit)
                                        } • ${stringResource(R.string.label_portions, resep.porsi)}",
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
                    TextButton(onClick = { showResepPicker = false }) {
                        Text(stringResource(R.string.action_close))
                    }
                }
            )
        }
    }

    deletingPlan?.let { target ->
        AlertDialog(
            onDismissRequest = { deletingPlan = null },
            title = { Text(stringResource(R.string.dialog_delete_mealplan_title)) },
            text = {
                Text(
                    stringResource(
                        R.string.dialog_delete_mealplan_msg,
                        target.judulResep,
                        target.tanggalMasak,
                        target.waktuMakan
                    )
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        deletingPlan = null
                        viewModel.deleteMealPlan(target.id)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text(stringResource(R.string.action_delete))
                }
            },
            dismissButton = {
                TextButton(onClick = { deletingPlan = null }) {
                    Text(stringResource(R.string.action_cancel))
                }
            }
        )
    }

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
                            Text(stringResource(R.string.action_save_to))
                        }
                        OutlinedButton(
                            onClick = {
                                val sendIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, context.getString(R.string.share_subject_grocery))
                                    putExtra(Intent.EXTRA_TEXT, viewModel.previewText)
                                }
                                context.startActivity(
                                    Intent.createChooser(sendIntent, context.getString(R.string.share_chooser_grocery))
                                )
                            },
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(Icons.Default.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(stringResource(R.string.action_share))
                        }
                    }
                }
            },
            confirmButton = {
                Button(onClick = { viewModel.closePreview() }) {
                    Text(stringResource(R.string.action_close))
                }
            }
        )
    }
}