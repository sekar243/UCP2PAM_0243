package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ExitToApp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.uicontroller.route.DestinasiHome
import com.example.ternakku.viewmodel.HomeViewModel
import com.example.ternakku.viewmodel.PenyediaanViewModel
import com.example.ternakku.viewmodel.SessionViewModel
import com.example.ternakku.viewmodel.StatusFilter

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HalamanHome(
    sessionViewModel: SessionViewModel,
    onAddClick: () -> Unit,
    onItemClick: (Int) -> Unit,
    onEditClick: (Int) -> Unit,
    viewModel: HomeViewModel = viewModel(factory = PenyediaanViewModel.Factory)
) {
    val state = viewModel.uiState
    val username by sessionViewModel.username.collectAsStateWithLifecycle()
    val context = LocalContext.current

    var showLogoutDialog by remember { mutableStateOf(false) }
    var hewanToDelete by remember { mutableStateOf<Hewan?>(null) }

    LaunchedEffect(Unit) { viewModel.loadHewan() }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearActionMessage()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Column {
                        Text(stringResource(DestinasiHome.titleRes), fontWeight = FontWeight.Bold)
                        if (username.isNotBlank()) {
                            Text(
                                stringResource(R.string.sapaan_user, username),
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                },
                actions = {
                    IconButton(onClick = viewModel::loadHewan) {
                        Icon(Icons.Default.Refresh, contentDescription = stringResource(R.string.muat_ulang))
                    }
                    IconButton(onClick = { showLogoutDialog = true }) {
                        Icon(Icons.AutoMirrored.Filled.ExitToApp, contentDescription = stringResource(R.string.logout))
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = MaterialTheme.colorScheme.onPrimary,
                    actionIconContentColor = MaterialTheme.colorScheme.onPrimary
                )
            )
        },
        floatingActionButton = {
            FloatingActionButton(onClick = onAddClick) {
                Icon(Icons.Default.Add, contentDescription = stringResource(R.string.tambah_hewan))
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {

            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChange,
                placeholder = { Text(stringResource(R.string.cari_hint)) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { viewModel.onQueryChange("") }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.hapus_pencarian))
                        }
                    }
                },
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = dimensionResource(R.dimen.padding_medium), vertical = dimensionResource(R.dimen.padding_small))
            )

            Row(
                modifier = Modifier.padding(horizontal = dimensionResource(R.dimen.padding_medium)),
                horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
            ) {
                StatusFilter.entries.forEach { f ->
                    FilterChip(
                        selected = state.filter == f,
                        onClick = { viewModel.onFilterChange(f) },
                        label = { Text(stringResource(f.labelRes)) }
                    )
                }
            }

            if (state.isLoading && state.items.isNotEmpty()) {
                LinearProgressIndicator(modifier = Modifier.fillMaxWidth().padding(top = dimensionResource(R.dimen.padding_extra_small)))
            }

            when {
                state.isLoading && state.items.isEmpty() -> LoadingView()

                state.errorMessage != null && state.items.isEmpty() -> MessageView(
                    title = stringResource(R.string.gagal_memuat_data),
                    message = state.errorMessage,
                    actionLabel = stringResource(R.string.coba_lagi),
                    onAction = viewModel::loadHewan
                )

                state.items.isEmpty() -> MessageView(
                    title = stringResource(R.string.belum_ada_data),
                    message = stringResource(R.string.belum_ada_data_desc)
                )

                state.filteredItems.isEmpty() -> MessageView(
                    title = stringResource(R.string.tidak_ditemukan),
                    message = stringResource(R.string.tidak_ditemukan_desc)
                )

                else -> LazyColumn(
                    contentPadding = PaddingValues(start = dimensionResource(R.dimen.padding_medium), end = dimensionResource(R.dimen.padding_medium), top = dimensionResource(R.dimen.padding_small), bottom = (dimensionResource(R.dimen.tinggi_tombol) + dimensionResource(R.dimen.padding_extra_large))),
                    verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))
                ) {
                    item {
                        Text(
                            stringResource(R.string.jumlah_hewan, state.filteredItems.size),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    items(state.filteredItems, key = { it.id }) { hewan ->
                        HewanCard(
                            hewan = hewan,
                            onClick = { onItemClick(hewan.id) },
                            onEdit = { onEditClick(hewan.id) },
                            onDelete = { hewanToDelete = hewan }
                        )
                    }
                }
            }
        }
    }

    if (showLogoutDialog) {
        ConfirmDialog(
            title = stringResource(R.string.logout),
            message = stringResource(R.string.konfirmasi_logout),
            confirmLabel = stringResource(R.string.logout),
            onConfirm = {
                showLogoutDialog = false
                sessionViewModel.logout()
            },
            onDismiss = { showLogoutDialog = false }
        )
    }

    hewanToDelete?.let { hewan ->
        ConfirmDialog(
            title = stringResource(R.string.hapus_hewan),
            message = stringResource(R.string.konfirmasi_hapus, hewan.nama),
            confirmLabel = stringResource(R.string.hapus),
            onConfirm = {
                viewModel.deleteHewan(hewan.id)
                hewanToDelete = null
            },
            onDismiss = { hewanToDelete = null }
        )
    }
}

@Composable
private fun HewanCard(
    hewan: Hewan,
    onClick: () -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(start = dimensionResource(R.dimen.padding_medium), top = dimensionResource(R.dimen.padding_small), bottom = dimensionResource(R.dimen.padding_small), end = dimensionResource(R.dimen.padding_extra_small)),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        hewan.nama,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
                    StatusBadge(hewan.status)
                }
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                Text(
                    stringResource(R.string.info_jenis_lahir, hewan.jenis, formatTanggal(hewan.tanggalLahir)),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Spacer(Modifier.height(dimensionResource(R.dimen.padding_extra_small)))
                Text(
                    formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold
                )
            }
            IconButton(onClick = onEdit) {
                Icon(Icons.Default.Edit, contentDescription = stringResource(R.string.edit))
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Delete, contentDescription = stringResource(R.string.hapus), tint = MaterialTheme.colorScheme.error)
            }
        }
    }
}