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
package com.vrem.wifianalyzer.wifi.channelavailable

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Link
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth

@Composable
fun ChannelAvailableScreen(
    countryCode: String,
    countryName: String,
    availableChannels: Map<WiFiBand, Map<WiFiWidth, String>>,
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Link(stringResource(R.string.wifi_channels_list_url), Modifier.padding(bottom = Spacing.large))
        Row {
            Text(
                countryCode,
                Modifier.padding(end = Spacing.medium),
                color = AppColors.selected,
                fontWeight = FontWeight.Bold,
            )
            Text(countryName, color = AppColors.selected, fontWeight = FontWeight.Bold)
        }
        availableChannels.forEach { (wiFiBand, channels) ->
            Text(
                stringResource(wiFiBand.textResource),
                Modifier.padding(top = Spacing.large),
                color = AppColors.selected,
                fontWeight = FontWeight.Bold,
            )
            channels.forEach { (wiFiWidth, channelNumbers) ->
                Text(
                    stringResource(wiFiWidth.textResource),
                    Modifier.padding(start = Spacing.medium),
                    fontWeight = FontWeight.Bold,
                )
                Text(channelNumbers, Modifier.padding(start = Spacing.large), color = AppColors.channelNumber)
            }
        }
    }
}

@LightDarkPreviews
@Composable
fun ChannelAvailableScreenPreview() {
    WiFiAnalyzerTheme {
        ChannelAvailableScreen("US", "United States", availableChannels("US"))
    }
}
