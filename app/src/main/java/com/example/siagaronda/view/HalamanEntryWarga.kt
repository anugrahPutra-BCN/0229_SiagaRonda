package com.example.siagaronda.view

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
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
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.siagaronda.R
import com.example.siagaronda.repositori.AppContainer
import com.example.siagaronda.ui.theme.HeaderGradientBottom
import com.example.siagaronda.ui.theme.HeaderGradientMid
import com.example.siagaronda.ui.theme.HeaderGradientTop
import com.example.siagaronda.view.AppPasswordField
import com.example.siagaronda.view.AppTextField
import com.example.siagaronda.viewmodel.WargaFormViewModel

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

    Scaffold { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .background(MaterialTheme.colorScheme.background)
                .padding(innerPadding)
        ) {
            // Header siluet malam dengan tombol kembali.
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(dimensionResource(R.dimen.warga_header_height))
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                HeaderGradientTop,
                                HeaderGradientMid,
                                HeaderGradientBottom
                            )
                        )
                    )
            ) {
                Image(
                    painter = painterResource(R.drawable.bg_siluet_header),
                    contentDescription = null,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.header_siluet_height))
                )
                Row(
                    modifier = Modifier
                        .statusBarsPadding()
                        .padding(dimensionResource(R.dimen.spacing_lg)),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            tint = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                    Spacer(modifier = Modifier.width(dimensionResource(R.dimen.spacing_xs)))
                    Column {
                        Text(
                            text = stringResource(
                                if (isEdit) R.string.warga_edit else R.string.warga_add
                            ),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                        Text(
                            text = stringResource(R.string.warga_form_subtitle),
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.inverseOnSurface
                        )
                    }
                }
            }

            Column(
                modifier = Modifier
                    .weight(1f)
                    .verticalScroll(rememberScrollState())
                    .padding(dimensionResource(R.dimen.screen_padding)),
                verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.spacing_md))
            ) {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.card_elevation)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.form_field_gap))
                    ) {
                        Text(
                            text = stringResource(R.string.warga_section_data),
                            style = MaterialTheme.typography.titleSmall
                        )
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
                            supportTextRes = R.string.warga_username_hint,
                            leadingIcon = Icons.Filled.Person
                        )
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.card_elevation)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.form_field_gap))
                    ) {
                        Text(
                            text = stringResource(R.string.warga_section_kontak),
                            style = MaterialTheme.typography.titleSmall
                        )
                        AppTextField(
                            value = state.noHp,
                            onValueChange = viewModel::onNoHpChange,
                            labelRes = R.string.field_no_hp,
                            errorRes = state.noHpErrorRes,
                            supportTextRes = R.string.warga_no_hp_hint,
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
                    }
                }

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius_large)),
                    elevation = CardDefaults.cardElevation(
                        defaultElevation = dimensionResource(R.dimen.card_elevation)
                    ),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.surface
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(dimensionResource(R.dimen.card_padding)),
                        verticalArrangement = Arrangement.spacedBy(dimensionResource(R.dimen.form_field_gap))
                    ) {
                        Text(
                            text = stringResource(R.string.warga_section_sandi),
                            style = MaterialTheme.typography.titleSmall
                        )
                        AppPasswordField(
                            value = state.password,
                            onValueChange = viewModel::onPasswordChange,
                            labelRes = if (isEdit) R.string.field_password_baru else R.string.password_label,
                            errorRes = state.passwordErrorRes,
                            supportTextRes = R.string.warga_password_hint,
                            leadingIcon = Icons.Filled.Lock
                        )
                        AppPasswordField(
                            value = state.passwordConfirm,
                            onValueChange = viewModel::onPasswordConfirmChange,
                            labelRes = R.string.field_password_confirm,
                            errorRes = state.passwordConfirmErrorRes,
                            leadingIcon = Icons.Filled.Lock
                        )
                    }
                }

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
                        color = MaterialTheme.colorScheme.secondary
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

                OutlinedButton(
                    onClick = onBack,
                    enabled = !state.isSaving,
                    shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(dimensionResource(R.dimen.button_height))
                ) {
                    Text(stringResource(R.string.button_cancel))
                }

                Spacer(modifier = Modifier.height(dimensionResource(R.dimen.spacing_sm)))
            }
        }
    }
}
