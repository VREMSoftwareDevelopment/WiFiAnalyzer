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
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Canvas
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.CartesianDrawingContext
import com.patrykandpatrick.vico.compose.common.Position
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.Mockito.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class SeriesLabelTest {
    private val context: CartesianDrawingContext = mock()
    private val canvas: Canvas = mock()
    private val calculateLabelPosition: CalculateLabelPosition = mock()
    private val textComponents: List<TextComponent> = List(3) { mock() }
    private val layerBounds = Rect(0f, 0f, 200f, 200f)
    private val series =
        listOf(
            SeriesData(listOf(DataPoint(1, -50)), title = "SSID1"),
            SeriesData(listOf(DataPoint(2, -60)), title = "SSID2"),
            SeriesData(listOf(DataPoint(3, -70)), title = "SSID3"),
        )
    private val configureLabel: ConfigureLabel = series.zip(textComponents).toMap()::getValue

    private val fixture = SeriesLabel(calculateLabelPosition, configureLabel)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context, canvas, calculateLabelPosition, *textComponents.toTypedArray())
    }

    @Test
    fun restyleBuildsTextComponentPerSeries() {
        // Act
        fixture.restyle(series)
        // Assert
        assertThat(fixture.textComponents).isEqualTo(textComponents)
    }

    @Test
    fun drawOverLayersSkipsWhenSeriesEmpty() {
        // Act
        fixture.drawOverLayers(context)
        // Assert
        verify(context, never()).canvas
    }

    @Test
    fun drawOverLayersSkipsDrawWhenNoPosition() {
        // Arrange
        fixture.restyle(series)
        withContext()
        fixture.seriesSnapshot = series
        series.forEach { seriesData ->
            doReturn(null).whenever(calculateLabelPosition).invoke(context, seriesData)
        }
        // Act
        fixture.drawOverLayers(context)
        // Assert
        verifyContext()
        series.forEach { seriesData ->
            verify(calculateLabelPosition).invoke(context, seriesData)
        }
    }

    @Test
    fun drawOverLayers() {
        // Arrange
        val labelPosition = LabelPosition(30f, 60f, Position.Horizontal.Start)
        fixture.restyle(series)
        withContext()
        fixture.seriesSnapshot = series
        series.forEach { seriesData ->
            doReturn(labelPosition).whenever(calculateLabelPosition).invoke(context, seriesData)
        }
        // Act
        fixture.drawOverLayers(context)
        // Assert
        verifyContext()
        series.zip(textComponents).forEach { (seriesData, textComponent) ->
            verify(calculateLabelPosition).invoke(context, seriesData)
            verify(textComponent).draw(
                context,
                seriesData.title,
                labelPosition.x,
                labelPosition.y,
                Position.Horizontal.Start,
                Position.Vertical.Top,
            )
        }
    }

    private fun verifyContext() {
        verify(context, times(2)).canvas
        verify(context).layerBounds
        verify(canvas).save()
        verify(canvas).clipRect(layerBounds)
        verify(canvas).restore()
    }

    private fun withContext() {
        doReturn(canvas).whenever(context).canvas
        doReturn(layerBounds).whenever(context).layerBounds
    }
}
