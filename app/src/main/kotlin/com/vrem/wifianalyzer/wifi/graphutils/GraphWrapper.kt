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

import android.view.animation.AccelerateDecelerateInterpolator
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.tween
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import com.patrykandpatrick.vico.compose.cartesian.AutoScrollCondition
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.VicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.VicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.common.Fill
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

data class GraphViewport(
    val rangeProvider: CartesianLayerRangeProvider,
    val placeholderDataPoints: List<DataPoint>,
    val scrollEnabled: Boolean = false,
    val initialScroll: Scroll.Absolute = Scroll.Absolute.Start,
    val autoScrollCondition: AutoScrollCondition = AutoScrollCondition.Never,
    val initialZoom: Zoom = Zoom.Content,
    val zoomEnabled: Boolean = false,
    val minZoom: Zoom = Zoom.Content,
    val maxZoom: Zoom = Zoom.max(Zoom.fixed(ZOOM_MAX), Zoom.Content),
    val scalable: Boolean = false,
)

private const val ZOOM_MAX: Float = 10f

private const val AUTO_SCROLL_DURATION_MS = 500

private fun placeholderLineLayer(rangeProvider: CartesianLayerRangeProvider): LineCartesianLayer =
    LineCartesianLayer(
        lineProvider =
            LineCartesianLayer.LineProvider.series(
                LineCartesianLayer.Line(fill = LineCartesianLayer.LineFill.single(Fill(Color.Transparent))),
            ),
        rangeProvider = rangeProvider,
        drawingModelInterpolator = SnapshotLineDrawingModelInterpolator(),
    )

@OpenClass
class GraphWrapper(
    val graphViewport: GraphViewport,
    graphAxes: GraphAxes,
    val seriesLabel: SeriesLabel,
    private val seriesCache: SeriesCache = SeriesCache(graphViewport.placeholderDataPoints),
    private val graphColors: GraphColors = GraphColors(),
    private val markerInteraction: MarkerInteraction = MarkerInteraction(seriesCache),
    private val chartUpdater: ChartUpdater = ChartUpdater(seriesLabel),
) {
    val graphChart =
        GraphChart(
            graphAxes,
            markerInteraction.marker,
            markerInteraction.markerVisibilityListener,
            markerInteraction.markerController,
            listOf(seriesLabel),
        )
    val modelProducer = CartesianChartModelProducer()
    val coroutineScope = CoroutineScope(Dispatchers.Default + SupervisorJob())
    private val snapshotChannel = Channel<List<Coordinates>>(Channel.CONFLATED)
    private val mutableLineLayer = mutableStateOf(placeholderLineLayer(graphViewport.rangeProvider))
    private val mutableScrollState = mutableStateOf(buildScrollState())
    private val mutableZoomState = mutableStateOf(buildZoomState())

    init {
        coroutineScope.launch {
            for (snapshot in snapshotChannel) {
                modelProducer.runTransaction {
                    lineModel {
                        snapshot.forEach { (x, y) ->
                            series(x = x, y = y)
                        }
                    }
                }
            }
        }
    }

    fun removeSeries(newSeries: Set<WiFiDetail>) {
        val removed = seriesCache.remove(differenceSeries(newSeries))
        if (removed.isNotEmpty()) {
            chartUpdater.resetStyles()
            markerInteraction.updatePointMap(seriesCache.populatedEntries())
        }
        removed.filterNot { it.connected }.forEach {
            graphColors.addColor(it.graphColor.primary)
        }
    }

    fun reset() {
        removeSeries(emptySet())
        flushData()
        if (graphViewport.scalable) {
            mutableScrollState.value = buildScrollState()
            mutableZoomState.value = buildZoomState()
        }
    }

    fun lineLayer(): LineCartesianLayer = mutableLineLayer.value

    fun scrollState(): VicoScrollState = mutableScrollState.value

    fun zoomState(): VicoZoomState = mutableZoomState.value

    fun chartState(): GraphChartState =
        GraphChartState(graphChart, lineLayer(), modelProducer, scrollState(), zoomState())

    fun wiFiDetails(): Map<WiFiDetail, Color> = markerInteraction.wiFiDetails()

    fun clearWiFiDetails(): Unit = markerInteraction.clearWiFiDetails()

    private fun buildScrollState(): VicoScrollState =
        VicoScrollState(
            scrollEnabled = graphViewport.scrollEnabled,
            initialScroll = graphViewport.initialScroll,
            autoScroll = graphViewport.initialScroll,
            autoScrollCondition = graphViewport.autoScrollCondition,
            autoScrollAnimationSpec =
                tween(AUTO_SCROLL_DURATION_MS, easing = Easing(AccelerateDecelerateInterpolator()::getInterpolation)),
        )

    private fun buildZoomState(): VicoZoomState =
        VicoZoomState(
            zoomEnabled = graphViewport.zoomEnabled,
            initialZoom = graphViewport.initialZoom,
            minZoom = graphViewport.minZoom,
            maxZoom = graphViewport.maxZoom,
        )

    fun differenceSeries(newSeries: Set<WiFiDetail>): List<WiFiDetail> = seriesCache.difference(newSeries)

    fun addSeries(
        wiFiDetail: WiFiDetail,
        dataPoints: List<DataPoint>,
        drawBackground: Boolean,
    ): Boolean =
        if (seriesExists(wiFiDetail)) {
            false
        } else {
            val connected = wiFiDetail.wiFiAdditional.wiFiConnection.connected
            val graphColor = if (connected) graphColors.connectedColor else graphColors.graphColor()
            val seriesData = SeriesData(dataPoints, graphColor, seriesTitle(wiFiDetail), connected, drawBackground)
            seriesCache.put(wiFiDetail, seriesData)
            true
        }

    fun updateSeries(
        wiFiDetail: WiFiDetail,
        data: List<DataPoint>,
        drawBackground: Boolean,
    ): Boolean {
        val seriesData = seriesCache[wiFiDetail] ?: return false
        seriesData.replaceAll(data)
        seriesData.title = seriesTitle(wiFiDetail)
        updateConnectionColor(seriesData, wiFiDetail.wiFiAdditional.wiFiConnection.connected)
        seriesData.drawBackground = drawBackground
        return true
    }

    fun appendToSeries(
        wiFiDetail: WiFiDetail,
        data: DataPoint,
        count: Int,
        drawBackground: Boolean,
    ): Boolean {
        val seriesData = seriesCache[wiFiDetail] ?: return false
        seriesData.append(data, count + 1)
        updateConnectionColor(seriesData, wiFiDetail.wiFiAdditional.wiFiConnection.connected)
        seriesData.drawBackground = drawBackground
        return true
    }

    fun appendPoint(
        wiFiDetail: WiFiDetail,
        data: DataPoint,
        count: Int,
    ): Boolean {
        val seriesData = seriesCache[wiFiDetail] ?: return false
        seriesData.append(data, count + 1)
        return true
    }

    fun destroy() {
        snapshotChannel.close()
        coroutineScope.cancel()
    }

    fun flushData() {
        val populatedEntries = seriesCache.populatedEntries()
        if (populatedEntries.isEmpty()) return
        val populatedData = populatedEntries.map { it.value }
        chartUpdater.sync(populatedData, graphViewport.rangeProvider)?.let { mutableLineLayer.value = it }
        markerInteraction.updatePointMap(populatedEntries)
        snapshotChannel.trySend(populatedData.toCoordinates())
    }

    fun newSeries(wiFiDetail: WiFiDetail): Boolean = !seriesExists(wiFiDetail)

    private fun updateConnectionColor(
        seriesData: SeriesData,
        connected: Boolean,
    ) {
        if (seriesData.connected == connected) return
        seriesData.graphColor =
            if (connected) {
                graphColors.addColor(seriesData.graphColor.primary)
                graphColors.connectedColor
            } else {
                graphColors.graphColor()
            }
        seriesData.connected = connected
    }

    private fun seriesExists(wiFiDetail: WiFiDetail): Boolean = seriesCache.contains(wiFiDetail)

    private fun seriesTitle(wiFiDetail: WiFiDetail): String =
        "${wiFiDetail.wiFiIdentifier.ssid} ${wiFiDetail.wiFiSignal.channelDisplay()}"
}
