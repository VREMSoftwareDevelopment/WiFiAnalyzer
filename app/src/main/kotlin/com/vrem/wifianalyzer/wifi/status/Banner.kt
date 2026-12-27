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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand

@Composable
fun WiFiSupportBanner(wiFiBand: WiFiBand) {
    Banner(wiFiBand.textResource)
}

@Composable
fun ThrottlingBanner() {
    Banner(R.string.wifi_throttling_on)
}

@Composable
private fun Banner(
    @StringRes text: Int,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .padding(start = Spacing.large, top = Spacing.large, end = Spacing.large),
        Arrangement.Center,
        Alignment.CenterVertically,
    ) {
        Icon(painterResource(R.drawable.ic_close), null, tint = AppColors.error)
        Text(stringResource(text), fontWeight = FontWeight.Bold)
    }
}

@LightDarkPreviews
@Composable
fun WiFiSupportBannerPreview() {
    WiFiAnalyzerTheme {
        WiFiSupportBanner(WiFiBand.GHZ6)
    }
}

@LightDarkPreviews
@Composable
fun ThrottlingBannerPreview() {
    WiFiAnalyzerTheme {
        ThrottlingBanner()
    }
}
