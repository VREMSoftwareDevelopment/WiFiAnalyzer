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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextOverflow
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal

@Composable
fun AccessPointCompact(
    wiFiDetail: WiFiDetail,
    modifier: Modifier = Modifier,
    indicator: @Composable () -> Unit = {},
) {
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            indicator()
            Title(wiFiDetail, Modifier.weight(1f))
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                wiFiDetail.wiFiSignal.levelDisplay(),
                Modifier.padding(start = Spacing.extraLarge, end = Spacing.small),
                color = wiFiDetail.wiFiSignal.strengthColor.color(),
                overflow = TextOverflow.Ellipsis,
                maxLines = 1,
            )
            ChannelLabel(Modifier.padding(end = Spacing.small))
            ChannelNumber(wiFiDetail, Modifier.padding(end = Spacing.small))
            PrimaryFrequency(wiFiDetail, Modifier.padding(end = Spacing.small))
            SecurityImage(wiFiDetail, Modifier.padding(end = Spacing.small))
            Distance(wiFiDetail, Modifier.weight(1f))
        }
    }
}

@LightDarkPreviews
@Composable
fun AccessPointCompactPreview() {
    val wiFiDetail =
        WiFiDetail(
            WiFiIdentifier("HOME", "00:11:22:33:44:55"),
            WiFiSecurity("[WPA2-PSK-CCMP][ESS]"),
            WiFiSignal(2437, 2437, WiFiWidth.MHZ_20, -48),
        )
    WiFiAnalyzerTheme {
        AccessPointCompact(wiFiDetail)
    }
}
