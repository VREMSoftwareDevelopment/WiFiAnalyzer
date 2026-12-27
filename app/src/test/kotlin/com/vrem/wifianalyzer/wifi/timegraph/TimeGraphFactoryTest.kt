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

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.settings.ThemeStyle
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class TimeGraphFactoryTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity

    @Test
    fun makeGraphTitlesTheHorizontalAxis() {
        // Act
        val actual = makeGraph(ThemeStyle.DARK)
        // Assert
        assertThat(actual.horizontalTitleResource).isEqualTo(R.string.graph_time_axis_x)
    }

    @Test
    fun makeGraphWrapperShouldNotBeNull() {
        // Act
        val actual = makeGraphWrapper()
        // Assert
        assertThat(actual).isNotNull()
    }

    @Test
    fun makeGraphWrapperScrollsToANewScanWhenTheScanWindowIsFull() {
        // Arrange
        val oldModel = withModel(0, 200)
        val newModel = withModel(1, 201)
        // Act
        val actual = makeGraphWrapper().graphViewport.autoScrollCondition.shouldScroll(oldModel, newModel)
        // Assert
        assertThat(actual).isTrue
    }

    private fun withModel(
        minX: Int,
        maxX: Int,
    ): CartesianChartModel =
        CartesianChartModel(LineCartesianLayerModel.build { series(x = listOf(minX, maxX), y = listOf(-110, -110)) })
}
