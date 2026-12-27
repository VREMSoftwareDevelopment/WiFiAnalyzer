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
package com.vrem.wifianalyzer.wifi.graphutils

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class ChartUpdaterTest {
    private val textComponent = TextComponent()
    private val configuredSeries = mutableListOf<SeriesData>()
    private val seriesLabel =
        SeriesLabel(
            calculateLabelPosition = { _, _ -> null },
            configure = { seriesData -> textComponent.also { configuredSeries += seriesData } },
        )
    private val lineStyleTracker = LineStyleTracker()
    private val lineLayerFactory = LineLayerFactory()
    private val rangeProvider: CartesianLayerRangeProvider =
        CartesianLayerRangeProvider.fixed(
            minY = -100.0,
            maxY = -20.0,
        )

    private val fixture = ChartUpdater(seriesLabel, lineStyleTracker, lineLayerFactory)

    @Test
    fun syncReturnsLineLayerOnFirstCall() {
        // Arrange
        val populatedData = withPopulatedData()
        // Act
        val actual = fixture.sync(populatedData, rangeProvider)
        // Assert
        assertThat(actual).isNotNull
    }

    @Test
    fun syncUpdatesSeriesSnapshot() {
        // Arrange
        val expected = withPopulatedData()
        // Act
        fixture.sync(expected, rangeProvider)
        // Assert
        assertThat(seriesLabel.seriesSnapshot).isEqualTo(expected)
    }

    @Test
    fun syncRestylesSeriesLabel() {
        // Arrange
        val populatedData = withPopulatedData()
        // Act
        fixture.sync(populatedData, rangeProvider)
        // Assert
        assertThat(seriesLabel.textComponents).containsExactly(textComponent)
        assertThat(configuredSeries).containsExactly(populatedData[0])
    }

    @Test
    fun syncReturnsNullWhenStylesUnchanged() {
        // Arrange
        val firstData = withPopulatedData()
        val expected = withPopulatedData(withSeriesData(dataPoints = listOf(DataPoint(99, -60))))
        fixture.sync(firstData, rangeProvider)
        // Act
        val actual = fixture.sync(expected, rangeProvider)
        // Assert
        assertThat(actual).isNull()
        assertThat(seriesLabel.seriesSnapshot).isEqualTo(expected)
        assertThat(seriesLabel.textComponents).containsExactly(textComponent)
        assertThat(configuredSeries).containsExactly(firstData[0])
    }

    @Test
    fun resetStylesForcesNextSyncToReturnLineLayer() {
        // Arrange
        val populatedData = withPopulatedData()
        val first = fixture.sync(populatedData, rangeProvider)
        // Act
        fixture.resetStyles()
        val actual = fixture.sync(populatedData, rangeProvider)
        // Assert
        assertThat(actual).isNotNull.isNotSameAs(first)
        assertThat(configuredSeries).containsExactly(populatedData[0], populatedData[0])
    }

    private fun withSeriesData(dataPoints: List<DataPoint> = listOf(DataPoint(1, -50))): SeriesData =
        SeriesData(
            dataPoints = dataPoints,
            graphColor = GraphColor(0xFF0000, 0x00FF00),
        )

    private fun withPopulatedData(seriesData: SeriesData = withSeriesData()) = listOf(seriesData)
}
