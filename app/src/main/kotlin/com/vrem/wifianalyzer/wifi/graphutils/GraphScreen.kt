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

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.CartesianChart
import com.patrykandpatrick.vico.compose.cartesian.CartesianChartHost
import com.patrykandpatrick.vico.compose.cartesian.VicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.VicoZoomState
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModelProducer
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.data.lineModel
import com.patrykandpatrick.vico.compose.cartesian.decoration.Decoration
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarker
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarkerController
import com.patrykandpatrick.vico.compose.cartesian.marker.CartesianMarkerVisibilityListener
import com.patrykandpatrick.vico.compose.cartesian.rememberCartesianChart
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoScrollState
import com.patrykandpatrick.vico.compose.cartesian.rememberVicoZoomState
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.ThemeStyle
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.RefreshContainer
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.detail.WiFiDetailDialog
import com.vrem.wifianalyzer.wifi.detail.WiFiDetailSequence
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import kotlinx.coroutines.runBlocking

class GraphChart(
    val axes: GraphAxes,
    val marker: CartesianMarker,
    val markerVisibilityListener: CartesianMarkerVisibilityListener,
    val markerController: CartesianMarkerController,
    val decorations: List<Decoration>,
)

class GraphChartState(
    val graphChart: GraphChart,
    val lineLayer: LineCartesianLayer,
    val modelProducer: CartesianChartModelProducer,
    val scrollState: VicoScrollState,
    val zoomState: VicoZoomState,
)

@Composable
fun GraphScreen(
    chartState: GraphChartState,
    wiFiDetails: Map<WiFiDetail, Color>,
    onWiFiDetailsDismiss: () -> Unit,
    onRefresh: () -> Unit,
) {
    RefreshContainer(onRefresh, Modifier.fillMaxSize()) { FullHeightChart(chartState) }
    MarkerDetailDialog(wiFiDetails, onWiFiDetailsDismiss)
}

@Composable
fun GraphWrapper.Screen(onRefresh: () -> Unit) {
    GraphScreen(chartState(), wiFiDetails(), this::clearWiFiDetails, onRefresh)
}

@Composable
private fun FullHeightChart(chartState: GraphChartState) {
    BoxWithConstraints(Modifier.fillMaxSize()) {
        Box(Modifier.verticalScroll(rememberScrollState())) {
            ChartHost(chartState, Modifier.fillMaxWidth().height(this@BoxWithConstraints.maxHeight))
        }
    }
}

@Composable
private fun ChartHost(
    chartState: GraphChartState,
    modifier: Modifier,
) {
    key(chartState.modelProducer) {
        CartesianChartHost(
            rememberGraph(chartState.graphChart, chartState.lineLayer),
            chartState.modelProducer,
            modifier,
            chartState.scrollState,
            chartState.zoomState,
            animationSpec = null,
        )
    }
}

@Composable
private fun MarkerDetailDialog(
    wiFiDetails: Map<WiFiDetail, Color>,
    onDismiss: () -> Unit,
) {
    when (wiFiDetails.size) {
        0 -> Unit
        1 -> {
            val (wiFiDetail, titleColor) = wiFiDetails.entries.single()
            WiFiDetailDialog(wiFiDetail, onDismiss, titleColor)
        }
        else -> WiFiDetailSequence(wiFiDetails, onDismiss)
    }
}

@Composable
private fun rememberGraph(
    graphChart: GraphChart,
    lineLayer: LineCartesianLayer,
): CartesianChart {
    val axes = graphChart.axes
    val verticalTitle = stringResource(R.string.graph_axis_y)
    val horizontalTitle = stringResource(axes.horizontalTitleResource)
    val startAxis =
        VerticalAxis.rememberStart(
            line = axes.line,
            label = axes.label,
            valueFormatter = axes.yAxisFormatter,
            tick = null,
            tickLength = 0.dp,
            guideline = axes.guideline,
            itemPlacer = axes.yItemPlacer,
            titleComponent = axes.titleComponent,
            title = { verticalTitle },
        )
    val endAxis =
        VerticalAxis.rememberEnd(
            line = axes.line,
            label = null,
            tick = null,
            tickLength = 0.dp,
            guideline = null,
        )
    val bottomAxis =
        HorizontalAxis.rememberBottom(
            line = axes.line,
            label = axes.label,
            valueFormatter = axes.xAxisFormatter,
            tick = null,
            tickLength = 0.dp,
            guideline = axes.guideline,
            itemPlacer = axes.xItemPlacer,
            titleComponent = axes.titleComponent,
            title = { horizontalTitle },
        )
    return rememberCartesianChart(
        lineLayer,
        startAxis = startAxis,
        endAxis = endAxis,
        bottomAxis = bottomAxis,
        marker = graphChart.marker,
        markerVisibilityListener = graphChart.markerVisibilityListener,
        decorations = graphChart.decorations,
        getXStep = axes.getXStep,
        markerController = graphChart.markerController,
    )
}

@LightDarkPreviews
@Composable
fun GraphScreenPreview() {
    val dataPoints = listOf(DataPoint(0, MIN_Y), DataPoint(5, -50), DataPoint(10, -60), DataPoint(15, MIN_Y))
    val seriesData =
        listOf(
            SeriesData(
                dataPoints,
                GraphColor(0xFF2196F3.toInt(), 0x402196F3),
                "SSID",
                connected = true,
                drawBackground = true,
            ),
        )

    @Composable
    fun axes(): GraphAxes = GraphBuilder(ThemeStyle.DARK, R.string.graph_time_axis_x).build()

    @Composable
    fun graphChart(): GraphChart =
        GraphChart(
            axes(),
            createMarker(),
            MarkerVisibilityListenerWrapper {},
            MarkerControllerWrapper(0f) {},
            emptyList(),
        )

    fun lineLayer(): LineCartesianLayer =
        LineLayerFactory().create(seriesData, CartesianLayerRangeProvider.fixed(minY = MIN_Y.toDouble()))

    fun modelProducer(): CartesianChartModelProducer =
        CartesianChartModelProducer().also { producer ->
            runBlocking {
                producer.runTransaction {
                    lineModel {
                        series(
                            dataPoints.map { it.x },
                            dataPoints.map { it.y },
                        )
                    }
                }
            }
        }

    @Composable
    fun rememberChartState(): GraphChartState =
        GraphChartState(
            graphChart(),
            lineLayer(),
            modelProducer(),
            rememberVicoScrollState(scrollEnabled = false),
            rememberVicoZoomState(zoomEnabled = false),
        )

    WiFiAnalyzerTheme {
        GraphScreen(rememberChartState(), emptyMap(), onWiFiDetailsDismiss = {}, onRefresh = {})
    }
}
