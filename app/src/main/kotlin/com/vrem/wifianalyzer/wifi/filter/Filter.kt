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
package com.vrem.wifianalyzer.wifi.filter

import androidx.compose.foundation.layout.Row
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.res.stringResource
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.DialogTitle
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OpenClass
class Filter(
    private val filtersAdapter: FiltersAdapter,
) {
    private val visibleState = MutableStateFlow(false)

    fun filtersAdapter(): FiltersAdapter = filtersAdapter

    fun visible(): StateFlow<Boolean> = visibleState

    fun show() {
        visibleState.value = true
    }

    fun dismiss() {
        visibleState.value = false
    }

    fun close() {
        dismiss()
        filtersAdapter.reload()
    }

    fun apply() {
        dismiss()
        filtersAdapter.save()
    }

    fun reset() {
        dismiss()
        filtersAdapter.reset()
    }
}

@Composable
fun FilterDialog(
    filtersAdapter: FiltersAdapter,
    onReset: () -> Unit,
    onClose: () -> Unit,
    onApply: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onApply) { Text(stringResource(R.string.filter_apply)) } },
        dismissButton = { FilterDismissButtons(onReset, onClose) },
        title = { DialogTitle(R.drawable.ic_filter_list, R.string.filter_title) },
        text = { FilterContent(filtersAdapter) },
    )
}

@Composable
private fun FilterDismissButtons(
    onReset: () -> Unit,
    onClose: () -> Unit,
) {
    Row {
        TextButton(onClose) { Text(stringResource(R.string.filter_close)) }
        TextButton(onReset) { Text(stringResource(R.string.filter_reset)) }
    }
}

@Composable
private fun FilterContent(filtersAdapter: FiltersAdapter) {
    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
        FilterScreen(
            filtersAdapter.ssidAdapter(),
            filtersAdapter.wiFiBandAdapter(),
            filtersAdapter.strengthAdapter(),
            filtersAdapter.securityAdapter(),
        )
    }
}
