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
import androidx.compose.ui.graphics.Color
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.settings.ThemeStyle
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import kotlinx.coroutines.isActive
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.doReturn
import org.mockito.Mockito.verifyNoMoreInteractions
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import java.util.AbstractMap.SimpleEntry

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class GraphWrapperTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val graphAxes = GraphBuilder(ThemeStyle.DARK, R.string.graph_time_axis_x).build()
    private val marker = createMarker()
    private val markerVisibilityListener = MarkerVisibilityListenerWrapper {}
    private val markerController = MarkerControllerWrapper(0f) {}
    private val seriesCache: SeriesCache = mock()
    private val seriesLabel: SeriesLabel = mock()
    private val markerInteraction: MarkerInteraction = mock()
    private val chartUpdater: ChartUpdater = mock()
    private val lineLayer = LineCartesianLayer(LineCartesianLayer.LineProvider.series())
    private val graphColors = GraphColors()
    private val seriesData = SeriesData()
    private val dataPoint = DataPoint(1, 2)
    private val wiFiDetail = WiFiDetail.EMPTY
    private val rangeProvider = CartesianLayerRangeProvider.fixed()
    private val graphViewport =
        GraphViewport(
            rangeProvider = rangeProvider,
            placeholderDataPoints = emptyList(),
        )
    private lateinit var fixture: GraphWrapper

    @Before
    fun setUp() {
        doReturn(marker).whenever(markerInteraction).marker
        doReturn(markerVisibilityListener).whenever(markerInteraction).markerVisibilityListener
        doReturn(markerController).whenever(markerInteraction).markerController
        fixture =
            GraphWrapper(
                graphViewport,
                graphAxes,
                seriesLabel,
                seriesCache,
                graphColors,
                markerInteraction,
                chartUpdater,
            )
    }

    @After
    fun tearDown() {
        verify(markerInteraction).marker
        verify(markerInteraction).markerVisibilityListener
        verify(markerInteraction).markerController
        verifyNoMoreInteractions(
            seriesCache,
            seriesLabel,
            markerInteraction,
            chartUpdater,
        )
    }

    @Test
    fun graphChartCombinesAxesMarkerAndSeriesLabel() {
        // Act
        val actual = fixture.graphChart
        // Assert
        assertThat(actual.axes).isSameAs(graphAxes)
        assertThat(actual.marker).isSameAs(marker)
        assertThat(actual.markerVisibilityListener).isSameAs(markerVisibilityListener)
        assertThat(actual.markerController).isSameAs(markerController)
        assertThat(actual.decorations).containsExactly(seriesLabel)
    }

    @Test
    fun removeSeries() {
        // Arrange
        val newSeries: Set<WiFiDetail> = setOf()
        val difference: List<WiFiDetail> = listOf()
        val removed = listOf(seriesData)
        val populatedEntries: List<SeriesEntry> = listOf(SimpleEntry(wiFiDetail, seriesData))
        doReturn(difference).whenever(seriesCache).difference(newSeries)
        doReturn(removed).whenever(seriesCache).remove(difference)
        doReturn(populatedEntries).whenever(seriesCache).populatedEntries()
        // Act
        fixture.removeSeries(newSeries)
        // Assert
        verify(seriesCache).difference(newSeries)
        verify(seriesCache).remove(difference)
        verify(seriesCache).populatedEntries()
        verify(chartUpdater).resetStyles()
        verify(markerInteraction).updatePointMap(populatedEntries)
    }

    @Test
    fun differenceSeries() {
        // Arrange
        val newSeries: Set<WiFiDetail> = setOf()
        val expected: List<WiFiDetail> = listOf()
        doReturn(expected).whenever(seriesCache).difference(newSeries)
        // Act
        val actual = fixture.differenceSeries(newSeries)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(seriesCache).difference(newSeries)
    }

    @Test
    fun addSeriesWhenSeriesExistsDoesNotAddSeries() {
        // Arrange
        doReturn(true).whenever(seriesCache).contains(wiFiDetail)
        // Act
        val actual = fixture.addSeries(wiFiDetail, listOf(dataPoint), false)
        // Assert
        assertThat(actual).isFalse
        verify(seriesCache).contains(wiFiDetail)
        verify(seriesCache, never()).put(wiFiDetail, seriesData)
    }

    @Test
    fun addSeries() {
        // Arrange
        val seriesDataCaptor = argumentCaptor<SeriesData>()
        doReturn(false).whenever(seriesCache).contains(wiFiDetail)
        doReturn(seriesData).whenever(seriesCache).put(eq(wiFiDetail), seriesDataCaptor.capture())
        // Act
        val actual = fixture.addSeries(wiFiDetail, listOf(dataPoint), true)
        // Assert
        assertThat(actual).isTrue
        val actualSeriesData = seriesDataCaptor.firstValue
        verify(seriesCache).contains(wiFiDetail)
        verify(seriesCache).put(wiFiDetail, actualSeriesData)
        assertThat(actualSeriesData.dataPoints).containsExactly(dataPoint)
        assertThat(actualSeriesData.drawBackground).isTrue
    }

    @Test
    fun updateSeriesWhenSeriesDoesNotExistsDoesNotUpdateSeries() {
        // Arrange
        doReturn(null).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.updateSeries(wiFiDetail, listOf(dataPoint), true)
        // Assert
        assertThat(actual).isFalse
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun updateSeriesWhenSeriesDoesExists() {
        // Arrange
        val connected = wiFiDetail.wiFiAdditional.wiFiConnection.connected
        doReturn(seriesData).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.updateSeries(wiFiDetail, listOf(dataPoint), true)
        // Assert
        assertThat(actual).isTrue
        assertThat(seriesData.connected).isEqualTo(connected)
        assertThat(seriesData.drawBackground).isTrue
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun appendToSeriesWhenSeriesDoesNotExistsDoesNotUpdateSeries() {
        // Arrange
        val count = 10
        doReturn(null).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.appendToSeries(wiFiDetail, dataPoint, count, true)
        // Assert
        assertThat(actual).isFalse
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun appendToSeriesWhenSeriesDoesExists() {
        // Arrange
        val count = 10
        val connected = wiFiDetail.wiFiAdditional.wiFiConnection.connected
        doReturn(seriesData).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.appendToSeries(wiFiDetail, dataPoint, count, true)
        // Assert
        assertThat(actual).isTrue
        assertThat(seriesData.connected).isEqualTo(connected)
        assertThat(seriesData.drawBackground).isTrue
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun appendPointWhenSeriesDoesNotExistsDoesNotUpdateSeries() {
        // Arrange
        doReturn(null).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.appendPoint(wiFiDetail, dataPoint, 10)
        // Assert
        assertThat(actual).isFalse
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun appendPointKeepsSeriesStyle() {
        // Arrange
        val graphColor = GraphColor(1, 2)
        val existingData = SeriesData(listOf(DataPoint(0, -40)), graphColor, connected = true, drawBackground = true)
        doReturn(existingData).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.appendPoint(wiFiDetail, dataPoint, 10)
        // Assert
        assertThat(actual).isTrue
        assertThat(existingData.dataPoints).containsExactly(DataPoint(0, -40), dataPoint)
        assertThat(existingData.connected).isTrue
        assertThat(existingData.drawBackground).isTrue
        assertThat(existingData.graphColor).isSameAs(graphColor)
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun appendPointRemovesOldDataPoints() {
        // Arrange
        val existingData = SeriesData(listOf(DataPoint(0, -40), DataPoint(1, -50), DataPoint(2, -60)))
        doReturn(existingData).whenever(seriesCache)[wiFiDetail]
        // Act
        fixture.appendPoint(wiFiDetail, DataPoint(3, -70), 2)
        // Assert
        assertThat(existingData.dataPoints).containsExactly(DataPoint(1, -50), DataPoint(2, -60), DataPoint(3, -70))
        verify(seriesCache)[wiFiDetail]
    }

    @Test
    fun newSeriesReturnsTrueIfNotExists() {
        // Arrange
        doReturn(false).whenever(seriesCache).contains(wiFiDetail)
        // Act
        val actual = fixture.newSeries(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
        verify(seriesCache).contains(wiFiDetail)
    }

    @Test
    fun newSeriesReturnsFalseIfExists() {
        // Arrange
        doReturn(true).whenever(seriesCache).contains(wiFiDetail)
        // Act
        val actual = fixture.newSeries(wiFiDetail)
        // Assert
        assertThat(actual).isFalse
        verify(seriesCache).contains(wiFiDetail)
    }

    @Test
    fun reset() {
        // Arrange
        val difference: List<WiFiDetail> = listOf()
        val removed = listOf(seriesData)
        val populatedEntries = emptyList<SeriesEntry>()
        doReturn(difference).whenever(seriesCache).difference(emptySet())
        doReturn(removed).whenever(seriesCache).remove(difference)
        doReturn(populatedEntries).whenever(seriesCache).populatedEntries()
        // Act
        fixture.reset()
        // Assert
        verify(seriesCache).difference(emptySet())
        verify(seriesCache).remove(difference)
        verify(seriesCache, times(2)).populatedEntries()
        verify(chartUpdater).resetStyles()
        verify(markerInteraction).updatePointMap(populatedEntries)
    }

    @Test
    fun resetScalableReplacesScrollAndZoomState() {
        // Arrange
        val viewport = GraphViewport(rangeProvider, listOf(), scrollEnabled = true, zoomEnabled = true, scalable = true)
        val fixture = GraphWrapper(viewport, graphAxes, seriesLabel)
        val scrollStateAfterInit = fixture.scrollState()
        val zoomStateAfterInit = fixture.zoomState()
        // Act
        fixture.reset()
        // Assert
        assertThat(fixture.scrollState()).isNotSameAs(scrollStateAfterInit)
        assertThat(fixture.zoomState()).isNotSameAs(zoomStateAfterInit)
    }

    @Test
    fun resetScalableBuildsFreshStateEachInvocation() {
        // Arrange
        val viewport = GraphViewport(rangeProvider, listOf(), scrollEnabled = true, zoomEnabled = true, scalable = true)
        val fixture = GraphWrapper(viewport, graphAxes, seriesLabel)
        // Act
        fixture.reset()
        val afterFirstReset = fixture.zoomState()
        fixture.reset()
        val afterSecondReset = fixture.zoomState()
        // Assert
        assertThat(afterFirstReset).isNotSameAs(afterSecondReset)
    }

    @Test
    fun resetNonScalableKeepsScrollAndZoomState() {
        // Arrange
        val fixture = GraphWrapper(GraphViewport(rangeProvider, listOf()), graphAxes, seriesLabel)
        val scrollStateAfterInit = fixture.scrollState()
        val zoomStateAfterInit = fixture.zoomState()
        // Act
        fixture.reset()
        // Assert
        assertThat(fixture.scrollState()).isSameAs(scrollStateAfterInit)
        assertThat(fixture.zoomState()).isSameAs(zoomStateAfterInit)
    }

    @Test
    fun flushDataWithEmptySeries() {
        // Arrange
        doReturn(emptyList<SeriesEntry>()).whenever(seriesCache).populatedEntries()
        // Act
        fixture.flushData()
        // Assert
        verify(seriesCache).populatedEntries()
        verify(chartUpdater, never()).sync(any(), any())
    }

    @Test
    fun flushDataWithChangedStylesReplacesLineLayer() {
        // Arrange
        val seriesData = SeriesData(listOf(DataPoint(1, -50)), GraphColor(0xFF0000, 0x00FF00))
        val entries = listOf(SimpleEntry(wiFiDetail, seriesData))
        val populatedData = listOf(seriesData)
        doReturn(entries).whenever(seriesCache).populatedEntries()
        doReturn(lineLayer).whenever(chartUpdater).sync(populatedData, rangeProvider)
        // Act
        fixture.flushData()
        // Assert
        assertThat(fixture.lineLayer()).isSameAs(lineLayer)
        verify(seriesCache).populatedEntries()
        verify(chartUpdater).sync(populatedData, rangeProvider)
        verify(markerInteraction).updatePointMap(entries)
    }

    @Test
    fun flushDataWithUnchangedStylesKeepsLineLayer() {
        // Arrange
        val seriesData = SeriesData(listOf(DataPoint(1, -50)), GraphColor(0xFF0000, 0x00FF00))
        val entries = listOf(SimpleEntry(wiFiDetail, seriesData))
        val populatedData = listOf(seriesData)
        doReturn(entries).whenever(seriesCache).populatedEntries()
        doReturn(null).whenever(chartUpdater).sync(populatedData, rangeProvider)
        val expected = fixture.lineLayer()
        // Act
        fixture.flushData()
        // Assert
        assertThat(fixture.lineLayer()).isSameAs(expected)
        verify(seriesCache).populatedEntries()
        verify(chartUpdater).sync(populatedData, rangeProvider)
        verify(markerInteraction).updatePointMap(entries)
    }

    @Test
    fun removeSeriesWithEmptyRemovedDoesNotResetStyles() {
        // Arrange
        val newSeries: Set<WiFiDetail> = setOf()
        val difference: List<WiFiDetail> = listOf()
        val removed = emptyList<SeriesData>()
        doReturn(difference).whenever(seriesCache).difference(newSeries)
        doReturn(removed).whenever(seriesCache).remove(difference)
        // Act
        fixture.removeSeries(newSeries)
        // Assert
        verify(seriesCache).difference(newSeries)
        verify(seriesCache).remove(difference)
        verify(chartUpdater, never()).resetStyles()
        verify(markerInteraction, never()).updatePointMap(any())
    }

    @Test
    fun updateSeriesWhenDisconnectedBecomesConnected() {
        // Arrange
        val wiFiConnection = WiFiConnection(WiFiIdentifier("ssid", "bssid"), "192.0.2.1", 72)
        val connectedDetail =
            WiFiDetail(
                wiFiIdentifier = WiFiIdentifier("ssid", "bssid"),
                wiFiAdditional = WiFiAdditional(wiFiConnection = wiFiConnection),
            )
        val originalColor = GraphColor(0xFF0000, 0x00FF00)
        val existingData = SeriesData(listOf(dataPoint), originalColor, connected = false)
        doReturn(existingData).whenever(seriesCache)[connectedDetail]
        // Act
        val actual = fixture.updateSeries(connectedDetail, listOf(dataPoint), true)
        // Assert
        assertThat(actual).isTrue
        assertThat(existingData.connected).isTrue
        assertThat(existingData.graphColor).isNotEqualTo(originalColor)
        verify(seriesCache)[connectedDetail]
    }

    @Test
    fun updateSeriesWhenConnectedBecomesDisconnected() {
        // Arrange
        val disconnectedDetail =
            WiFiDetail(
                wiFiIdentifier = WiFiIdentifier("ssid", "bssid"),
            )
        val connectedColor = GraphColor(0x0000FF, 0xFF00FF)
        val existingData = SeriesData(listOf(dataPoint), connectedColor, connected = true)
        doReturn(existingData).whenever(seriesCache)[disconnectedDetail]
        // Act
        val actual = fixture.updateSeries(disconnectedDetail, listOf(dataPoint), true)
        // Assert
        assertThat(actual).isTrue
        assertThat(existingData.connected).isFalse
        assertThat(existingData.graphColor).isNotEqualTo(connectedColor)
        verify(seriesCache)[disconnectedDetail]
    }

    @Test
    fun chartStateReturnsChartParts() {
        // Act
        val actual = fixture.chartState()
        // Assert
        assertThat(actual.graphChart).isSameAs(fixture.graphChart)
        assertThat(actual.lineLayer).isSameAs(fixture.lineLayer())
        assertThat(actual.modelProducer).isSameAs(fixture.modelProducer)
        assertThat(actual.scrollState).isSameAs(fixture.scrollState())
        assertThat(actual.zoomState).isSameAs(fixture.zoomState())
    }

    @Test
    fun wiFiDetailsReturnsMarkerInteractionDetails() {
        // Arrange
        val expected = mapOf(wiFiDetail to Color.Red)
        doReturn(expected).whenever(markerInteraction).wiFiDetails()
        // Act
        val actual = fixture.wiFiDetails()
        // Assert
        assertThat(actual).isSameAs(expected)
        verify(markerInteraction).wiFiDetails()
    }

    @Test
    fun clearWiFiDetailsClearsMarkerInteractionDetails() {
        // Act
        fixture.clearWiFiDetails()
        // Assert
        verify(markerInteraction).clearWiFiDetails()
    }

    @Test
    fun destroyCancelsCoroutineScope() {
        // Act
        fixture.destroy()
        // Assert
        assertThat(fixture.coroutineScope.isActive).isFalse
    }

    @Test
    fun appendToSeriesRemovesOldDataPoints() {
        // Arrange
        val count = 2
        val existingData = SeriesData(listOf(DataPoint(0, -40), DataPoint(1, -50), DataPoint(2, -60)))
        doReturn(existingData).whenever(seriesCache)[wiFiDetail]
        // Act
        val actual = fixture.appendToSeries(wiFiDetail, DataPoint(3, -70), count, true)
        // Assert
        assertThat(actual).isTrue
        assertThat(existingData.dataPoints).hasSize(count + 1)
        verify(seriesCache)[wiFiDetail]
    }
}
