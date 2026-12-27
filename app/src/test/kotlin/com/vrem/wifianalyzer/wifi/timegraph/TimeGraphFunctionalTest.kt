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
package com.vrem.wifianalyzer.wifi.timegraph

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.graphutils.DataPoint
import com.vrem.wifianalyzer.wifi.graphutils.GraphUiState
import com.vrem.wifianalyzer.wifi.graphutils.GraphViewport
import com.vrem.wifianalyzer.wifi.graphutils.GraphWrapper
import com.vrem.wifianalyzer.wifi.graphutils.PLACEHOLDER_DETAIL
import com.vrem.wifianalyzer.wifi.graphutils.SeriesCache
import com.vrem.wifianalyzer.wifi.graphutils.SeriesLabel
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class TimeGraphFunctionalTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val settings = MainContext.INSTANCE.settings
    private val accessPoint =
        WiFiDetail(WiFiIdentifier("SSID", "BSSID"), WiFiSecurity.EMPTY, WiFiSignal(2455, 2455, WiFiWidth.MHZ_20, -40))
    private val seriesCache = SeriesCache(listOf())
    private val graphWrapper =
        GraphWrapper(
            GraphViewport(rangeProvider = TimeLayerRangeProvider(settings), placeholderDataPoints = listOf()),
            makeGraph(settings.themeStyle()),
            SeriesLabel(::calculateLabelPosition),
            seriesCache,
        )
    private val fixture = TimeGraph(WiFiBand.GHZ2, DataManager(), graphWrapper)

    @After
    fun tearDown() {
        graphWrapper.destroy()
    }

    @Test
    fun accessPointUnseenThenSeenAgainGetsAPointForEveryScan() {
        // Arrange
        val scans = listOf(true, true, false, false, true)
        // Act
        scans.forEach { update(it) }
        // Assert
        assertThat(seriesCache[accessPoint]?.dataPoints).containsExactly(
            DataPoint(0, -40),
            DataPoint(1, -40),
            DataPoint(2, -110),
            DataPoint(3, -110),
            DataPoint(4, -40),
        )
        assertThat(seriesCache[PLACEHOLDER_DETAIL]?.dataPoints).containsExactly(
            DataPoint(0, -110),
            DataPoint(1, -110),
            DataPoint(2, -110),
            DataPoint(3, -110),
            DataPoint(4, -110),
        )
    }

    @Test
    fun accessPointUnseenBeyondRetentionStartsANewSeries() {
        // Arrange
        val scans = listOf(true) + List(21) { false } + listOf(true)
        // Act
        scans.forEach { update(it) }
        // Assert
        assertThat(seriesCache[accessPoint]?.dataPoints).containsExactly(DataPoint(22, -40))
    }

    private fun update(seen: Boolean) {
        fixture.update(GraphUiState(WiFiBand.GHZ2, if (seen) listOf(accessPoint) else listOf(), -20))
    }
}
