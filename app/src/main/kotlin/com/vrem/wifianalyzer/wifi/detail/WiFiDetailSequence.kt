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

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

@Composable
fun WiFiDetailSequence(
    wiFiDetails: Map<WiFiDetail, Color>,
    onDismiss: () -> Unit,
) {
    val index = remember { mutableIntStateOf(0) }
    val (wiFiDetail, titleColor) = wiFiDetails.entries.elementAt(index.intValue)
    key(index.intValue) {
        AlertDialog(
            onDismiss,
            nextButton(index, wiFiDetails.size),
            dismissButton = { TextButton(onDismiss) { Text(stringResource(R.string.filter_close)) } },
            text = { WiFiDetailContent(wiFiDetail, titleColor) },
        )
    }
}

private fun nextButton(
    index: MutableIntState,
    count: Int,
): @Composable () -> Unit {
    if (index.intValue == count - 1) return {}
    return { TextButton(showNext(index, index.intValue + 1)) { Text(stringResource(android.R.string.ok)) } }
}

private fun showNext(
    index: MutableIntState,
    next: Int,
): () -> Unit = { index.intValue = next }
