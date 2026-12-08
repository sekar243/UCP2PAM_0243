package com.example.ternakku.view

import android.widget.Toast
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.ternakku.R
import com.example.ternakku.uicontroller.route.DestinasiEdit
import com.example.ternakku.viewmodel.EditViewModel
import com.example.ternakku.viewmodel.PenyediaanViewModel

@Composable
fun HalamanEdit(
    navigateBack: () -> Unit,
    viewModel: EditViewModel = viewModel(factory = PenyediaanViewModel.Factory)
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
                title = stringResource(DestinasiEdit.titleRes),
                canNavigateBack = true,
                navigateUp = navigateBack
            )
        }
    ) { padding ->
        if (state.isLoading) {
            LoadingView(Modifier.padding(padding))
        } else {
            FormInputHewan(
                uiState = state,
                onValueChange = viewModel::updateUiState,
                onSimpan = viewModel::updateHewan,
                labelTombol = stringResource(R.string.tombol_simpan),
                modifier = Modifier.padding(padding)
            )
        }
    }
}