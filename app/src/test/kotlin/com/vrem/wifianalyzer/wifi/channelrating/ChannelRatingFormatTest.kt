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

import android.os.Build
import androidx.compose.ui.semantics.ProgressBarRangeInfo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.entry
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class ChannelRatingFormatTest {
    private val resources = RobolectricUtil.INSTANCE.mainActivity.resources

    @Test
    fun bestChannelsJoinsChannelsByWidth() {
        // Arrange
        val channelAPCounts =
            listOf(
                withChannelAPCount(42, WiFiWidth.MHZ_80),
                withChannelAPCount(1, WiFiWidth.MHZ_20),
                withChannelAPCount(6, WiFiWidth.MHZ_20),
            )
        // Act
        val actual = bestChannels(channelAPCounts)
        // Assert
        assertThat(actual).containsExactly(
            entry(WiFiWidth.MHZ_20, "1,6"),
            entry(WiFiWidth.MHZ_80, "42"),
        )
    }

    @Test
    fun bestChannelsWithNoChannels() {
        // Act
        val actual = bestChannels(emptyList())
        // Assert
        assertThat(actual).isEmpty()
    }

    @Test
    fun bestChannelsMessageGHZ2OffersGHZ5() {
        // Act
        val actual = bestChannelsMessage(resources, WiFiBand.GHZ2, emptyList())
        // Assert
        assertThat(actual).isEqualTo("None, try alternative Wi-Fi Band 5 GHz")
    }

    @Test
    fun bestChannelsMessageGHZ5() {
        // Act
        val actual = bestChannelsMessage(resources, WiFiBand.GHZ5, emptyList())
        // Assert
        assertThat(actual).isEqualTo("None")
    }

    @Test
    fun bestChannelsMessageWithBestChannels() {
        // Arrange
        val channelAPCounts = listOf(withChannelAPCount(1, WiFiWidth.MHZ_20))
        // Act
        val actual = bestChannelsMessage(resources, WiFiBand.GHZ2, channelAPCounts)
        // Assert
        assertThat(actual).isEqualTo(String.EMPTY)
    }

    @Test
    fun starColorsFillsUpToStrength() {
        // Act
        val actual = starColors(Strength.ONE, 2)
        // Assert
        assertThat(actual).containsExactly(
            SemanticColor.WARNING,
            SemanticColor.WARNING,
            SemanticColor.WARNING,
            SemanticColor.WARNING,
            SemanticColor.REGULAR,
            SemanticColor.REGULAR,
            SemanticColor.REGULAR,
            SemanticColor.REGULAR,
            SemanticColor.REGULAR,
            SemanticColor.REGULAR,
        )
    }

    @Test
    fun starsPerLevelExactFit() {
        // Act
        val actual = starsPerLevel(150, 10)
        // Assert
        assertThat(actual).isEqualTo(3)
    }

    @Test
    fun starsPerLevelRoundsDown() {
        // Act
        val actual = starsPerLevel(199, 10)
        // Assert
        assertThat(actual).isEqualTo(3)
    }

    @Test
    fun starsPerLevelAtLeastOne() {
        // Act
        val actual = starsPerLevel(40, 10)
        // Assert
        assertThat(actual).isEqualTo(1)
    }

    @Test
    fun starRangeZero() {
        // Act
        val actual = starRange(Strength.ZERO)
        // Assert
        assertThat(actual).isEqualTo(ProgressBarRangeInfo(1f, 0f..5f, 4))
    }

    private fun withChannelAPCount(
        channel: Int,
        wiFiWidth: WiFiWidth,
    ): ChannelAPCount = ChannelAPCount(WiFiChannel(channel, channel + 100), wiFiWidth, 1)
}
