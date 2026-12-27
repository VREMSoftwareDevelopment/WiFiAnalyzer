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
package com.vrem.wifianalyzer.wifi.status

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.detail.WiFiDetailDialog
import com.vrem.wifianalyzer.wifi.detail.closePopup
import com.vrem.wifianalyzer.wifi.detail.showPopup
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

@Composable
fun WiFiStatusHeader(uiState: WiFiStatusHeaderUiState) {
    val popup = remember { mutableStateOf<WiFiDetail?>(null) }
    Column {
        uiState.connection?.let {
            Connection(it.wiFiAdditional.wiFiConnection, row = connectionRow(uiState.connectionViewType, it, popup))
        }
        uiState.unsupportedWiFiBand?.let { WiFiSupportBanner(it) }
        if (uiState.throttling) ThrottlingBanner()
    }
    popup.value?.let { WiFiDetailDialog(it, closePopup(popup)) }
}

private fun connectionRow(
    connectionViewType: ConnectionViewType,
    wiFiDetail: WiFiDetail,
    popup: MutableState<WiFiDetail?>,
): @Composable () -> Unit =
    {
        connectionViewType.accessPoint(wiFiDetail, Modifier.clickable(onClick = showPopup(popup, wiFiDetail))) {}
    }
