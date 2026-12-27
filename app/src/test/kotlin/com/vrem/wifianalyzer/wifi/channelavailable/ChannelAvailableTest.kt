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
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.entry
import org.junit.Test

class ChannelAvailableTest {
    private val countryCode = "US"

    @Test
    fun availableChannelsGroupsWidthsByBand() {
        // Act
        val actual = availableChannels(countryCode)
        // Assert
        assertThat(actual.keys).containsExactly(WiFiBand.GHZ2, WiFiBand.GHZ5, WiFiBand.GHZ6)
        assertThat(actual.getValue(WiFiBand.GHZ2).keys)
            .containsExactly(WiFiWidth.MHZ_20, WiFiWidth.MHZ_40)
        assertThat(actual.getValue(WiFiBand.GHZ5).keys)
            .containsExactly(WiFiWidth.MHZ_20, WiFiWidth.MHZ_40, WiFiWidth.MHZ_80, WiFiWidth.MHZ_160)
        assertThat(actual.getValue(WiFiBand.GHZ6).keys)
            .containsExactly(WiFiWidth.MHZ_20, WiFiWidth.MHZ_40, WiFiWidth.MHZ_80, WiFiWidth.MHZ_160, WiFiWidth.MHZ_320)
    }

    @Test
    fun availableChannelsJoinsChannelNumbers() {
        // Act
        val actual = availableChannels(countryCode)
        // Assert
        assertThat(actual.getValue(WiFiBand.GHZ2)).containsExactly(
            entry(WiFiWidth.MHZ_20, "1, 2, 3, 4, 5, 6, 7, 8, 9, 10, 11"),
            entry(WiFiWidth.MHZ_40, "3, 7, 11"),
        )
    }
}
