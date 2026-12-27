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

import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.graphutils.GraphUiState
import com.vrem.wifianalyzer.wifi.graphutils.GraphWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class TimeGraphTest {
    private val dataManager: DataManager = mock()
    private val graphWrapper: GraphWrapper = mock()
    private val wiFiDetails: List<WiFiDetail> = listOf()
    private val newSeries: Set<WiFiDetail> = setOf()
    private val selectedUiState = GraphUiState(WiFiBand.GHZ2, wiFiDetails, -20)
    private val fixture = TimeGraph(WiFiBand.GHZ2, dataManager, graphWrapper)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(dataManager, graphWrapper)
    }

    @Test
    fun update() {
        // Arrange
        doReturn(newSeries).whenever(dataManager).addSeriesData(graphWrapper, wiFiDetails, -20)
        // Act
        fixture.update(selectedUiState)
        // Assert
        verify(dataManager).reset(graphWrapper)
        verify(dataManager).addSeriesData(graphWrapper, wiFiDetails, -20)
        verify(graphWrapper).removeSeries(newSeries)
    }

    @Test
    fun updateDoesNotResetWhenBandNotChanged() {
        // Arrange
        doReturn(newSeries).whenever(dataManager).addSeriesData(graphWrapper, wiFiDetails, -20)
        fixture.update(selectedUiState)
        // Act
        fixture.update(selectedUiState)
        // Assert
        verify(dataManager).reset(graphWrapper)
        verify(dataManager, times(2)).addSeriesData(graphWrapper, wiFiDetails, -20)
        verify(graphWrapper, times(2)).removeSeries(newSeries)
    }

    @Test
    fun updateResetsWhenBandSwitchedBack() {
        // Arrange
        doReturn(newSeries).whenever(dataManager).addSeriesData(graphWrapper, wiFiDetails, -20)
        fixture.update(selectedUiState)
        fixture.update(GraphUiState(WiFiBand.GHZ5, wiFiDetails, -20))
        // Act
        fixture.update(selectedUiState)
        // Assert
        verify(dataManager, times(2)).reset(graphWrapper)
        verify(dataManager, times(2)).addSeriesData(graphWrapper, wiFiDetails, -20)
        verify(graphWrapper, times(2)).removeSeries(newSeries)
    }

    @Test
    fun graphWrapper() {
        // Act
        val actual = fixture.graphWrapper()
        // Assert
        assertThat(actual).isSameAs(graphWrapper)
    }

    @Test
    fun destroy() {
        // Act
        fixture.destroy()
        // Assert
        verify(graphWrapper).destroy()
    }
}
