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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.NoData
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.info.FaqInfo
import com.vrem.wifianalyzer.wifi.info.LocationInfo
import com.vrem.wifianalyzer.wifi.info.LocationOffInfo
import com.vrem.wifianalyzer.wifi.info.ThrottlingInfo
import com.vrem.wifianalyzer.wifi.info.WiFiOffInfo

private val PROGRESS_SIZE = 16.dp
private val PROGRESS_STROKE_WIDTH = 2.dp

@Composable
fun Warning(
    uiState: WarningUiState,
    onEnableWiFi: () -> Unit,
    onEnableLocation: () -> Unit,
) {
    if (!uiState.visible) return
    Column(
        Modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        CircularProgressIndicator(
            Modifier
                .padding(top = Spacing.large)
                .size(PROGRESS_SIZE),
            strokeWidth = PROGRESS_STROKE_WIDTH,
        )
        Text(
            stringResource(R.string.scanner_message),
            Modifier.padding(top = Spacing.large),
            color = AppColors.success,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center,
        )
        if (uiState.noData) NoData(Modifier.padding(top = Spacing.large))
        if (uiState.wiFiOff) WiFiOffInfo(onEnableWiFi)
        if (uiState.locationOff) LocationOffInfo(onEnableLocation)
        if (uiState.noLocation) {
            ThrottlingInfo()
            LocationInfo()
        }
        FaqInfo()
    }
}

@LightDarkPreviews
@Composable
fun WarningPreview() {
    WiFiAnalyzerTheme {
        Warning(
            WarningUiState(noData = true, noLocation = true, wiFiOff = true, locationOff = true),
            onEnableWiFi = {},
            onEnableLocation = {},
        )
    }
}
