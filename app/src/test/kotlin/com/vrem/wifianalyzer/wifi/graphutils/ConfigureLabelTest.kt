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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.sp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.common.component.TextComponent
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class ConfigureLabelTest {
    private val graphColor = GraphColor(0xFFFF0000.toInt(), 0xFF00FF00.toInt())

    @Test
    fun configureLabelBuildsRegularTextComponent() {
        // Arrange
        val seriesData = SeriesData(listOf(DataPoint(1, -50)), graphColor, "SSID")
        val expected = TextComponent(withTextStyle(FontWeight.Normal))
        // Act
        val actual = configureLabel(seriesData)
        // Assert
        assertThat(actual).usingRecursiveComparison().isEqualTo(expected)
    }

    @Test
    fun configureLabelBuildsBoldTextComponentWhenConnected() {
        // Arrange
        val seriesData = SeriesData(listOf(DataPoint(1, -50)), graphColor, "SSID", true)
        val expected = TextComponent(withTextStyle(FontWeight.Bold))
        // Act
        val actual = configureLabel(seriesData)
        // Assert
        assertThat(actual).usingRecursiveComparison().isEqualTo(expected)
    }

    private fun withTextStyle(fontWeight: FontWeight): TextStyle =
        TextStyle(
            color = Color(0xFFFF0000),
            fontSize = 10.sp,
            fontWeight = fontWeight,
            textDirection = TextDirection.ContentOrLtr,
        )
}
