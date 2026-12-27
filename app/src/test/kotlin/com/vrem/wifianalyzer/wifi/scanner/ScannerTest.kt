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
package com.vrem.wifianalyzer.wifi.scanner

import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.manager.WiFiManagerWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiData
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class ScannerTest {
    private val settings: Settings = mock()
    private val wiFiManagerWrapper: WiFiManagerWrapper = mock()
    private val transformer: Transformer = mock()
    private val scanResultsReceiver: ScanResultsReceiver = mock()
    private val scannerCallback: ScannerCallback = mock()
    private val permissionService: PermissionService = mock()
    private val wiFiData: WiFiData = mock()
    private val periodicScan: PeriodicScan = mock()
    private val fixture = Scanner(wiFiManagerWrapper, settings, permissionService, transformer)

    @Before
    fun setUp() {
        fixture.periodicScan = periodicScan
        fixture.scanResultsReceiver = scanResultsReceiver
        fixture.scannerCallback = scannerCallback
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(
            settings,
            wiFiManagerWrapper,
            transformer,
            periodicScan,
            permissionService,
            scanResultsReceiver,
            scannerCallback,
        )
    }

    @Test
    fun stop() {
        // Arrange
        doReturn(false).whenever(settings).wiFiOffOnExit()
        // Act
        fixture.stop()
        // Assert
        verify(settings).wiFiOffOnExit()
        verify(wiFiManagerWrapper, never()).disableWiFi()
        verify(periodicScan).stop()
        verify(scanResultsReceiver).unregister()
    }

    @Test
    fun stopWithDisableWiFiOnExit() {
        // Arrange
        doReturn(true).whenever(settings).wiFiOffOnExit()
        // Act
        fixture.stop()
        // Assert
        verify(wiFiManagerWrapper).disableWiFi()
        verify(periodicScan).stop()
        verify(scanResultsReceiver).unregister()
        verify(settings).wiFiOffOnExit()
    }

    @Test
    fun pause() {
        // Act
        fixture.pause()
        // Assert
        verify(periodicScan).stop()
        verify(scanResultsReceiver).unregister()
    }

    @Test
    fun resume() {
        // Act
        fixture.resume()
        // Assert
        verify(periodicScan).start()
    }

    @Test
    fun running() {
        // Arrange
        val expected = MutableStateFlow(true)
        doReturn(expected).whenever(periodicScan).running()
        // Act
        val actual = fixture.running()
        // Assert
        assertThat(actual).isSameAs(expected)
        verify(periodicScan).running()
    }

    @Test
    fun wiFiDataPublishedIsFalseBeforeUpdate() {
        // Act
        val actual = fixture.wiFiDataPublished().value
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun update() {
        // Arrange
        doReturn(wiFiData).whenever(transformer).transformToWiFiData()
        doReturn(true).whenever(permissionService).enabled()
        // Act
        fixture.update()
        // Assert
        assertThat(fixture.wiFiData().value).isEqualTo(wiFiData)
        assertThat(fixture.wiFiDataPublished().value).isTrue
        verify(wiFiManagerWrapper).enableWiFi()
        verify(permissionService).enabled()
        verify(scanResultsReceiver).register()
        verify(wiFiManagerWrapper).startScan()
        verify(scannerCallback).onSuccess()
        verify(transformer).transformToWiFiData()
    }

    @Test
    fun updateShouldScanResultsOnce() {
        // Arrange
        val expected = 3
        doReturn(wiFiData).whenever(transformer).transformToWiFiData()
        doReturn(true).whenever(permissionService).enabled()
        // Act
        repeat(expected) {
            fixture.update()
        }
        // Assert
        verify(wiFiManagerWrapper).enableWiFi()
        verify(permissionService, times(expected)).enabled()
        verify(scanResultsReceiver, times(expected)).register()
        verify(wiFiManagerWrapper, times(expected)).startScan()
        verify(scannerCallback).onSuccess()
        verify(transformer, times(expected)).transformToWiFiData()
    }

    @Test
    fun updateShouldEnableWiFiAgainAfterStop() {
        // Arrange
        doReturn(wiFiData).whenever(transformer).transformToWiFiData()
        doReturn(false).whenever(permissionService).enabled()
        doReturn(false).whenever(settings).wiFiOffOnExit()
        fixture.update()
        fixture.stop()
        // Act
        fixture.update()
        // Assert
        verify(wiFiManagerWrapper, times(2)).enableWiFi()
        verify(permissionService, times(2)).enabled()
        verify(transformer, times(2)).transformToWiFiData()
        verify(settings).wiFiOffOnExit()
        verify(periodicScan).stop()
        verify(scanResultsReceiver).unregister()
    }

    @Test
    fun updateWithRequirementPermissionDisabled() {
        // Arrange
        doReturn(wiFiData).whenever(transformer).transformToWiFiData()
        doReturn(false).whenever(permissionService).enabled()
        // Act
        fixture.update()
        // Assert
        assertThat(fixture.wiFiDataPublished().value).isTrue
        verify(wiFiManagerWrapper).enableWiFi()
        verify(permissionService).enabled()
        verify(scanResultsReceiver, never()).register()
        verify(wiFiManagerWrapper, never()).startScan()
        verify(scannerCallback, never()).onSuccess()
        verify(transformer).transformToWiFiData()
    }

    @Test
    fun toggleWhenRunning() {
        // Arrange
        fixture.periodicScan = periodicScan
        doReturn(MutableStateFlow(true)).whenever(periodicScan).running()
        // Act
        fixture.toggle()
        // Assert
        verify(periodicScan).running()
        verify(periodicScan).stop()
    }

    @Test
    fun toggleWhenNotRunning() {
        // Arrange
        fixture.periodicScan = periodicScan
        doReturn(MutableStateFlow(false)).whenever(periodicScan).running()
        // Act
        fixture.toggle()
        // Assert
        verify(periodicScan).running()
        verify(periodicScan).start()
    }
}
