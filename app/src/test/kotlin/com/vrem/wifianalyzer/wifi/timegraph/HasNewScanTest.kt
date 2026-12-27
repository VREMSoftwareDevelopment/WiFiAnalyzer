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

import com.patrykandpatrick.vico.compose.cartesian.data.CartesianChartModel
import com.patrykandpatrick.vico.compose.cartesian.data.LineCartesianLayerModel
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class HasNewScanTest {
    @Test
    fun noOldModelReturnsFalse() {
        // Arrange
        val newModel = withModel(0, 1)
        // Act
        val actual = hasNewScan(null, newModel)
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun newerScanReturnsTrue() {
        // Arrange
        val oldModel = withModel(0, 1)
        val newModel = withModel(0, 2)
        // Act
        val actual = hasNewScan(oldModel, newModel)
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun newerScanWithFullScanWindowReturnsTrue() {
        // Arrange
        val oldModel = withModel(0, 200)
        val newModel = withModel(1, 201)
        // Act
        val actual = hasNewScan(oldModel, newModel)
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun sameScanReturnsFalse() {
        // Arrange
        val oldModel = withModel(0, 2)
        val newModel = withModel(1, 2)
        // Act
        val actual = hasNewScan(oldModel, newModel)
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun newerScanInAnySeriesReturnsTrue() {
        // Arrange
        val oldModel = withModel(0, 2)
        val newModel =
            CartesianChartModel(
                LineCartesianLayerModel.build {
                    series(x = listOf(0, 2), y = listOf(-110, -110))
                    series(x = listOf(0, 3), y = listOf(-40, -40))
                },
            )
        // Act
        val actual = hasNewScan(oldModel, newModel)
        // Assert
        assertThat(actual).isTrue
    }

    private fun withModel(
        minX: Int,
        maxX: Int,
    ): CartesianChartModel =
        CartesianChartModel(LineCartesianLayerModel.build { series(x = listOf(minX, maxX), y = listOf(-110, -110)) })
}
