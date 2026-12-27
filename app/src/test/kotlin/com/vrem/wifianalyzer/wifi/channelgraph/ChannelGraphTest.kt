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
package com.vrem.wifianalyzer.wifi.channelgraph

import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.graphutils.GraphUiState
import com.vrem.wifianalyzer.wifi.graphutils.GraphWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class ChannelGraphTest {
    private val graphWrapper: GraphWrapper = mock()
    private val dataManager: DataManager = mock()
    private val fixture = ChannelGraph(WiFiBand.GHZ2, dataManager, graphWrapper)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(graphWrapper, dataManager)
    }

    @Test
    fun update() {
        // Arrange
        val newSeries: Set<WiFiDetail> = setOf()
        val wiFiDetails: List<WiFiDetail> = listOf()
        doReturn(newSeries).whenever(dataManager).newSeries(wiFiDetails)
        // Act
        fixture.update(GraphUiState(WiFiBand.GHZ2, wiFiDetails, -20))
        // Assert
        verify(graphWrapper).reset()
        verify(dataManager).newSeries(wiFiDetails)
        inOrder(graphWrapper, dataManager) {
            verify(graphWrapper).removeSeries(newSeries)
            verify(dataManager).addSeriesData(graphWrapper, newSeries, -20)
        }
    }

    @Test
    fun updateResetsWhenBandSwitchedBack() {
        // Arrange
        val newSeries: Set<WiFiDetail> = setOf()
        val wiFiDetails: List<WiFiDetail> = listOf()
        val selectedUiState = GraphUiState(WiFiBand.GHZ2, wiFiDetails, -20)
        doReturn(newSeries).whenever(dataManager).newSeries(wiFiDetails)
        fixture.update(selectedUiState)
        fixture.update(GraphUiState(WiFiBand.GHZ5, wiFiDetails, -20))
        // Act
        fixture.update(selectedUiState)
        // Assert
        verify(graphWrapper, times(2)).reset()
        verify(dataManager, times(2)).newSeries(wiFiDetails)
        verify(dataManager, times(2)).addSeriesData(graphWrapper, newSeries, -20)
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
