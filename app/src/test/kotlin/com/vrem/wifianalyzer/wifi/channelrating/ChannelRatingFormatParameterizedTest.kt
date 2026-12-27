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

import androidx.compose.ui.semantics.ProgressBarRangeInfo
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.experimental.runners.Enclosed
import org.junit.runner.RunWith
import org.junit.runners.Parameterized
import org.junit.runners.Parameterized.Parameters

@RunWith(Enclosed::class)
class ChannelRatingFormatParameterizedTest {
    @RunWith(Parameterized::class)
    class BestChannelsByWidth(
        private val wiFiWidth: WiFiWidth,
    ) {
        @Test
        fun bestChannels() {
            // Arrange
            val base = wiFiWidth.ordinal * 10
            val channelAPCounts =
                WiFiWidth.entries.reversed().flatMap { width ->
                    (1..3).map { ChannelAPCount(WiFiChannel(width.ordinal * 10 + it, 0), width, 1) }
                }
            // Act
            val actual = bestChannels(channelAPCounts)
            // Assert
            assertThat(actual[wiFiWidth]).isEqualTo("${base + 1},${base + 2},${base + 3}")
        }

        companion object {
            @JvmStatic
            @Parameters(name = "{index}: {0}")
            fun data() = WiFiWidth.entries
        }
    }

    @RunWith(Parameterized::class)
    class StarsByStrength(
        private val strength: Strength,
    ) {
        private val size = Strength.entries.size
        private val starsPerLevel = 3

        @Test
        fun starColors() {
            // Arrange
            val filled = strength.ordinal + 1
            val expected =
                List(filled * starsPerLevel) { strength.color } +
                    List((size - filled) * starsPerLevel) { SemanticColor.REGULAR }
            // Act
            val actual = starColors(strength, starsPerLevel)
            // Assert
            assertThat(actual).isEqualTo(expected)
        }

        @Test
        fun starRangeMatchesFilledStars() {
            // Arrange
            val filled = starColors(strength, 1).count { it != SemanticColor.REGULAR }
            // Act
            val actual = starRange(strength)
            // Assert
            assertThat(actual).isEqualTo(ProgressBarRangeInfo(filled.toFloat(), 0f..size.toFloat(), size - 1))
        }

        companion object {
            @JvmStatic
            @Parameters(name = "{index}: {0}")
            fun data() = Strength.entries
        }
    }
}
