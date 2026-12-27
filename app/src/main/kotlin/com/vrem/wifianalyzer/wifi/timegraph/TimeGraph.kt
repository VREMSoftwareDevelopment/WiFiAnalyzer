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

import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.cartesian.AutoScrollCondition
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.Scroll
import com.patrykandpatrick.vico.compose.cartesian.Zoom
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.common.Position
import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.settings.ThemeStyle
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

private const val NUM_X_TIME = 21
private const val X_LABEL_SPACING = 2
private val LABEL_INSET = 2.sp

class TimeLayerRangeProvider(
    private val settings: Settings,
) : CartesianLayerRangeProvider {
    override fun getMinX(
        minX: Double,
        maxX: Double,
        extraStore: ExtraStore,
    ): Double {
        val clamped = minX.coerceAtLeast(maxX - MAX_SCAN_COUNT)
        return clamped - (clamped % X_LABEL_SPACING)
    }

    override fun getMaxX(
        minX: Double,
        maxX: Double,
        extraStore: ExtraStore,
    ) = maxX.coerceAtLeast(NUM_X_TIME.toDouble())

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
    val point = seriesData.dataPoints.last()
    if (point.y <= MIN_Y) return null
    return with(context) {
        val inset = with(density) { LABEL_INSET.toPx() }
        val canvasX = if (isLtr) layerBounds.right - inset else layerBounds.left + inset
        canvasY(point)?.let { LabelPosition(canvasX, it, Position.Horizontal.Start) }
    }
}

fun hasNewScan(
    oldModel: CartesianChartModel?,
    newModel: CartesianChartModel,
): Boolean = oldModel != null && newModel.maxX() > oldModel.maxX()

private fun CartesianChartModel.maxX(): Double = models.first().maxX

fun makeGraph(themeStyle: ThemeStyle): GraphAxes =
    GraphBuilder(themeStyle, R.string.graph_time_axis_x)
        .setItemPlacer(HorizontalAxis.ItemPlacer.aligned(spacing = { X_LABEL_SPACING }, shiftExtremeLines = false))
        .build()

fun makeGraphWrapper(): GraphWrapper {
    val mainContext = MainContext.INSTANCE
    val settings = mainContext.settings
    val themeStyle = settings.themeStyle()
    val graphAxes = makeGraph(themeStyle)
    val seriesLabel = SeriesLabel(::calculateLabelPosition)
    val graphViewport =
        GraphViewport(
            rangeProvider = TimeLayerRangeProvider(settings),
            placeholderDataPoints = listOf(offChartPoint(0)),
            scrollEnabled = true,
            initialScroll = Scroll.Absolute.End,
            autoScrollCondition = AutoScrollCondition(::hasNewScan),
            initialZoom = Zoom.x(NUM_X_TIME.toDouble()),
        )
    return GraphWrapper(graphViewport, graphAxes, seriesLabel)
}

@OpenClass
class TimeGraph(
    private val wiFiBand: WiFiBand,
    private val dataManager: DataManager = DataManager(),
    private val graphWrapper: GraphWrapper = makeGraphWrapper(),
) : GraphNotifier {
    private var wasSelected = false

    override fun update(uiState: GraphUiState) {
        if (wiFiBand != uiState.wiFiBand) {
            wasSelected = false
            return
        }
        if (!wasSelected) {
            dataManager.reset(graphWrapper)
        }
        wasSelected = true
        val newSeries = dataManager.addSeriesData(graphWrapper, uiState.wiFiDetails, uiState.graphMaximumY)
        graphWrapper.removeSeries(newSeries)
    }

    override fun graphWrapper(): GraphWrapper = graphWrapper

    override fun destroy() = graphWrapper.destroy()
}
