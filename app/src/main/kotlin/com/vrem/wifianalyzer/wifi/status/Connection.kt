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

import android.net.wifi.WifiInfo
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.detail.AccessPointCompact
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSignal

@Composable
fun Connection(
    wiFiConnection: WiFiConnection,
    modifier: Modifier = Modifier,
    row: @Composable () -> Unit,
) {
    Column(
        modifier
            .background(AppColors.background)
            .padding(horizontal = Spacing.large),
    ) {
        Text(
            stringResource(R.string.current_connection),
            Modifier.padding(end = Spacing.small),
            color = AppColors.selected,
            fontWeight = FontWeight.Bold,
        )
        row()
        LinkSpeedAndIpAddress(wiFiConnection.ipAddress, wiFiConnection.linkSpeed)
        HorizontalDivider(color = AppColors.selected)
    }
}

@Composable
private fun LinkSpeedAndIpAddress(
    ipAddress: String,
    linkSpeed: Int,
) {
    Row {
        linkSpeedText(linkSpeed)?.let {
            Text(
                it,
                Modifier.padding(start = Spacing.extraLarge, end = Spacing.small),
                color = AppColors.selected,
                fontWeight = FontWeight.Bold,
            )
        }
        Text(
            ipAddress,
            Modifier.padding(end = Spacing.small),
            color = AppColors.selected,
            fontWeight = FontWeight.Bold,
        )
    }
}

private fun linkSpeedText(linkSpeed: Int): String? =
    if (linkSpeed == WifiInfo.LINK_SPEED_UNKNOWN) {
        null
    } else {
        "$linkSpeed${WifiInfo.LINK_SPEED_UNITS}"
    }

@LightDarkPreviews
@Composable
fun ConnectionPreview() {
    val wiFiIdentifier = WiFiIdentifier("HOME", "00:11:22:33:44:55")
    val wiFiDetail = WiFiDetail(wiFiIdentifier, wiFiSignal = WiFiSignal(2437, 2437, WiFiWidth.MHZ_20, -48))
    WiFiAnalyzerTheme {
        Connection(WiFiConnection(wiFiIdentifier, "192.0.2.10", 866)) { AccessPointCompact(wiFiDetail) }
    }
}
