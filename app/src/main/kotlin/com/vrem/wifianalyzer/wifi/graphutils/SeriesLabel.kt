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
import androidx.compose.ui.graphics.withSave
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartRanges
import com.patrykandpatrick.vico.compose.cartesian.decoration.Decoration
import com.patrykandpatrick.vico.compose.common.Position
import com.patrykandpatrick.vico.compose.common.component.TextComponent

private val SERIES_LABEL_TEXT_SIZE = 10.sp

typealias CalculateLabelPosition = (CartesianDrawingContext, SeriesData) -> LabelPosition?
typealias ConfigureLabel = (SeriesData) -> TextComponent

data class LabelPosition(
    val x: Float,
    val y: Float,
    val horizontalPosition: Position.Horizontal = Position.Horizontal.Center,
)

private fun CartesianChartRanges.yRangeOrNull(): CartesianChartRanges.YRange? =
    try {
        getYRange(null)
    } catch (_: NoSuchElementException) {
        null
    }

fun CartesianDrawingContext.canvasY(point: DataPoint): Float? {
    val yRange = ranges.yRangeOrNull()?.takeIf { it.length != 0.0 } ?: return null
    val ratio = (point.y - yRange.minY) / yRange.length
    return layerBounds.bottom - ratio.toFloat() * layerBounds.height
}

val configureLabel: ConfigureLabel = { seriesData ->
    TextComponent(
        graphTextStyle(
            Color(seriesData.graphColor.primary),
            SERIES_LABEL_TEXT_SIZE,
            if (seriesData.connected) FontWeight.Bold else FontWeight.Normal,
        ),
    )
}

class SeriesLabel(
    val calculateLabelPosition: CalculateLabelPosition,
    private val configure: ConfigureLabel = configureLabel,
    var seriesSnapshot: List<SeriesData> = emptyList(),
) : Decoration {
    var textComponents: List<TextComponent> = emptyList()
        private set

    fun restyle(seriesData: List<SeriesData>) {
        textComponents = seriesData.map(configure)
    }

    override fun drawOverLayers(context: CartesianDrawingContext) {
        if (seriesSnapshot.isEmpty()) return
        with(context) {
            canvas.withSave {
                canvas.clipRect(layerBounds)
                seriesSnapshot.zip(textComponents).forEach { (seriesData, textComponent) ->
                    calculateLabelPosition(context, seriesData)?.let { position ->
                        textComponent.draw(
                            context,
                            seriesData.title,
                            position.x,
                            position.y,
                            position.horizontalPosition,
                            Position.Vertical.Top,
                        )
                    }
                }
            }
        }
    }
}
