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

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.text.TextAutoSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.sp
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.IconSize
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

private val TITLE_SIZE_MIN = 12.sp
private val TITLE_SIZE_STEP = 1.sp

@Composable
fun Title(
    wiFiDetail: WiFiDetail,
    modifier: Modifier,
    color: Color = Color.Unspecified,
) {
    Text(
        wiFiDetail.wiFiIdentifier.title,
        modifier,
        color = color,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
        autoSize = TextAutoSize.StepBased(TITLE_SIZE_MIN, MaterialTheme.typography.bodyLarge.fontSize, TITLE_SIZE_STEP),
    )
}

@Composable
fun ChannelLabel(modifier: Modifier) {
    Text(
        stringResource(R.string.channel_short_name),
        modifier,
        color = AppColors.channel,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

@Composable
fun ChannelNumber(
    wiFiDetail: WiFiDetail,
    modifier: Modifier,
) {
    Text(
        wiFiDetail.wiFiSignal.channelDisplay(),
        modifier,
        color = AppColors.channelNumber,
        fontWeight = FontWeight.Bold,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

@Composable
fun PrimaryFrequency(
    wiFiDetail: WiFiDetail,
    modifier: Modifier,
) {
    Text(
        wiFiDetail.wiFiSignal.primaryFrequencyDisplay(),
        modifier,
        color = AppColors.frequency,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

@Composable
fun Distance(
    wiFiDetail: WiFiDetail,
    modifier: Modifier,
) {
    Text(
        wiFiDetail.wiFiSignal.distance,
        modifier,
        color = AppColors.distance,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.End,
        overflow = TextOverflow.Ellipsis,
        maxLines = 1,
    )
}

@Composable
fun SecurityImage(
    wiFiDetail: WiFiDetail,
    modifier: Modifier,
) {
    Image(
        painterResource(wiFiDetail.wiFiSecurity.security.imageResource),
        null,
        modifier.size(IconSize.small),
    )
}
