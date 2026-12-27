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
package com.vrem.wifianalyzer.wifi.status

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class WiFiStatusTest {
    private val settings: Settings = mock()
    private val wiFiManagerWrapper = MainContextHelper.INSTANCE.wiFiManagerWrapper
    private val permissionService: PermissionService = mock()
    private val wiFiData: WiFiData = mock()
    private val fixture = WiFiStatus(settings, wiFiManagerWrapper, permissionService)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings, wiFiManagerWrapper, permissionService, wiFiData)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun headerWithConnection() {
        // Arrange
        val connection = withConnection(WiFiConnection(WiFiIdentifier("SSID", "BSSID"), "IP-ADDRESS", 11))
        withHeader(connection, ConnectionViewType.COMPACT, WiFiBand.GHZ2)
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState(connection, ConnectionViewType.COMPACT))
        verifyHeader()
    }

    @Test
    fun headerWithHideType() {
        // Arrange
        val connection = withConnection(WiFiConnection(WiFiIdentifier("SSID", "BSSID"), "IP-ADDRESS", 11))
        withHeader(connection, ConnectionViewType.HIDE, WiFiBand.GHZ2)
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState(connectionViewType = ConnectionViewType.HIDE))
        verifyHeader()
    }

    @Test
    fun headerWithNoConnection() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ2)
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState())
        verifyHeader()
    }

    @Test
    fun headerWithUnsupportedWiFiBand() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ6)
        doReturn(false).whenever(wiFiManagerWrapper).is6GHzBandSupported()
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = true)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState(unsupportedWiFiBand = WiFiBand.GHZ6))
        verifyHeader()
        verify(wiFiManagerWrapper).is6GHzBandSupported()
    }

    @Test
    fun headerWithUnsupportedWiFiBandWhenWiFiBandNotVisible() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ6)
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState())
        verifyHeader()
    }

    @Test
    fun headerWithSupportedWiFiBand() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ6)
        doReturn(true).whenever(wiFiManagerWrapper).is6GHzBandSupported()
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = false, wiFiBandVisible = true)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState())
        verifyHeader()
        verify(wiFiManagerWrapper).is6GHzBandSupported()
    }

    @Test
    fun headerWithThrottling() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ2)
        doReturn(true).whenever(wiFiManagerWrapper).isScanThrottleEnabled()
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = true, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState(throttling = true))
        verifyHeader()
        verify(wiFiManagerWrapper).isScanThrottleEnabled()
    }

    @Test
    fun headerWithThrottlingDisabled() {
        // Arrange
        withHeader(withConnection(WiFiConnection.EMPTY), ConnectionViewType.COMPLETE, WiFiBand.GHZ2)
        doReturn(false).whenever(wiFiManagerWrapper).isScanThrottleEnabled()
        // Act
        val actual = fixture.header(wiFiData, mainNavigation = true, wiFiBandVisible = false)
        // Assert
        assertThat(actual).isEqualTo(WiFiStatusHeaderUiState())
        verifyHeader()
        verify(wiFiManagerWrapper).isScanThrottleEnabled()
    }

    @Test
    fun warningWhenNotMainNavigation() {
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = false, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState())
    }

    @Test
    fun warningWithNoData() {
        // Arrange
        doReturn(listOf<WiFiDetail>()).whenever(wiFiData).wiFiDetails
        doReturn(true).whenever(permissionService).enabled()
        doReturn(true).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(true).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState(noData = true))
        verify(wiFiData).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    @Test
    fun warningHidesNoDataBeforeWiFiDataPublished() {
        // Arrange
        doReturn(true).whenever(permissionService).enabled()
        doReturn(true).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(true).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = false)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState())
        verify(wiFiData, never()).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    @Test
    fun warningWithWiFiOff() {
        // Arrange
        doReturn(listOf(WiFiDetail.EMPTY)).whenever(wiFiData).wiFiDetails
        doReturn(true).whenever(permissionService).enabled()
        doReturn(false).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(true).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState(wiFiOff = true))
        verify(wiFiData).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    @Test
    fun warningWithData() {
        // Arrange
        doReturn(listOf(WiFiDetail.EMPTY)).whenever(wiFiData).wiFiDetails
        doReturn(true).whenever(permissionService).enabled()
        doReturn(true).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(true).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState())
        verify(wiFiData).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    @Test
    fun warningWithNoLocation() {
        // Arrange
        doReturn(listOf(WiFiDetail.EMPTY)).whenever(wiFiData).wiFiDetails
        doReturn(false).whenever(permissionService).enabled()
        doReturn(true).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(true).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState(noLocation = true))
        verify(wiFiData).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    @Test
    fun warningWithLocationOff() {
        // Arrange
        doReturn(listOf(WiFiDetail.EMPTY)).whenever(wiFiData).wiFiDetails
        doReturn(false).whenever(permissionService).enabled()
        doReturn(true).whenever(wiFiManagerWrapper).wiFiEnabled()
        doReturn(false).whenever(permissionService).locationEnabled()
        // Act
        val actual = fixture.warning(wiFiData, mainNavigation = true, wiFiDataPublished = true)
        // Assert
        assertThat(actual).isEqualTo(WarningUiState(noLocation = true, locationOff = true))
        verify(wiFiData).wiFiDetails
        verify(permissionService).enabled()
        verify(wiFiManagerWrapper).wiFiEnabled()
        verify(permissionService).locationEnabled()
    }

    private fun withConnection(wiFiConnection: WiFiConnection): WiFiDetail =
        WiFiDetail(WiFiIdentifier("SSID", "BSSID"), wiFiAdditional = WiFiAdditional(wiFiConnection = wiFiConnection))

    private fun withHeader(
        connection: WiFiDetail,
        connectionViewType: ConnectionViewType,
        wiFiBand: WiFiBand,
    ) {
        doReturn(connection).whenever(wiFiData).connection()
        doReturn(connectionViewType).whenever(settings).connectionViewType()
        doReturn(wiFiBand).whenever(settings).wiFiBand()
    }

    private fun verifyHeader() {
        verify(wiFiData).connection()
        verify(settings).connectionViewType()
        verify(settings).wiFiBand()
    }
}
