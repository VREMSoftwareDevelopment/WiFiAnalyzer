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

import android.content.Context
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.LineCartesianLayerMarkerTarget
import com.patrykandpatrick.vico.compose.common.Point
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

val NO_TOUCH = Point(Float.NaN, Float.NaN)
private val TOUCH_THRESHOLD = 20.dp

class MarkerHandler(
    private val seriesCache: SeriesCache,
    private val coroutineScope: CoroutineScope = MainContext.INSTANCE.coroutineScope,
) {
    private val wiFiDetailsState = mutableStateOf(emptyMap<WiFiDetail, Color>())

    fun wiFiDetails(): Map<WiFiDetail, Color> = wiFiDetailsState.value

    fun clearWiFiDetails() {
        wiFiDetailsState.value = emptyMap()
    }

    fun event(
        lastTouch: Point,
        thresholdPx: Float,
        dataPointToDetail: Map<Long, MutableList<WiFiDetail>>,
        targets: List<CartesianMarker.Target>,
    ): Point {
        val lineTarget = targets.filterIsInstance<LineCartesianLayerMarkerTarget>().firstOrNull() ?: return lastTouch
        val points = lineTarget.points
        if (points.isEmpty()) return lastTouch
        val markerPoints = points.map { MarkerPoint(DataPoint(it.entry.x.toInt(), it.entry.y.toInt()), it.canvasY) }
        val wiFiDetails = matchDetails(markerPoints, lineTarget.canvasX, lastTouch, thresholdPx, dataPointToDetail)
        if (wiFiDetails.isNotEmpty()) {
            val titledDetails = wiFiDetails.associateWith(::titleColor)
            coroutineScope.launch {
                wiFiDetailsState.value = titledDetails
            }
        }
        return NO_TOUCH
    }

    private fun titleColor(wiFiDetail: WiFiDetail): Color =
        seriesCache[wiFiDetail]?.let { Color(it.graphColor.primary) } ?: Color.Unspecified
}

class MarkerInteraction(
    private val seriesCache: SeriesCache,
    context: Context = MainContext.INSTANCE.applicationContext,
    private val markerHandler: MarkerHandler = MarkerHandler(seriesCache),
) {
    private var lastTouch = NO_TOUCH
    private var dataPointToDetail: Map<Long, MutableList<WiFiDetail>> = emptyMap()
    private val thresholdPx = TOUCH_THRESHOLD.value * context.resources.displayMetrics.density

    val marker = createMarker()

    val markerVisibilityListener: MarkerVisibilityListenerWrapper =
        MarkerVisibilityListenerWrapper { targets ->
            lastTouch = markerHandler.event(lastTouch, thresholdPx, dataPointToDetail, targets)
        }

    val markerController: MarkerControllerWrapper =
        MarkerControllerWrapper(thresholdPx) { point -> lastTouch = point }

    fun wiFiDetails(): Map<WiFiDetail, Color> = markerHandler.wiFiDetails()

    fun clearWiFiDetails(): Unit = markerHandler.clearWiFiDetails()

    fun updatePointMap(entries: List<SeriesEntry>) {
        val pointMap = mutableMapOf<Long, MutableList<WiFiDetail>>()
        entries
            .filter { it.key != PLACEHOLDER_DETAIL }
            .forEach { entry ->
                val wiFiDetail = entry.key
                entry.value.dataPoints
                    .filter { it.y >= MIN_Y }
                    .forEach { dataPoint ->
                        pointMap.getOrPut(dataPoint.key) { mutableListOf() }.add(wiFiDetail)
                    }
            }
        dataPointToDetail = pointMap
    }
}
