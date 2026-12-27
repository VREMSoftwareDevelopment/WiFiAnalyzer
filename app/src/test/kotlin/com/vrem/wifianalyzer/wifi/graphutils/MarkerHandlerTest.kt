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
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.LineCartesianLayerMarkerTarget
import com.patrykandpatrick.vico.compose.common.Point
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.test.StandardTestDispatcher
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

private const val THRESHOLD_PX = 50f
private const val CANVAS_X = 100f
private const val CANVAS_Y = 200f

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class MarkerHandlerTest {
    private val seriesCache: SeriesCache = mock()
    private val lineCartesianLayerMarkerTarget: LineCartesianLayerMarkerTarget = mock()
    private val lastTouch = Point(CANVAS_X, CANVAS_Y)
    private val coroutineScope = CoroutineScope(Dispatchers.Unconfined)

    private val fixture = MarkerHandler(seriesCache, coroutineScope)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(seriesCache, lineCartesianLayerMarkerTarget)
    }

    @Test
    fun wiFiDetailsIsEmptyBeforeEvent() {
        // Act
        val actual = fixture.wiFiDetails()
        // Assert
        assertThat(actual).isEmpty()
    }

    @Test
    fun eventReturnsLastTouchWhenNoLineTarget() {
        // Arrange
        val targets: List<CartesianMarker.Target> = emptyList()
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, emptyMap(), targets)
        // Assert
        assertThat(actual).isEqualTo(lastTouch)
        assertThat(fixture.wiFiDetails()).isEmpty()
    }

    @Test
    fun eventReturnsLastTouchWhenEmptyPoints() {
        // Arrange
        val points = emptyList<LineCartesianLayerMarkerTarget.Point>()
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(points).whenever(lineCartesianLayerMarkerTarget).points
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, emptyMap(), listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(lastTouch)
        assertThat(fixture.wiFiDetails()).isEmpty()
        verify(lineCartesianLayerMarkerTarget).points
    }

    @Test
    fun eventReturnsNewPointWhenPointsPresent() {
        // Arrange
        val targetPoints = withTargetPoints()
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, emptyMap(), listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(NO_TOUCH)
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
    }

    @Test
    fun eventPublishesDetailsWithSeriesColor() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val targetPoints = withTargetPoints()
        val pointMap = withPointMap(targetPoints, wiFiDetails)
        val seriesData =
            listOf(
                SeriesData(graphColor = GraphColor(0xFFFF0000.toInt(), 0x00FF00)),
                SeriesData(graphColor = GraphColor(0xFF00FF00.toInt(), 0x0000FF)),
                SeriesData(graphColor = GraphColor(0xFF0000FF.toInt(), 0xFF0000)),
            )
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        wiFiDetails.zip(seriesData).forEach { (wiFiDetail, data) -> doReturn(data).whenever(seriesCache)[wiFiDetail] }
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, pointMap, listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(NO_TOUCH)
        assertThat(fixture.wiFiDetails()).containsExactlyEntriesOf(
            mapOf(wiFiDetails[0] to Color.Red, wiFiDetails[1] to Color.Green, wiFiDetails[2] to Color.Blue),
        )
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { verify(seriesCache)[it] }
    }

    @Test
    fun eventPublishesDetailsWithUnspecifiedColorWhenNotInCache() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val targetPoints = withTargetPoints()
        val pointMap = withPointMap(targetPoints, wiFiDetails)
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { doReturn(null).whenever(seriesCache)[it] }
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, pointMap, listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(NO_TOUCH)
        assertThat(fixture.wiFiDetails()).containsExactlyEntriesOf(wiFiDetails.associateWith { Color.Unspecified })
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { verify(seriesCache)[it] }
    }

    @Test
    fun eventPublishesDetailsOnlyWhenLaunchRuns() {
        // Arrange
        val dispatcher = StandardTestDispatcher()
        val postingFixture = MarkerHandler(seriesCache, CoroutineScope(dispatcher))
        val wiFiDetails = withWiFiDetails()
        val targetPoints = withTargetPoints()
        val pointMap = withPointMap(targetPoints, wiFiDetails)
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { doReturn(null).whenever(seriesCache)[it] }
        // Act
        postingFixture.event(lastTouch, THRESHOLD_PX, pointMap, listOf(lineCartesianLayerMarkerTarget))
        val beforeLaunch = postingFixture.wiFiDetails()
        dispatcher.scheduler.runCurrent()
        // Assert
        assertThat(beforeLaunch).isEmpty()
        assertThat(postingFixture.wiFiDetails()).containsOnlyKeys(wiFiDetails)
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { verify(seriesCache)[it] }
    }

    @Test
    fun clearWiFiDetailsEmptiesPublishedDetails() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val targetPoints = withTargetPoints()
        val pointMap = withPointMap(targetPoints, wiFiDetails)
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { doReturn(null).whenever(seriesCache)[it] }
        fixture.event(lastTouch, THRESHOLD_PX, pointMap, listOf(lineCartesianLayerMarkerTarget))
        val published = fixture.wiFiDetails()
        // Act
        fixture.clearWiFiDetails()
        // Assert
        assertThat(published).containsOnlyKeys(wiFiDetails)
        assertThat(fixture.wiFiDetails()).isEmpty()
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
        wiFiDetails.forEach { verify(seriesCache)[it] }
    }

    @Test
    fun eventDoesNotPublishWhenNoMatchingDetails() {
        // Arrange
        val targetPoints = withTargetPoints()
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        // Act
        val actual = fixture.event(lastTouch, THRESHOLD_PX, emptyMap(), listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(NO_TOUCH)
        assertThat(fixture.wiFiDetails()).isEmpty()
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
    }

    @Test
    fun eventDoesNotPublishWhenTouchOutsideYThreshold() {
        // Arrange
        val touchFarInY = Point(CANVAS_X, CANVAS_Y + THRESHOLD_PX + 1f)
        val wiFiDetails = withWiFiDetails()
        val targetPoints = withTargetPoints()
        val pointMap = withPointMap(targetPoints, wiFiDetails)
        doReturn(CANVAS_X).whenever(lineCartesianLayerMarkerTarget).canvasX
        doReturn(targetPoints).whenever(lineCartesianLayerMarkerTarget).points
        // Act
        val actual = fixture.event(touchFarInY, THRESHOLD_PX, pointMap, listOf(lineCartesianLayerMarkerTarget))
        // Assert
        assertThat(actual).isEqualTo(NO_TOUCH)
        assertThat(fixture.wiFiDetails()).isEmpty()
        verify(lineCartesianLayerMarkerTarget).canvasX
        verify(lineCartesianLayerMarkerTarget).points
    }

    private fun withWiFiDetails(): List<WiFiDetail> =
        listOf(
            WiFiDetail(wiFiIdentifier = WiFiIdentifier("SSID1", "AA:BB:CC:DD:EE:01")),
            WiFiDetail(wiFiIdentifier = WiFiIdentifier("SSID2", "AA:BB:CC:DD:EE:02")),
            WiFiDetail(wiFiIdentifier = WiFiIdentifier("SSID3", "AA:BB:CC:DD:EE:03")),
        )

    private fun withTargetPoints(): List<LineCartesianLayerMarkerTarget.Point> =
        listOf(
            withTargetPoint(1, -50),
            withTargetPoint(2, -60),
            withTargetPoint(3, -70),
        )

    private fun withPointMap(
        targetPoints: List<LineCartesianLayerMarkerTarget.Point>,
        wiFiDetails: List<WiFiDetail>,
    ): Map<Long, MutableList<WiFiDetail>> =
        targetPoints.zip(wiFiDetails).associate { (targetPoint, wiFiDetail) ->
            DataPoint(targetPoint.entry.x.toInt(), targetPoint.entry.y.toInt()).key to mutableListOf(wiFiDetail)
        }

    private fun withTargetPoint(
        x: Int,
        y: Int,
    ): LineCartesianLayerMarkerTarget.Point {
        val entry = LineCartesianLayerModel.Entry(x, y)
        return LineCartesianLayerMarkerTarget.Point(entry, CANVAS_Y, Color.Unspecified)
    }
}
