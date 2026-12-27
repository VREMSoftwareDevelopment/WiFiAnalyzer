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
package com.vrem.wifianalyzer.navigation

import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.filter.FiltersAdapter
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class OptionMenuTest {
    private val navigationMenuController: NavigationMenuController = mock()
    private val settings: Settings = mock()
    private val scannerService: ScannerService = mock()
    private val filtersAdapter: FiltersAdapter = mock()
    private val navigationMenuState = MutableStateFlow(NavigationMenu.VENDORS)
    private val runningState = MutableStateFlow(false)
    private lateinit var fixture: OptionMenu

    @Before
    fun setUp() {
        doReturn(navigationMenuState).whenever(navigationMenuController).navigationMenu()
        doReturn(runningState).whenever(scannerService).running()
        fixture =
            OptionMenu(
                navigationMenuController = { navigationMenuController },
                settings = { settings },
                scannerService = { scannerService },
                filtersAdapter = { filtersAdapter },
            )
    }

    @After
    fun tearDown() {
        verify(navigationMenuController).navigationMenu()
        verify(scannerService).running()
        verifyNoMoreInteractions(navigationMenuController, settings, scannerService, filtersAdapter)
    }

    @Test
    fun state() {
        // Act
        val actual = fixture.state().value
        // Assert
        assertThat(actual).isEqualTo(OptionMenuState())
    }

    @Test
    fun stateWithAllOptionsVisible() {
        // Arrange
        val expected =
            OptionMenuState(
                WiFiBand.GHZ5,
                ScannerOption(R.drawable.ic_pause, R.string.scanner_pause),
                FilterOption(true),
            )
        runningState.value = true
        doReturn(WiFiBand.GHZ5).whenever(settings).wiFiBand()
        doReturn(true).whenever(filtersAdapter).isActive()
        // Act
        navigationMenuState.value = NavigationMenu.CHANNEL_GRAPH
        // Assert
        assertThat(fixture.state().value).isEqualTo(expected)
        verify(settings).wiFiBand()
        verify(filtersAdapter).isActive()
    }

    @Test
    fun stateWithScannerAndFilterVisible() {
        // Arrange
        val expected =
            OptionMenuState(
                scanner = ScannerOption(R.drawable.ic_play_arrow, R.string.scanner_play),
                filter = FilterOption(false),
            )
        doReturn(false).whenever(filtersAdapter).isActive()
        // Act
        navigationMenuState.value = NavigationMenu.ACCESS_POINTS
        // Assert
        assertThat(fixture.state().value).isEqualTo(expected)
        verify(filtersAdapter).isActive()
    }

    @Test
    fun stateWithWiFiBandAndScannerVisible() {
        // Arrange
        val expected =
            OptionMenuState(
                wiFiBand = WiFiBand.GHZ6,
                scanner = ScannerOption(R.drawable.ic_pause, R.string.scanner_pause),
            )
        runningState.value = true
        doReturn(WiFiBand.GHZ6).whenever(settings).wiFiBand()
        // Act
        navigationMenuState.value = NavigationMenu.CHANNEL_RATING
        // Assert
        assertThat(fixture.state().value).isEqualTo(expected)
        verify(settings).wiFiBand()
    }

    @Test
    fun stateWithNoOptionsVisible() {
        // Arrange
        doReturn(false).whenever(filtersAdapter).isActive()
        navigationMenuState.value = NavigationMenu.ACCESS_POINTS
        // Act
        navigationMenuState.value = NavigationMenu.ABOUT
        // Assert
        assertThat(fixture.state().value).isEqualTo(OptionMenuState())
        verify(filtersAdapter).isActive()
    }

    @Test
    fun stateUpdatesOnRunning() {
        // Arrange
        val expected =
            OptionMenuState(
                scanner = ScannerOption(R.drawable.ic_pause, R.string.scanner_pause),
                filter = FilterOption(false),
            )
        doReturn(false).whenever(filtersAdapter).isActive()
        navigationMenuState.value = NavigationMenu.ACCESS_POINTS
        // Act
        runningState.value = true
        // Assert
        assertThat(fixture.state().value).isEqualTo(expected)
        verify(filtersAdapter, times(2)).isActive()
    }

    @Test
    fun stateUpdatesOnRefresh() {
        // Arrange
        val expected =
            OptionMenuState(
                wiFiBand = WiFiBand.GHZ5,
                scanner = ScannerOption(R.drawable.ic_play_arrow, R.string.scanner_play),
            )
        doReturn(WiFiBand.GHZ2, WiFiBand.GHZ5).whenever(settings).wiFiBand()
        navigationMenuState.value = NavigationMenu.CHANNEL_RATING
        // Act
        fixture.refresh()
        // Assert
        assertThat(fixture.state().value).isEqualTo(expected)
        verify(settings, times(2)).wiFiBand()
    }
}
