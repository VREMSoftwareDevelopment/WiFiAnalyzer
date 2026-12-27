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

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.patrykandpatrick.vico.compose.cartesian.layer.LineCartesianLayer
import com.patrykandpatrick.vico.compose.common.Fill
import com.vrem.annotation.OpenClass

private val THICKNESS_CONNECTED = 4.dp
private val THICKNESS_REGULAR = 2.dp
private const val HASH_MULTIPLIER = 31
private const val NO_BACKGROUND = -1

private data class LineStyle(
    val primaryColor: Int,
    val thickness: Dp,
    val backgroundColor: Int?,
)

private fun SeriesData.toLineStyle(): LineStyle =
    LineStyle(
        primaryColor = graphColor.primary,
        thickness = if (connected) THICKNESS_CONNECTED else THICKNESS_REGULAR,
        backgroundColor = if (drawBackground) graphColor.background else null,
    )

private fun SeriesData.styleDigest(prior: Long): Long {
    var digest = prior * HASH_MULTIPLIER + graphColor.primary
    digest = digest * HASH_MULTIPLIER + (if (drawBackground) graphColor.background else NO_BACKGROUND).toLong()
    return digest * HASH_MULTIPLIER + (if (connected) 1 else 0)
}

@OpenClass
class LineStyleTracker {
    private var lastDigest: Long = 0

    fun changed(seriesData: List<SeriesData>): Boolean {
        val digest = seriesData.fold(seriesData.size.toLong()) { prior, series -> series.styleDigest(prior) }
        return if (digest == lastDigest) {
            false
        } else {
            lastDigest = digest
            true
        }
    }

    fun reset() {
        lastDigest = 0
    }
}

@OpenClass
class LineLayerFactory {
    fun create(
        seriesData: List<SeriesData>,
        rangeProvider: CartesianLayerRangeProvider,
    ): LineCartesianLayer {
        val lineProvider = LineCartesianLayer.LineProvider.series(lines(seriesData))
        return LineCartesianLayer(
            lineProvider = lineProvider,
            rangeProvider = rangeProvider,
            drawingModelInterpolator = SnapshotLineDrawingModelInterpolator(),
        )
    }

    fun lines(seriesData: List<SeriesData>): List<LineCartesianLayer.Line> = seriesData.map { line(it.toLineStyle()) }

    private fun line(lineStyle: LineStyle): LineCartesianLayer.Line {
        val fill = LineCartesianLayer.LineFill.single(Fill(Color(lineStyle.primaryColor)))
        val stroke = LineCartesianLayer.LineStroke.Continuous(thickness = lineStyle.thickness)
        val areaFill =
            lineStyle.backgroundColor?.let {
                LineCartesianLayer.AreaFill.single(Fill(Color(it)), splitY = { MIN_Y })
            }
        return LineCartesianLayer.Line(fill = fill, stroke = stroke, areaFill = areaFill)
    }
}
