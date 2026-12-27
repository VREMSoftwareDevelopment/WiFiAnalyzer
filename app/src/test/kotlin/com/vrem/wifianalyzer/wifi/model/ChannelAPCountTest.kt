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
package com.vrem.wifianalyzer.wifi.model

import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class ChannelAPCountTest {
    private val frequency = 2435
    private val channel = 10
    private val count = 111
    private val wiFiChannel = WiFiChannel(channel, frequency)
    private val fixture = ChannelAPCount(wiFiChannel, WiFiWidth.MHZ_40, count)

    @Test
    fun compareToUsingSameCountAndChannel() {
        // Arrange
        val wiFiChannel = WiFiChannel(channel, frequency)
        val other = ChannelAPCount(wiFiChannel, WiFiWidth.MHZ_20, count)
        // Act & Assert
        assertThat(fixture.compareTo(other)).isEqualTo(0)
    }

    @Test
    fun compareToUsingDifferentCount() {
        // Arrange
        val wiFiChannel = WiFiChannel(channel, frequency)
        val other = ChannelAPCount(wiFiChannel, WiFiWidth.MHZ_20, count + 1)
        // Act & Assert
        assertThat(fixture.compareTo(other)).isEqualTo(-1)
    }

    @Test
    fun compareToUsingDifferentChannel() {
        // Arrange
        val wiFiChannel = WiFiChannel(channel + 1, frequency)
        val other = ChannelAPCount(wiFiChannel, WiFiWidth.MHZ_20, count)
        // Act & Assert
        assertThat(fixture.compareTo(other)).isEqualTo(-1)
    }

    @Test
    fun compareToUsingDifferentFrequency() {
        // Arrange
        val wiFiChannel = WiFiChannel(channel, frequency + 1)
        val other = ChannelAPCount(wiFiChannel, WiFiWidth.MHZ_20, count)
        // Act & Assert
        assertThat(fixture.compareTo(other)).isEqualTo(-1)
    }
}
