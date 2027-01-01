package com.example.siagaronda.view

import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.res.dimensionResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import com.example.siagaronda.R

/**
 * Field teks standar aplikasi: label, ikon, error, dan gaya sudut konsisten.
 * Tidak ada teks pendukung sebelum validasi dijalankan (setelah Simpan).
 * Saat tidak valid, satu baris merah tampil: bila ada keterangan format
 * ([supportTextRes]) kalimat itulah yang dipakai, selain itu pesan error.
 * Tinggi field memakai minimum, bukan kunci, agar teks pendukung tidak terpotong.
 */
@Composable
fun AppTextField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    errorRes: Int? = null,
    supportTextRes: Int? = null,
    leadingIcon: ImageVector? = null,
    keyboardType: KeyboardType = KeyboardType.Text,
    imeAction: ImeAction = ImeAction.Next,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        leadingIcon = leadingIcon?.let { icon ->
            { Icon(imageVector = icon, contentDescription = null) }
        },
        supportingText = errorRes?.let { err ->
            {
                Text(
                    text = stringResource(supportTextRes ?: err),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        isError = errorRes != null,
        singleLine = singleLine,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(R.dimen.field_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
        keyboardOptions = KeyboardOptions(keyboardType = keyboardType, imeAction = imeAction)
    )
}

/** Field kata sandi dengan tombol tampil/sembunyi (content description dari resources). */
@Composable
fun AppPasswordField(
    value: String,
    onValueChange: (String) -> Unit,
    labelRes: Int,
    errorRes: Int? = null,
    supportTextRes: Int? = null,
    leadingIcon: ImageVector? = null,
    imeAction: ImeAction = ImeAction.Done,
    enabled: Boolean = true,
    modifier: Modifier = Modifier
) {
    var visible by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = value,
        onValueChange = onValueChange,
        label = { Text(stringResource(labelRes)) },
        leadingIcon = leadingIcon?.let { icon ->
            { Icon(imageVector = icon, contentDescription = null) }
        },
        trailingIcon = {
            IconButton(onClick = { visible = !visible }) {
                Icon(
                    imageVector = if (visible) Icons.Filled.VisibilityOff else Icons.Filled.Visibility,
                    contentDescription = stringResource(
                        if (visible) R.string.cd_hide_password else R.string.cd_show_password
                    )
                )
            }
        },
        supportingText = errorRes?.let { err ->
            {
                Text(
                    text = stringResource(supportTextRes ?: err),
                    color = MaterialTheme.colorScheme.error
                )
            }
        },
        isError = errorRes != null,
        singleLine = true,
        enabled = enabled,
        visualTransformation = if (visible) VisualTransformation.None else PasswordVisualTransformation(),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = dimensionResource(R.dimen.field_height)),
        shape = RoundedCornerShape(dimensionResource(R.dimen.corner_radius)),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password, imeAction = imeAction)
    )
}
