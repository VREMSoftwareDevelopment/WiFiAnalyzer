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
package com.vrem.wifianalyzer.wifi.channelgraph

import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.settings.ThemeStyle
import com.vrem.wifianalyzer.wifi.band.FREQUENCY_SPREAD
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.graphutils.GraphAxes
import com.vrem.wifianalyzer.wifi.graphutils.GraphBuilder
import com.vrem.wifianalyzer.wifi.graphutils.GraphNotifier
import com.vrem.wifianalyzer.wifi.graphutils.GraphUiState
import com.vrem.wifianalyzer.wifi.graphutils.GraphViewport
import com.vrem.wifianalyzer.wifi.graphutils.GraphWrapper
import com.vrem.wifianalyzer.wifi.graphutils.LabelPosition
import com.vrem.wifianalyzer.wifi.graphutils.MIN_Y
import com.vrem.wifianalyzer.wifi.graphutils.SeriesData
import com.vrem.wifianalyzer.wifi.graphutils.SeriesLabel
import com.vrem.wifianalyzer.wifi.graphutils.canvasY
import com.vrem.wifianalyzer.wifi.graphutils.offChartPoint

private const val MIN_VISIBLE_FREQUENCY_RANGE = 80.0

class ChannelLayerRangeProvider(
    private val minXValue: Double,
    private val maxXValue: Double,
    private val settings: Settings,
) : CartesianLayerRangeProvider {
    override fun getMinX(
        minX: Double,
        maxX: Double,
        extraStore: ExtraStore,
    ) = minXValue

    override fun getMaxX(
        minX: Double,
        maxX: Double,
        extraStore: ExtraStore,
    ) = maxXValue

    override fun getMinY(
        minY: Double,
        maxY: Double,
        extraStore: ExtraStore,
    ) = MIN_Y.toDouble()

    override fun getMaxY(
        minY: Double,
        maxY: Double,
        extraStore: ExtraStore,
    ) = settings.graphMaximumY().toDouble()
}

fun calculateLabelPosition(
    context: CartesianDrawingContext,
    seriesData: SeriesData,
): LabelPosition? {
    if (seriesData.dataPoints.isEmpty() || seriesData.title.isEmpty()) return null
    val point = seriesData.dataPoints[seriesData.dataPoints.size / 2]
    if (point.y <= MIN_Y || context.ranges.xStep == 0.0) return null
    return with(context) {
        val boundsStart = if (isLtr) layerBounds.left else layerBounds.right
        val drawingStart = boundsStart + layoutDirectionMultiplier * layerDimensions.startPadding - scroll
        val canvasX =
            drawingStart +
                layoutDirectionMultiplier * layerDimensions.xSpacing *
                ((point.x - ranges.minX) / ranges.xStep).toFloat()
        canvasY(point)?.let { LabelPosition(canvasX, it) }
    }
}

fun makeGraph(
    themeStyle: ThemeStyle,
    wiFiBand: WiFiBand,
): GraphAxes =
    GraphBuilder(themeStyle, R.string.graph_channel_axis_x, FREQUENCY_SPREAD.toDouble())
        .setXAxisFormatter(channelXAxisFormatter(wiFiBand))
        .setItemPlacer(channelItemPlacer(wiFiBand))
        .build()

fun makeGraphWrapper(wiFiBand: WiFiBand): GraphWrapper {
    val mainContext = MainContext.INSTANCE
    val settings = mainContext.settings
    val themeStyle = settings.themeStyle()
    val scalable = !wiFiBand.ghz2
    val graphAxes = makeGraph(themeStyle, wiFiBand)
    val seriesLabel = SeriesLabel(::calculateLabelPosition)
    val wiFiChannels = wiFiBand.wiFiChannels.wiFiChannels()
    val minX = wiFiChannels.first().frequency
    val maxX = wiFiChannels.last().frequency
    val rangeProvider = ChannelLayerRangeProvider(minX.toDouble(), maxX.toDouble(), settings)
    val graphViewport =
        GraphViewport(
            rangeProvider = rangeProvider,
            placeholderDataPoints = listOf(offChartPoint(minX), offChartPoint(maxX)),
            scrollEnabled = scalable,
            zoomEnabled = scalable,
            maxZoom = Zoom.max(Zoom.x(MIN_VISIBLE_FREQUENCY_RANGE), Zoom.Content),
            scalable = scalable,
        )
    return GraphWrapper(graphViewport, graphAxes, seriesLabel)
}

@OpenClass
class ChannelGraph(
    private val wiFiBand: WiFiBand,
    private var dataManager: DataManager = DataManager(),
    private var graphWrapper: GraphWrapper = makeGraphWrapper(wiFiBand),
) : GraphNotifier {
    private var wasSelected = false

    override fun update(uiState: GraphUiState) {
        if (wiFiBand != uiState.wiFiBand) {
            wasSelected = false
            return
        }
        if (!wasSelected) {
            graphWrapper.reset()
        }
        wasSelected = true
        val newSeries = dataManager.newSeries(uiState.wiFiDetails)
        graphWrapper.removeSeries(newSeries)
        dataManager.addSeriesData(graphWrapper, newSeries, uiState.graphMaximumY)
    }

    override fun graphWrapper(): GraphWrapper = graphWrapper

    override fun destroy() = graphWrapper.destroy()
}
