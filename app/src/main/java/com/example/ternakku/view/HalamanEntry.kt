package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiEntry
import com.example.ternakku.viewmodel.EntryViewModel
import com.example.ternakku.viewmodel.FormHewanUiState
import com.example.ternakku.viewmodel.PenyediaanViewModel
import androidx.compose.material3.SelectableDates
import com.example.ternakku.viewmodel.hariIniIso

@Composable
fun HalamanEntry(
    navigateBack: () -> Unit,
    viewModel: EntryViewModel = viewModel(factory = PenyediaanViewModel.Factory)
) {
    val state = viewModel.uiState
    val context = LocalContext.current

    LaunchedEffect(state.savedMessage) {
        state.savedMessage?.let {
            Toast.makeText(context, it, Toast.LENGTH_SHORT).show()
            navigateBack()
        }
    }

    Scaffold(
        topBar = {
            TernakTopAppBar(
                title = stringResource(DestinasiEntry.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { padding ->
        FormInputHewan(
            uiState = state,
            onValueChange = viewModel::updateUiState,
            onSimpan = viewModel::simpanHewan,
            labelTombol = stringResource(R.string.tombol_tambah),
            modifier = Modifier.padding(padding)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FormInputHewan(
    uiState: FormHewanUiState,
    onValueChange: (FormHewanUiState) -> Unit,
    onSimpan: () -> Unit,
    labelTombol: String,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(rememberScrollState())
            .padding(dimensionResource(R.dimen.padding_medium)),
        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_extra_small))
    ) {
        OutlinedTextField(
            value = uiState.nama,
            onValueChange = { onValueChange(uiState.copy(nama = it, namaError = null)) },
            label = { Text(stringResource(R.string.label_nama_wajib)) },
            placeholder = { Text(stringResource(R.string.hint_nama)) },
            isError = uiState.namaError != null,
            supportingText = { uiState.namaError?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.jenis,
            onValueChange = { onValueChange(uiState.copy(jenis = it, jenisError = null)) },
            label = { Text(stringResource(R.string.label_jenis_wajib)) },
            placeholder = { Text(stringResource(R.string.hint_jenis)) },
            isError = uiState.jenisError != null,
            supportingText = { uiState.jenisError?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = if (uiState.tanggalLahir.isBlank()) "" else formatTanggal(uiState.tanggalLahir),
            onValueChange = {},
            readOnly = true,
            label = { Text(stringResource(R.string.label_tanggal_opsional)) },
            placeholder = { Text(stringResource(R.string.pilih_tanggal)) },
            trailingIcon = {
                Row {
                    if (uiState.tanggalLahir.isNotBlank()) {
                        IconButton(onClick = { onValueChange(uiState.copy(tanggalLahir = "", tanggalError = null)) }) {
                            Icon(Icons.Default.Clear, contentDescription = stringResource(R.string.hapus_tanggal))
                        }
                    }
                    IconButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Default.DateRange, contentDescription = stringResource(R.string.pilih_tanggal))
                    }
                }
            },
            isError = uiState.tanggalError != null,
            supportingText = { Text(stringResource(R.string.info_kalender)) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            value = uiState.harga,
            onValueChange = { input ->
                // hanya terima angka
                if (input.all { it.isDigit() } && input.length <= 10) {
                    onValueChange(uiState.copy(harga = input, hargaError = null))
                }
            },
            label = { Text(stringResource(R.string.label_harga_wajib)) },
            prefix = { Text(stringResource(R.string.prefix_rp)) },
            isError = uiState.hargaError != null,
            supportingText = { uiState.hargaError?.let { Text(it) } },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number, imeAction = ImeAction.Done),
            modifier = Modifier.fillMaxWidth()
        )

        Text(stringResource(R.string.label_status), style = MaterialTheme.typography.labelLarge, modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_extra_small)))
        Row(horizontalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.padding_small))) {
            listOf("tersedia" to R.string.status_tersedia, "terjual" to R.string.status_terjual).forEach { (value, labelRes) ->
                FilterChip(
                    selected = uiState.status == value,
                    onClick = { onValueChange(uiState.copy(status = value)) },
                    label = { Text(stringResource(labelRes)) }
                )
            }
        }

        uiState.errorMessage?.let {
            Text(it, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = dimensionResource(R.dimen.padding_small)))
        }

        Spacer(Modifier.height(dimensionResource(R.dimen.padding_medium)))
        Button(
            onClick = onSimpan,
            enabled = !uiState.isSaving,
            modifier = Modifier
                .fillMaxWidth()
                .height(dimensionResource(R.dimen.tinggi_tombol))
        ) {
            if (uiState.isSaving) {
                CircularProgressIndicator(
                    modifier = Modifier.size(dimensionResource(R.dimen.padding_large)),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(labelTombol)
            }
        }
    }

    if (showDatePicker) {
        val hariIni = hariIniIso()
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = isoDateToMillis(uiState.tanggalLahir),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    millisToIsoDate(utcTimeMillis) <= hariIni

                override fun isSelectableYear(year: Int): Boolean =
                    year <= hariIni.take(4).toInt()
            }
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    datePickerState.selectedDateMillis?.let {
                        onValueChange(uiState.copy(tanggalLahir = millisToIsoDate(it), tanggalError = null))
                    }
                    showDatePicker = false
                }) { Text(stringResource(R.string.pilih)) }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text(stringResource(R.string.batal)) }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}