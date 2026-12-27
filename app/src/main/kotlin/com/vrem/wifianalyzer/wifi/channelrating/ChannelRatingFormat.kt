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
package com.vrem.wifianalyzer.wifi.channelrating

import android.content.res.Resources
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.Strength

private const val CHANNEL_SEPARATOR = ","

fun bestChannels(channelAPCounts: List<ChannelAPCount>): Map<WiFiWidth, String> =
    WiFiWidth.entries
        .associateWith { wiFiWidth ->
            channelAPCounts
                .filter { it.wiFiWidth == wiFiWidth }
                .joinToString(CHANNEL_SEPARATOR) { it.wiFiChannel.channel.toString() }
        }.filterValues { it.isNotEmpty() }

fun bestChannelsMessage(
    resources: Resources,
    wiFiBand: WiFiBand,
    channelAPCounts: List<ChannelAPCount>,
): String =
    when {
        channelAPCounts.isNotEmpty() -> String.EMPTY
        WiFiBand.GHZ2 == wiFiBand ->
            resources.getString(
                R.string.channel_rating_best_alternative,
                resources.getString(R.string.channel_rating_best_none),
                resources.getString(WiFiBand.GHZ5.textResource),
            )
        else -> resources.getString(R.string.channel_rating_best_none)
    }

fun starsPerLevel(
    columnWidth: Int,
    starWidth: Int,
): Int = maxOf(1, columnWidth / (starWidth * Strength.entries.size))

fun starColors(
    strength: Strength,
    starsPerLevel: Int,
): List<SemanticColor> =
    Strength.entries.flatMap { level ->
        List(starsPerLevel) { if (level <= strength) strength.color else SemanticColor.REGULAR }
    }

fun starRange(strength: Strength): ProgressBarRangeInfo =
    ProgressBarRangeInfo(strength.ordinal + 1f, 0f..Strength.entries.size.toFloat(), Strength.entries.size - 1)
