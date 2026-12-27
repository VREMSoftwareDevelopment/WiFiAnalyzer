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
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.axis.HorizontalAxis
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianValueFormatter
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.ThemeStyle
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class GraphBuilderTest {
    private val model: CartesianChartModel = mock()

    @Test
    fun buildCreatesGraphAxes() {
        // Arrange
        val fixture = GraphBuilder(ThemeStyle.DARK, R.string.graph_time_axis_x)
        // Act
        val actual = fixture.build()
        // Assert
        assertThat(actual.yAxisFormatter).isSameAs(signalYAxisFormatter)
        assertThat(actual.horizontalTitleResource).isEqualTo(R.string.graph_time_axis_x)
        assertThat(actual.getXStep(model, 0.0, 0.0)).isEqualTo(1.0)
        assertThat(actual.label).usingRecursiveComparison().isEqualTo(TextComponent(withTextStyle(10)))
        assertThat(actual.titleComponent).usingRecursiveComparison().isEqualTo(TextComponent(withTextStyle(11)))
    }

    @Test
    fun buildWithXStep() {
        // Arrange
        val fixture = GraphBuilder(ThemeStyle.DARK, R.string.graph_time_axis_x, 5.0)
        // Act
        val actual = fixture.build()
        // Assert
        assertThat(actual.getXStep(model, 0.0, 0.0)).isEqualTo(5.0)
    }

    @Test
    fun buildWithCustomFormatters() {
        // Arrange
        val xFormatter = CartesianValueFormatter { _, value, _ -> value.toInt().toString() }
        val itemPlacer = HorizontalAxis.ItemPlacer.aligned(spacing = { 2 })
        val fixture =
            GraphBuilder(ThemeStyle.DARK, R.string.graph_channel_axis_x)
                .setXAxisFormatter(xFormatter)
                .setItemPlacer(itemPlacer)
        // Act
        val actual = fixture.build()
        // Assert
        assertThat(actual.xAxisFormatter).isSameAs(xFormatter)
        assertThat(actual.xItemPlacer).isSameAs(itemPlacer)
        assertThat(actual.horizontalTitleResource).isEqualTo(R.string.graph_channel_axis_x)
    }

    private fun withTextStyle(fontSize: Int): TextStyle =
        TextStyle(
            color = Color(0xFFFFFFFF),
            fontSize = fontSize.sp,
            textDirection = TextDirection.ContentOrLtr,
        )
}
