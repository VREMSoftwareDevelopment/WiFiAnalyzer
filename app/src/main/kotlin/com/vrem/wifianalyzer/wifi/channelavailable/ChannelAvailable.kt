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

import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth

private val BAND_WIDTHS =
    listOf(
        WiFiBand.GHZ2 to WiFiWidth.MHZ_20,
        WiFiBand.GHZ2 to WiFiWidth.MHZ_40,
        WiFiBand.GHZ5 to WiFiWidth.MHZ_20,
        WiFiBand.GHZ5 to WiFiWidth.MHZ_40,
        WiFiBand.GHZ5 to WiFiWidth.MHZ_80,
        WiFiBand.GHZ5 to WiFiWidth.MHZ_160,
        WiFiBand.GHZ6 to WiFiWidth.MHZ_20,
        WiFiBand.GHZ6 to WiFiWidth.MHZ_40,
        WiFiBand.GHZ6 to WiFiWidth.MHZ_80,
        WiFiBand.GHZ6 to WiFiWidth.MHZ_160,
        WiFiBand.GHZ6 to WiFiWidth.MHZ_320,
    )

fun availableChannels(countryCode: String): Map<WiFiBand, Map<WiFiWidth, String>> =
    BAND_WIDTHS.groupBy({ it.first }, { it.second }).mapValues { (wiFiBand, wiFiWidths) ->
        wiFiWidths.associateWith {
            wiFiBand.wiFiChannels.availableChannels(it, wiFiBand, countryCode).joinToString()
        }
    }
