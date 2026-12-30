package com.sisarasa.app.ui.screens.home

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Kitchen
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.sisarasa.app.R
import com.sisarasa.app.ui.components.EmptyStateView
import com.sisarasa.app.ui.components.ErrorStateView
import com.sisarasa.app.ui.components.LoadingView
import com.sisarasa.app.ui.components.ResepCard
import com.sisarasa.app.ui.viewmodel.HomeViewModel

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onResepClick: (Int) -> Unit,
    onShowSnackbar: (String) -> Unit
) {
    val quickIngredients = remember { listOf("Nasi", "Telur", "Tahu", "Ayam", "Bawang") }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_RESUME) {
                viewModel.loadResep()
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

    Column(modifier = Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = dimensionResource(R.dimen.padding_medium),
                    vertical = dimensionResource(R.dimen.padding_compact)
                ),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            OutlinedTextField(
                value = viewModel.searchQuery,
                onValueChange = { viewModel.onSearchQueryChange(it) },
                placeholder = { Text(stringResource(R.string.home_search_placeholder)) },
                singleLine = true,
                shape = RoundedCornerShape(dimensionResource(R.dimen.input_corner_radius)),
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (viewModel.searchQuery.isNotEmpty()) {
                        IconButton(onClick = {
                            viewModel.onSearchQueryChange("")
                            viewModel.loadResep("")
                        }) {
                            Icon(
                                Icons.Default.Close,
                                contentDescription = stringResource(R.string.cd_clear_search)
                            )
                        }
                    }
                },
                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                keyboardActions = KeyboardActions(onSearch = { viewModel.loadResep() }),
                modifier = Modifier.weight(1f)
            )
            FilledTonalIconButton(
                onClick = { viewModel.loadResep() },
                modifier = Modifier.size(54.dp)
            ) {
                Icon(
                    Icons.Default.Refresh,
                    contentDescription = stringResource(R.string.action_refresh)
                )
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = dimensionResource(R.dimen.padding_medium))
                .padding(bottom = dimensionResource(R.dimen.padding_small)),
            horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_small))
        ) {
            quickIngredients.forEach { bahan ->
                val isSelected = viewModel.searchQuery.equals(bahan, ignoreCase = true)
                FilterChip(
                    selected = isSelected,
                    onClick = {
                        val nextQuery = if (isSelected) "" else bahan
                        viewModel.onSearchQueryChange(nextQuery)
                        viewModel.loadResep(nextQuery)
                    },
                    label = { Text(bahan) }
                )
            }
        }

        if (viewModel.isLoading && viewModel.resepList.isNotEmpty()) {
            LinearProgressIndicator(modifier = Modifier.fillMaxWidth())
        }

        when {
            viewModel.isLoading && viewModel.resepList.isEmpty() -> {
                LoadingView(stringResource(R.string.home_loading))
            }
            viewModel.errorMessage != null && viewModel.resepList.isEmpty() -> {
                ErrorStateView(
                    message = viewModel.errorMessage ?: stringResource(R.string.error_load_default),
                    onRetry = { viewModel.loadResep() }
                )
            }
            viewModel.resepList.isEmpty() -> {
                EmptyStateView(
                    icon = Icons.Default.Kitchen,
                    title = stringResource(R.string.home_empty_title),
                    subtitle = stringResource(R.string.home_empty_subtitle)
                )
            }
            else -> {
                LazyColumn(
                    contentPadding = PaddingValues(
                        start = dimensionResource(R.dimen.padding_medium),
                        end = dimensionResource(R.dimen.padding_medium),
                        bottom = dimensionResource(R.dimen.padding_large)
                    ),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_medium))
                ) {
                    items(viewModel.resepList, key = { it.id }) { resep ->
                        ResepCard(
                            resep = resep,
                            showStatus = false,
                            onClick = { onResepClick(resep.id) },
                            onToggleBookmark = { viewModel.toggleBookmark(resep) }
                        )
                    }
                }
            }
        }
    }
}