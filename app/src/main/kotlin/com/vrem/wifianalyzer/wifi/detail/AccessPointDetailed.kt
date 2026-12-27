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
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.FastRoaming
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSecurityType
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.model.WiFiSignalExtra
import com.vrem.wifianalyzer.wifi.model.WiFiStandard

@Composable
fun AccessPointDetailed(
    wiFiDetail: WiFiDetail,
    modifier: Modifier = Modifier,
    titleColor: Color = Color.Unspecified,
) {
    val wiFiSignal = wiFiDetail.wiFiSignal
    val wiFiSecurity = wiFiDetail.wiFiSecurity
    val context = LocalContext.current
    val vendorName = wiFiDetail.wiFiAdditional.vendorName
    Column(modifier) {
        AccessPointComplete(wiFiDetail, vendor = {}, titleColor = titleColor)
        Text(
            stringResource(wiFiSignal.wiFiBand.textResource),
            color = AppColors.frequency,
            fontWeight = FontWeight.Bold,
        )
        Row {
            ChannelLabel(Modifier.padding(end = Spacing.small))
            Text(
                wiFiSignal.wiFiChannelStart.channel.toString(),
                Modifier.padding(end = Spacing.small),
                color = AppColors.channelNumber,
                fontWeight = FontWeight.Bold,
            )
            Text(
                stringResource(R.string.channel_from_to),
                Modifier.padding(end = Spacing.small),
                color = AppColors.channelNumber,
            )
            Text(
                wiFiSignal.wiFiChannelEnd.channel.toString(),
                Modifier.padding(end = Spacing.small),
                color = AppColors.channelNumber,
                fontWeight = FontWeight.Bold,
            )
            Text(stringResource(wiFiSignal.wiFiWidth.textResource), color = AppColors.frequency)
        }
        Row {
            Text(
                stringResource(wiFiSignal.extra.wiFiStandard.fullResource),
                Modifier.padding(end = Spacing.small),
                color = AppColors.frequency,
                fontWeight = FontWeight.Bold,
            )
            if (wiFiSignal.extra.is80211mc) {
                Text(
                    stringResource(R.string.mc_flag),
                    Modifier.padding(end = Spacing.small),
                    color = AppColors.frequency,
                )
            }
            Text(wiFiSignal.extra.fastRoamingDisplay(context), color = AppColors.frequency)
        }
        Text(wiFiSecurity.capabilities, color = AppColors.security, fontStyle = FontStyle.Italic)
        Text(wiFiSecurity.wiFiSecurityTypesDisplay(context), color = AppColors.security, fontStyle = FontStyle.Italic)
        if (vendorName.isNotBlank()) {
            Text(vendorName)
        }
    }
}

@LightDarkPreviews
@Composable
fun AccessPointDetailedPreview() {
    val wiFiIdentifier = WiFiIdentifier("HOME", "00:11:22:33:44:55")
    val securityTypes = listOf(WiFiSecurityType.PSK.securityTypeId, WiFiSecurityType.SAE.securityTypeId)
    val wiFiSecurity = WiFiSecurity("[WPA2-PSK-CCMP][RSN-SAE-CCMP][ESS]", securityTypes)
    val fastRoaming = listOf(FastRoaming.FR_802_11K, FastRoaming.FR_802_11V)
    val wiFiSignal = WiFiSignal(5180, 5210, WiFiWidth.MHZ_80, -62, WiFiSignalExtra(true, WiFiStandard.AX, fastRoaming))
    val wiFiDetail = WiFiDetail(wiFiIdentifier, wiFiSecurity, wiFiSignal, WiFiAdditional("VENDOR NAME"))
    WiFiAnalyzerTheme {
        AccessPointDetailed(wiFiDetail)
    }
}
