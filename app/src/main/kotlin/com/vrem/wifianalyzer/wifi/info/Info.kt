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
package com.vrem.wifianalyzer.wifi.info

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Link
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

@Composable
fun WiFiOffInfo(onEnableWiFi: () -> Unit) {
    FilledTonalButton(onEnableWiFi, Modifier.padding(top = Spacing.large)) {
        Text(stringResource(R.string.wifi_turn_on))
    }
}

@Composable
fun LocationOffInfo(onEnableLocation: () -> Unit) {
    FilledTonalButton(onEnableLocation, Modifier.padding(top = Spacing.large)) {
        Text(stringResource(R.string.location_turn_on))
    }
}

@Composable
fun ThrottlingInfo() {
    Text(
        stringResource(R.string.throttling_msg),
        Modifier
            .fillMaxWidth()
            .padding(top = Spacing.large),
        color = AppColors.warning,
    )
}

@Composable
fun LocationInfo() {
    Text(
        stringResource(R.string.permission_msg),
        Modifier
            .fillMaxWidth()
            .padding(top = Spacing.large),
    )
    Row(
        Modifier
            .fillMaxWidth()
            .padding(top = Spacing.large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_location_on), null, tint = AppColors.selected)
        Text(stringResource(R.string.location_msg), Modifier.padding(start = Spacing.large))
    }
}

@Composable
fun FaqInfo() {
    Text(
        stringResource(R.string.no_data_msg),
        Modifier.padding(top = Spacing.large),
        textAlign = TextAlign.Center,
    )
    Link(stringResource(R.string.no_data_url))
}

@LightDarkPreviews
@Composable
fun InfoPreview() {
    WiFiAnalyzerTheme {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            WiFiOffInfo(onEnableWiFi = {})
            ThrottlingInfo()
            LocationInfo()
            LocationOffInfo(onEnableLocation = {})
            FaqInfo()
        }
    }
}
