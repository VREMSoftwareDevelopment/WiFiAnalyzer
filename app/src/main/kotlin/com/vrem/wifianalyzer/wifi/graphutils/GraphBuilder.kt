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

import androidx.annotation.StringRes
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.axis.VerticalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.common.Fill
import com.patrykandpatrick.vico.compose.common.component.LineComponent
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import com.vrem.wifianalyzer.settings.ThemeStyle

private const val Y_AXIS_STEP = 10.0
private val AXIS_LABEL_TEXT_SIZE = 10.sp
private val AXIS_LINE_THICKNESS = 1.dp
private val AXIS_TITLE_TEXT_SIZE = 11.sp
private val GUIDELINE_THICKNESS = 0.5.dp

class GraphAxes(
    val line: LineComponent,
    val label: TextComponent,
    val titleComponent: TextComponent,
    val guideline: LineComponent,
    val yAxisFormatter: CartesianValueFormatter,
    val yItemPlacer: VerticalAxis.ItemPlacer,
    val xAxisFormatter: CartesianValueFormatter,
    val xItemPlacer: HorizontalAxis.ItemPlacer,
    @get:StringRes @param:StringRes val horizontalTitleResource: Int,
    val getXStep: (CartesianChartModel, Double, Double) -> Double,
)

fun graphTextStyle(
    color: Color,
    fontSize: TextUnit,
    fontWeight: FontWeight? = null,
): TextStyle =
    TextStyle(
        color = color,
        fontSize = fontSize,
        fontWeight = fontWeight,
        textDirection = TextDirection.ContentOrLtr,
    )

class GraphBuilder(
    private val themeStyle: ThemeStyle,
    @param:StringRes private val horizontalTitleResource: Int,
    private val xStep: Double = 1.0,
) {
    private var xAxisFormatter = CartesianValueFormatter.decimal()
    private var yAxisFormatter: CartesianValueFormatter = signalYAxisFormatter
    private var itemPlacer = HorizontalAxis.ItemPlacer.aligned(shiftExtremeLines = false)

    fun setXAxisFormatter(formatter: CartesianValueFormatter): GraphBuilder {
        this.xAxisFormatter = formatter
        return this
    }

    fun setItemPlacer(itemPlacer: HorizontalAxis.ItemPlacer): GraphBuilder {
        this.itemPlacer = itemPlacer
        return this
    }

    fun build(): GraphAxes {
        val textColor = Color(themeStyle.colorGraphText)
        return GraphAxes(
            line = LineComponent(Fill(Color.Gray), thickness = AXIS_LINE_THICKNESS),
            label = TextComponent(graphTextStyle(textColor, AXIS_LABEL_TEXT_SIZE)),
            titleComponent = TextComponent(graphTextStyle(textColor, AXIS_TITLE_TEXT_SIZE)),
            guideline = LineComponent(Fill(Color.Gray), thickness = GUIDELINE_THICKNESS),
            yAxisFormatter = yAxisFormatter,
            yItemPlacer = VerticalAxis.ItemPlacer.step({ Y_AXIS_STEP }),
            xAxisFormatter = xAxisFormatter,
            xItemPlacer = itemPlacer,
            horizontalTitleResource = horizontalTitleResource,
            getXStep = { _, _, _ -> xStep },
        )
    }
}
