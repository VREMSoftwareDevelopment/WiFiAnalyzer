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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.IconSize
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.model.WiFiSignalExtra
import com.vrem.wifianalyzer.wifi.model.WiFiStandard

@Composable
fun AccessPointComplete(
    wiFiDetail: WiFiDetail,
    modifier: Modifier = Modifier,
    indicator: @Composable () -> Unit = {},
    titleColor: Color = Color.Unspecified,
    vendor: @Composable () -> Unit = vendor(wiFiDetail),
) {
    val wiFiSignal = wiFiDetail.wiFiSignal
    val strength = wiFiSignal.strengthColor.color()
    Column(modifier) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            indicator()
            Title(wiFiDetail, Modifier.weight(1f), titleColor)
        }
        Row {
            Column(Modifier.padding(end = Spacing.small)) {
                Text(wiFiSignal.levelDisplay(), color = strength)
                Box(Modifier.align(Alignment.CenterHorizontally)) {
                    Icon(
                        painterResource(wiFiSignal.strength.imageResource),
                        null,
                        Modifier.size(IconSize.large),
                        strength,
                    )
                    Text(
                        stringResource(wiFiSignal.extra.wiFiStandard.valueResource),
                        Modifier.align(Alignment.BottomStart),
                        color = AppColors.frequency,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                    )
                    SecurityImage(wiFiDetail, Modifier.align(Alignment.BottomEnd))
                }
            }
            Column {
                Row {
                    ChannelLabel(Modifier.padding(end = Spacing.small))
                    ChannelNumber(wiFiDetail, Modifier.padding(end = Spacing.small))
                    PrimaryFrequency(wiFiDetail, Modifier.padding(end = Spacing.small))
                    Distance(wiFiDetail, Modifier.weight(1f))
                }
                Row {
                    Text(
                        wiFiSignal.frequencyRangeDisplay(),
                        Modifier.padding(end = Spacing.small),
                        color = AppColors.frequency,
                    )
                    Text(
                        stringResource(wiFiSignal.wiFiWidth.textResource),
                        Modifier.padding(end = Spacing.small),
                        color = AppColors.frequency,
                    )
                    vendor()
                }
                Text(
                    wiFiDetail.wiFiSecurity.securitiesDisplay(),
                    color = AppColors.security,
                    fontStyle = FontStyle.Italic,
                )
            }
        }
    }
}

private fun vendor(wiFiDetail: WiFiDetail): @Composable () -> Unit {
    val vendorName = wiFiDetail.wiFiAdditional.vendorName
    if (vendorName.isBlank()) return {}
    return { Text(vendorName, overflow = TextOverflow.Ellipsis, maxLines = 1) }
}

@LightDarkPreviews
@Composable
fun AccessPointCompletePreview() {
    val wiFiDetail =
        WiFiDetail(
            WiFiIdentifier("HOME", "00:11:22:33:44:55"),
            WiFiSecurity("[WPA2-PSK-CCMP][RSN-SAE-CCMP][ESS]"),
            WiFiSignal(5180, 5210, WiFiWidth.MHZ_80, -62, WiFiSignalExtra(wiFiStandard = WiFiStandard.AX)),
            WiFiAdditional("VENDOR NAME"),
        )
    WiFiAnalyzerTheme {
        AccessPointComplete(wiFiDetail)
    }
}
