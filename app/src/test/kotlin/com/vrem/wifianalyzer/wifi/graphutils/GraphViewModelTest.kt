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

import com.vrem.wifianalyzer.MainDispatcherRule
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.model.Predicate
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.SortBy
import com.vrem.wifianalyzer.wifi.model.Strength
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class GraphViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings: Settings = mock()
    private val scannerService: ScannerService = mock()
    private val wiFiData: WiFiData = mock()
    private val otherWiFiData: WiFiData = mock()
    private val wiFiDataState = MutableStateFlow(wiFiData)
    private val wiFiDetail = WiFiDetail(WiFiIdentifier("SSID1", "BSSID1"))
    private lateinit var fixture: GraphViewModel

    @Before
    fun setUp() {
        doReturn(wiFiDataState).whenever(scannerService).wiFiData()
        doReturn(setOf<String>()).whenever(settings).findSSIDs()
        doReturn(Strength.entries.toSet()).whenever(settings).findStrengths()
        doReturn(Security.entries.toSet()).whenever(settings).findSecurities()
        withSettings(WiFiBand.GHZ2, SortBy.SSID, -20)
        withWiFiDetails(wiFiData, SortBy.SSID, wiFiDetail)
        fixture = GraphViewModel(settings, scannerService)
    }

    @After
    fun tearDown() {
        verify(scannerService).wiFiData()
        verifyNoMoreInteractions(settings, scannerService, wiFiData, otherWiFiData)
    }

    @Test
    fun uiState() {
        // Act
        val actual = fixture.uiState.value
        // Assert
        assertThat(
            actual,
        ).usingRecursiveComparison().isEqualTo(GraphUiState(WiFiBand.GHZ2, listOf(wiFiDetail), -20))
        verifyWiFiDetails(wiFiData, SortBy.SSID)
        verifySettings(1)
    }

    @Test
    fun uiStateUpdatesOnWiFiData() {
        // Arrange
        val otherWiFiDetail = WiFiDetail(WiFiIdentifier("SSID2", "BSSID2"))
        withSettings(WiFiBand.GHZ5, SortBy.STRENGTH, -20)
        withWiFiDetails(otherWiFiData, SortBy.STRENGTH, otherWiFiDetail)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value)
            .usingRecursiveComparison()
            .isEqualTo(GraphUiState(WiFiBand.GHZ5, listOf(otherWiFiDetail), -20))
        verifyWiFiDetails(wiFiData, SortBy.SSID)
        verifyWiFiDetails(otherWiFiData, SortBy.STRENGTH)
        verifySettings(2)
    }

    @Test
    fun uiStateUpdatesOnSignalChange() {
        // Arrange
        val strongerWiFiDetail = WiFiDetail(wiFiDetail.wiFiIdentifier, wiFiSignal = WiFiSignal(level = -40))
        withWiFiDetails(otherWiFiData, SortBy.SSID, strongerWiFiDetail)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value)
            .usingRecursiveComparison()
            .isEqualTo(GraphUiState(WiFiBand.GHZ2, listOf(strongerWiFiDetail), -20))
        verifyWiFiDetails(wiFiData, SortBy.SSID)
        verifyWiFiDetails(otherWiFiData, SortBy.SSID)
        verifySettings(2)
    }

    @Test
    fun refresh() {
        // Act
        fixture.refresh()
        // Assert
        verify(scannerService).update()
        verifyWiFiDetails(wiFiData, SortBy.SSID)
        verifySettings(1)
    }

    private fun withSettings(
        wiFiBand: WiFiBand,
        sortBy: SortBy,
        graphMaximumY: Int,
    ) {
        doReturn(wiFiBand).whenever(settings).wiFiBand()
        doReturn(sortBy).whenever(settings).sortBy()
        doReturn(graphMaximumY).whenever(settings).graphMaximumY()
    }

    private fun withWiFiDetails(
        wiFiData: WiFiData,
        sortBy: SortBy,
        wiFiDetail: WiFiDetail,
    ) {
        doReturn(listOf(wiFiDetail)).whenever(wiFiData).wiFiDetails(any<Predicate>(), eq(sortBy))
    }

    private fun verifyWiFiDetails(
        wiFiData: WiFiData,
        sortBy: SortBy,
    ) {
        verify(wiFiData).wiFiDetails(any<Predicate>(), eq(sortBy))
    }

    private fun verifySettings(count: Int) {
        verify(settings, times(count * 2)).wiFiBand()
        verify(settings, times(count)).findSSIDs()
        verify(settings, times(count)).findStrengths()
        verify(settings, times(count)).findSecurities()
        verify(settings, times(count)).sortBy()
        verify(settings, times(count)).graphMaximumY()
    }
}
