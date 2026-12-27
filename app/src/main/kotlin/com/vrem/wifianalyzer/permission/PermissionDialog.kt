/*
 * WiFiAnalyzer
 * Copyright (C) 2015 - 2026 VREM Software Development <VREMSoftwareDevelopment@gmail.com>
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */
package com.vrem.wifianalyzer.permission

import androidx.activity.result.ActivityResultLauncher
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.DialogTitle
import com.vrem.wifianalyzer.wifi.info.FaqInfo
import com.vrem.wifianalyzer.wifi.info.LocationInfo
import com.vrem.wifianalyzer.wifi.info.ThrottlingInfo
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OpenClass
class PermissionRequest(
    private val permissionLauncher: ActivityResultLauncher<String>,
    private val onCancel: () -> Unit,
) {
    private val visibleState = MutableStateFlow(false)

    fun visible(): StateFlow<Boolean> = visibleState

    fun show() {
        visibleState.value = true
    }

    fun dismiss() {
        visibleState.value = false
    }

    fun confirm() {
        dismiss()
        permissionLauncher.launch(LOCATION_PERMISSION)
    }

    fun cancel() {
        dismiss()
        onCancel()
    }
}

@Composable
fun PermissionDialog(
    onConfirm: () -> Unit,
    onCancel: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onConfirm) { Text(stringResource(android.R.string.ok)) } },
        dismissButton = { TextButton(onCancel) { Text(stringResource(android.R.string.cancel)) } },
        title = { DialogTitle(R.drawable.ic_app, R.string.app_full_name) },
        text = { PermissionContent() },
    )
}

@Composable
private fun PermissionContent() {
    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            ThrottlingInfo()
            LocationInfo()
            FaqInfo()
        }
    }
}
