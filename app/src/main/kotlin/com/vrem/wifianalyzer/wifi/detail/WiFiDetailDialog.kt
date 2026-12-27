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
package com.vrem.wifianalyzer.wifi.detail

import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

@Composable
fun WiFiDetailDialog(
    wiFiDetail: WiFiDetail,
    onDismiss: () -> Unit,
    titleColor: Color = Color.Unspecified,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onDismiss) { Text(stringResource(android.R.string.ok)) } },
        text = { WiFiDetailContent(wiFiDetail, titleColor) },
    )
}

@Composable
fun WiFiDetailContent(
    wiFiDetail: WiFiDetail,
    titleColor: Color,
) {
    ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
        SelectionContainer {
            AccessPointDetailed(wiFiDetail, Modifier.verticalScroll(rememberScrollState()), titleColor)
        }
    }
}

fun showPopup(
    popup: MutableState<WiFiDetail?>,
    wiFiDetail: WiFiDetail,
): () -> Unit = { popup.value = wiFiDetail }

fun closePopup(popup: MutableState<WiFiDetail?>): () -> Unit = { popup.value = null }
