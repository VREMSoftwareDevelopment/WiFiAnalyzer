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

import com.vrem.wifianalyzer.wifi.band.WiFiBand
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class GraphAdapterTest {
    private val graphNotifierGhz2: GraphNotifier = mock()
    private val graphNotifierGhz5: GraphNotifier = mock()
    private val graphWrapper: GraphWrapper = mock()
    private val uiState = GraphUiState()
    private val fixture = GraphAdapter(mapOf(WiFiBand.GHZ2 to graphNotifierGhz2, WiFiBand.GHZ5 to graphNotifierGhz5))

    @After
    fun tearDown() {
        verifyNoMoreInteractions(graphNotifierGhz2, graphNotifierGhz5, graphWrapper)
    }

    @Test
    fun update() {
        // Act
        fixture.update(uiState)
        // Assert
        verify(graphNotifierGhz2).update(uiState)
        verify(graphNotifierGhz5).update(uiState)
    }

    @Test
    fun destroy() {
        // Act
        fixture.destroy()
        // Assert
        verify(graphNotifierGhz2).destroy()
        verify(graphNotifierGhz5).destroy()
    }

    @Test
    fun graphWrapper() {
        // Arrange
        doReturn(graphWrapper).whenever(graphNotifierGhz5).graphWrapper()
        // Act
        val actual = fixture.graphWrapper(WiFiBand.GHZ5)
        // Assert
        assertThat(actual).isSameAs(graphWrapper)
        verify(graphNotifierGhz5).graphWrapper()
    }
}
