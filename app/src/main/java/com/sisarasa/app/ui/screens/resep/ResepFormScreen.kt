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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.sisarasa.app.R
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
                title = {
                    Text(
                        stringResource(
                            if (resepId > 0) R.string.form_title_edit else R.string.form_title_add
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onNavigateBack) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.action_back)
                        )
                    }
                }
            )
        }
    ) { padding ->
        if (viewModel.isLoading) {
            Box(modifier = Modifier.padding(padding)) {
                LoadingView(stringResource(R.string.form_loading))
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
                label = { Text(stringResource(R.string.label_recipe_title)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            OutlinedTextField(
                value = viewModel.deskripsi,
                onValueChange = { viewModel.deskripsi = it; viewModel.clearError() },
                label = { Text(stringResource(R.string.label_recipe_desc)) },
                minLines = 2,
                maxLines = 4,
                modifier = Modifier.fillMaxWidth()
            )

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = viewModel.porsi,
                    onValueChange = { viewModel.porsi = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_porsi_field)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
                OutlinedTextField(
                    value = viewModel.waktuMasak,
                    onValueChange = { viewModel.waktuMasak = it.filter(Char::isDigit) },
                    label = { Text(stringResource(R.string.label_waktu_field)) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.weight(1f)
                )
            }

            OutlinedTextField(
                value = viewModel.langkahMasak,
                onValueChange = { viewModel.langkahMasak = it; viewModel.clearError() },
                label = { Text(stringResource(R.string.label_steps_field)) },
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
                    text = stringResource(R.string.form_ingredients_header, viewModel.bahanRows.size),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
                FilledTonalButton(onClick = { viewModel.addBahanRow() }) {
                    Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(stringResource(R.string.action_add))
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
                                    text = stringResource(R.string.form_ingredient_index, index + 1),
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
                                            contentDescription = stringResource(R.string.cd_delete_ingredient),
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
                                label = { Text(stringResource(R.string.label_ingredient_name)) },
                                singleLine = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                OutlinedTextField(
                                    value = row.jumlah,
                                    onValueChange = { value ->
                                        viewModel.updateBahanRow(row.rowId) { it.copy(jumlah = value) }
                                    },
                                    label = { Text(stringResource(R.string.label_ingredient_amount)) },
                                    singleLine = true,
                                    modifier = Modifier.weight(1f)
                                )
                                OutlinedTextField(
                                    value = row.satuan,
                                    onValueChange = { value ->
                                        viewModel.updateBahanRow(row.rowId) { it.copy(satuan = value) }
                                    },
                                    label = { Text(stringResource(R.string.label_ingredient_unit)) },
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
                                Text(
                                    stringResource(R.string.label_mark_main_ingredient),
                                    style = MaterialTheme.typography.bodySmall
                                )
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
                    Text(stringResource(R.string.action_save_draft))
                }
                Button(
                    onClick = { viewModel.saveResep("PENDING") },
                    enabled = !viewModel.isSaving,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(stringResource(R.string.action_submit_publication))
                }
            }
            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}