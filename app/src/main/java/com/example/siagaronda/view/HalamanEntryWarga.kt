package com.example.siagaronda.view

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Phone
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.viewmodel.WargaFormViewModel
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.view.AppPasswordField
import com.example.siagaronda.view.AppTextField

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WargaFormScreen(
    container: AppContainer,
    wargaId: Long?,
    onBack: () -> Unit,
    onSaved: () -> Unit
) {
    val viewModel: WargaFormViewModel =
        viewModel(factory = WargaFormViewModel.factory(container, wargaId))
    val state by viewModel.state.collectAsStateWithLifecycle()
    val isEdit = wargaId != null

    Scaffold(
        topBar = {
            TopAppBar(
                title = {
                    Text(
                        stringResource(
                            if (isEdit) R.string.warga_edit else R.string.warga_add
                        )
                    )
                },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back)
                        )
                    }
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
                .verticalScroll(rememberScrollState())
                .padding(dimensionResource(R.dimen.screen_padding)),
            verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.form_field_gap))
        ) {
            AppTextField(
                value = state.nama,
                onValueChange = viewModel::onNamaChange,
                labelRes = R.string.field_nama,
                errorRes = state.namaErrorRes,
                leadingIcon = Icons.Filled.Person
            )

            AppTextField(
                value = state.username,
                onValueChange = viewModel::onUsernameChange,
                labelRes = R.string.username_label,
                errorRes = state.usernameErrorRes,
                leadingIcon = Icons.Filled.Person
            )

            AppPasswordField(
                value = state.password,
                onValueChange = viewModel::onPasswordChange,
                labelRes = if (isEdit) R.string.field_password_baru else R.string.password_label,
                errorRes = state.passwordErrorRes,
                leadingIcon = Icons.Filled.Lock
            )

            AppPasswordField(
                value = state.passwordConfirm,
                onValueChange = viewModel::onPasswordConfirmChange,
                labelRes = if (isEdit) R.string.field_password_baru else R.string.password_label,
                errorRes = state.passwordConfirmErrorRes,
                leadingIcon = Icons.Filled.Lock
            )

            AppTextField(
                value = state.noHp,
                onValueChange = viewModel::onNoHpChange,
                labelRes = R.string.field_no_hp,
                errorRes = state.noHpErrorRes,
                leadingIcon = Icons.Filled.Phone,
                keyboardType = KeyboardType.Phone
            )

            AppTextField(
                value = state.alamat,
                onValueChange = viewModel::onAlamatChange,
                labelRes = R.string.field_alamat,
                errorRes = state.alamatErrorRes,
                leadingIcon = Icons.Filled.Home,
                singleLine = false
            )

            val serverMessage = state.serverMessage
            if (serverMessage != null) {
                Text(
                    text = serverMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (state.errorRes != null) {
                Text(
                    text = stringResource(state.errorRes!!),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            } else if (state.successRes != null) {
                Text(
                    text = stringResource(state.successRes!!),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Button(
                onClick = { viewModel.save(onSaved) },
                enabled = !state.isSaving,
                shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.button_height))
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(dimensionResource(R.dimen.icon_size)),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.button_save))
                }
            }

            Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_lg)))
            Box(modifier = Modifier.height(dimensionResource(R.dimen.spacing_md)))
        }
    }
}
