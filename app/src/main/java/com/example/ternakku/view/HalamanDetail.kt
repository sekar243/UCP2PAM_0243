package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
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
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.modeldata.Hewan
import com.example.ternakku.uicontroller.route.DestinasiDetail
import com.example.ternakku.viewmodel.DetailViewModel
import com.example.ternakku.viewmodel.PenyediaanViewModel

@Composable
fun HalamanDetail(
    onNavigateBack: () -> Unit,
    onEditClick: (Int) -> Unit,
    viewModel: DetailViewModel = viewModel(factory = PenyediaanViewModel.Factory)
) {
    val state = viewModel.uiState
    val context = LocalContext.current
    var showDeleteDialog by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) { viewModel.loadDetail() }

    LaunchedEffect(state.actionMessage) {
        state.actionMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            viewModel.clearActionMessage()
        }
    }
    LaunchedEffect(state.isDeleted) {
        if (state.isDeleted) onNavigateBack()
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiDetail.titleRes),
                canNavigateBack = true,
                navigateUp = onNavigateBack
            )
        }
    ) { padding ->
        val hewan = state.hewan
        Column(Modifier.fillMaxSize().padding(padding)) {
            when {
                state.isLoading && hewan == null -> LoadingView()
                hewan == null -> MessageView(
                    title = stringResource(R.string.gagal_memuat_detail),
                    message = state.errorMessage ?: stringResource(R.string.data_tidak_ditemukan),
                    actionLabel = stringResource(R.string.coba_lagi),
                    onAction = viewModel::loadDetail
                )
                else -> DetailContent(
                    hewan = hewan,
                    isDeleting = state.isDeleting,
                    onEdit = { onEditClick(hewan.id) },
                    onDelete = { showDeleteDialog = true }
                )
            }
        }
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            title = stringResource(R.string.hapus_hewan),
            message = stringResource(R.string.konfirmasi_hapus, state.hewan?.nama ?: ""),
            confirmLabel = stringResource(R.string.hapus),
            onConfirm = {
                showDeleteDialog = false
                viewModel.deleteHewan()
            },
            onDismiss = { showDeleteDialog = false }
        )
    }
}

@Composable
private fun DetailContent(
    hewan: Hewan,
    isDeleting: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium))
    ) {
        Card(Modifier.fillMaxWidth()) {
            Column(Modifier.padding(dimensionResource(R.dimen.padding_medium))) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        hewan.nama,
                        style = MaterialTheme.typography.headlineSmall,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    StatusBadge(hewan.status)
                }
                Text(
                    formatRupiah(hewan.harga),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.primary,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small))
                )
                HorizontalDivider(Modifier.padding(vertical = dimensionResource(R.dimen.padding_medium)))

                InfoRow(stringResource(R.string.label_id), "#${hewan.id}")
                InfoRow(stringResource(R.string.label_jenis), hewan.jenis)
                InfoRow(stringResource(R.string.label_tanggal_lahir), formatTanggal(hewan.tanggalLahir))
                hitungUmur(hewan.tanggalLahir)?.let { InfoRow(stringResource(R.string.label_umur), it) }
                InfoRow(stringResource(R.string.label_dibuat), formatTimestamp(hewan.createdAt))
                InfoRow(stringResource(R.string.label_diperbarui), formatTimestamp(hewan.updatedAt))
            }
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_large)))
        Button(onClick = onEdit, modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol))) {
            Icon(Icons.Default.Edit, contentDescription = null)
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            Text(stringResource(R.string.edit_data))
        }
        Spacer(Modifier.height(dimensionResource(R.dimen.padding_small)))
        OutlinedButton(
            onClick = onDelete,
            enabled = !isDeleting,
            colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth().height(dimensionResource(R.dimen.tinggi_tombol))
        ) {
            Icon(Icons.Default.Delete, contentDescription = null)
            Spacer(Modifier.width(dimensionResource(R.dimen.padding_small)))
            Text(stringResource(if (isDeleting) R.string.menghapus else R.string.hapus_data))
        }
    }
}

@Composable
private fun InfoRow(label: String, value: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = dimensionResource(R.dimen.padding_extra_small)),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text(value, fontWeight = FontWeight.Medium)
    }
}