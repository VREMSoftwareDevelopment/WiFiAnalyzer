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

import com.patrykandpatrick.vico.compose.common.data.ExtraStore
import com.vrem.wifianalyzer.settings.Settings
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

private const val NUM_X_TIME = 21

class TimeLayerRangeProviderTest {
    private val settings: Settings = mock()
    private val extraStore: ExtraStore = mock()
    private val fixture = TimeLayerRangeProvider(settings)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings, extraStore)
    }

    @Test
    fun getMinXBelowThresholdWithEvenMinXIsUnchanged() {
        // Arrange
        val expected = 0.0
        // Act
        val actual = fixture.getMinX(minX = expected, maxX = NUM_X_TIME.toDouble(), extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMinXBelowThresholdWithOddMinXSnapsDownToEven() {
        // Arrange
        val expected = 6.0
        // Act
        val actual = fixture.getMinX(minX = 7.0, maxX = NUM_X_TIME.toDouble(), extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMinXAboveThresholdClampsToMaxXMinusMaxScanCount() {
        // Arrange
        val expected = 50.0
        // Act
        val actual = fixture.getMinX(minX = 0.0, maxX = 250.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMinXAboveThresholdWithOddClampedValueSnapsDownToEven() {
        // Arrange
        val expected = 50.0
        // Act
        val actual = fixture.getMinX(minX = 0.0, maxX = 251.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMinXUsesClampedValueWhenMinXLessThanMaxXMinusMaxScanCount() {
        // Arrange
        val expected = 50.0
        // Act
        val actual = fixture.getMinX(minX = 10.0, maxX = 250.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMinXUsesMinXWhenGreaterThanMaxXMinusMaxScanCount() {
        // Arrange
        val expected = 60.0
        // Act
        val actual = fixture.getMinX(minX = expected, maxX = 250.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun getMaxXReturnsMaxXWhenAboveNumXTime() {
        // Act
        val actual = fixture.getMaxX(minX = 0.0, maxX = (NUM_X_TIME + 10).toDouble(), extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo((NUM_X_TIME + 10).toDouble())
    }

    @Test
    fun getMaxXReturnsMaxXWhenEqualToNumXTime() {
        // Act
        val actual = fixture.getMaxX(minX = 0.0, maxX = NUM_X_TIME.toDouble(), extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(NUM_X_TIME.toDouble())
    }

    @Test
    fun getMaxXCoercesUpToNumXTimeWhenBelow() {
        // Act
        val actual = fixture.getMaxX(minX = 0.0, maxX = (NUM_X_TIME - 5).toDouble(), extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(NUM_X_TIME.toDouble())
    }

    @Test
    fun getMinYReturnsMinYIgnoringInputs() {
        // Act
        val actual = fixture.getMinY(minY = -123.0, maxY = 45.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(-100.0)
    }

    @Test
    fun getMaxY() {
        // Arrange
        val expected = 50
        doReturn(expected).whenever(settings).graphMaximumY()
        // Act
        val actual = fixture.getMaxY(minY = -123.0, maxY = 45.0, extraStore = extraStore)
        // Assert
        assertThat(actual).isEqualTo(expected.toDouble())
        verify(settings).graphMaximumY()
    }
}
