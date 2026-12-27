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
package com.vrem.wifianalyzer.wifi.manager

import android.content.ContentResolver
import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.buildMinVersionQ
import com.vrem.util.buildMinVersionR
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.spy
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class WiFiManagerWrapperTest {
    private val contentResolver: ContentResolver = ApplicationProvider.getApplicationContext<Context>().contentResolver
    private val wifiManager: WifiManager = mock()
    private val wiFiSwitch: WiFiSwitch = mock()
    private val wifiInfo: WifiInfo = mock()
    private val fixture = spy(WiFiManagerWrapper(wifiManager, contentResolver, wiFiSwitch))

    @After
    fun tearDown() {
        verifyNoMoreInteractions(wifiManager, wiFiSwitch)
    }

    @Test
    fun wiFiEnabled() {
        // Arrange
        doReturn(true).whenever(wifiManager).isWifiEnabled
        // Act
        val actual = fixture.wiFiEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isWifiEnabled
    }

    @Test
    fun wiFiEnabledWithException() {
        // Arrange
        doThrow(RuntimeException()).whenever(wifiManager).isWifiEnabled
        // Act
        val actual = fixture.wiFiEnabled()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).isWifiEnabled
    }

    @Test
    fun enableWiFi() {
        // Arrange
        doReturn(true).whenever(wifiManager).isWifiEnabled
        // Act
        val actual = fixture.enableWiFi()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isWifiEnabled
    }

    @Test
    fun enableWiFiWhenDisabled() {
        // Arrange
        doReturn(false).whenever(wifiManager).isWifiEnabled
        doReturn(true).whenever(wiFiSwitch).on()
        // Act
        val actual = fixture.enableWiFi()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).on()
    }

    @Test
    fun enableWiFiWhenDisabledAndSwitchFails() {
        // Arrange
        doReturn(false).whenever(wifiManager).isWifiEnabled
        doReturn(false).whenever(wiFiSwitch).on()
        // Act
        val actual = fixture.enableWiFi()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).on()
    }

    @Test
    fun enableWiFiWithException() {
        // Arrange
        doReturn(false).whenever(wifiManager).isWifiEnabled
        doThrow(RuntimeException()).whenever(wiFiSwitch).on()
        // Act
        val actual = fixture.enableWiFi()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).on()
    }

    @Test
    fun disableWiFi() {
        // Arrange
        doReturn(true).whenever(wifiManager).isWifiEnabled
        doReturn(true).whenever(wiFiSwitch).off()
        // Act
        val actual = fixture.disableWiFi()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).off()
    }

    @Test
    fun disableWiFiWhenEnabledAndSwitchFails() {
        // Arrange
        doReturn(true).whenever(wifiManager).isWifiEnabled
        doReturn(false).whenever(wiFiSwitch).off()
        // Act
        val actual = fixture.disableWiFi()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).off()
    }

    @Test
    fun disableWiFiWhenDisabled() {
        // Arrange
        doReturn(false).whenever(wifiManager).isWifiEnabled
        // Act
        val actual = fixture.disableWiFi()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch, never()).off()
    }

    @Test
    fun disableWiFiWithException() {
        // Arrange
        doReturn(true).whenever(wifiManager).isWifiEnabled
        doThrow(RuntimeException()).whenever(wiFiSwitch).off()
        // Act
        val actual = fixture.disableWiFi()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).isWifiEnabled
        verify(wiFiSwitch).off()
    }

    @Test
    fun startScan() {
        // Arrange
        doReturn(true).whenever(wifiManager).startScan()
        // Act
        val actual = fixture.startScan()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).startScan()
    }

    @Test
    fun startScanWithException() {
        // Arrange
        doThrow(RuntimeException()).whenever(wifiManager).startScan()
        // Act
        val actual = fixture.startScan()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager).startScan()
    }

    @Test
    fun scanResults() {
        // Arrange
        val expected = listOf<ScanResult>()
        doReturn(expected).whenever(wifiManager).scanResults
        // Act
        val actual = fixture.scanResults()
        // Assert
        assertThat(actual).isSameAs(expected)
        verify(wifiManager).scanResults
    }

    @Test
    fun scanResultsWhenWiFiManagerReturnsNullScanResults() {
        // Arrange
        doReturn(null).whenever(wifiManager).scanResults
        // Act
        val actual = fixture.scanResults()
        // Assert
        assertThat(actual).isNotNull()
        assertThat(actual).isEmpty()
        verify(wifiManager).scanResults
    }

    @Test
    fun scanResultsWithException() {
        // Arrange
        doThrow(RuntimeException()).whenever(wifiManager).scanResults
        // Act
        val actual = fixture.scanResults()
        // Assert
        assertThat(actual).isNotNull()
        assertThat(actual).isEmpty()
        verify(wifiManager).scanResults
    }

    @Test
    fun wiFiInfo() {
        // Arrange
        doReturn(wifiInfo).whenever(wifiManager).connectionInfo
        // Act
        val actual = fixture.wiFiInfo()
        // Assert
        assertThat(actual).isSameAs(wifiInfo)
        verify(wifiManager).connectionInfo
    }

    @Test
    fun wiFiInfoWithException() {
        // Arrange
        doThrow(RuntimeException()).whenever(wifiManager).connectionInfo
        // Act
        val actual = fixture.wiFiInfo()
        // Assert
        assertThat(actual).isNull()
        verify(wifiManager).connectionInfo
    }

    @Test
    fun is5GHzBandSupported() {
        // Arrange
        doReturn(true).whenever(wifiManager).is5GHzBandSupported
        // Act
        val actual = fixture.is5GHzBandSupported()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).is5GHzBandSupported
    }

    @Test
    fun is6GHzBandSupported() {
        // Arrange
        doReturn(false).whenever(fixture).minVersionR()
        // Act
        val actual = fixture.is6GHzBandSupported()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager, never()).is6GHzBandSupported
        verify(fixture).minVersionR()
    }

    @Test
    fun is6GHzBandSupportedWithAndroidR() {
        // Arrange
        doReturn(true).whenever(fixture).minVersionR()
        doReturn(true).whenever(wifiManager).is6GHzBandSupported
        // Act
        val actual = fixture.is6GHzBandSupported()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).is6GHzBandSupported
        verify(fixture).minVersionR()
    }

    @Test
    fun isScanThrottleEnabledWithAndroidQ() {
        // Arrange
        doReturn(false).whenever(fixture).minVersionR()
        doReturn(true).whenever(fixture).minVersionQ()
        // Act
        val actual = fixture.isScanThrottleEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager, never()).isScanThrottleEnabled
        verify(fixture).minVersionR()
        verify(fixture).minVersionQ()
    }

    @Test
    fun isScanThrottleEnabledWithAndroidQWhenSwitchedOff() {
        // Arrange
        switchScanThrottle(0)
        doReturn(false).whenever(fixture).minVersionR()
        doReturn(true).whenever(fixture).minVersionQ()
        // Act
        val actual = fixture.isScanThrottleEnabled()
        // Assert
        assertThat(actual).isFalse
        verify(wifiManager, never()).isScanThrottleEnabled
        verify(fixture).minVersionR()
        verify(fixture).minVersionQ()
    }

    @Test
    fun isScanThrottleEnabledWithAndroidQWhenSwitchedOn() {
        // Arrange
        switchScanThrottle(1)
        doReturn(false).whenever(fixture).minVersionR()
        doReturn(true).whenever(fixture).minVersionQ()
        // Act
        val actual = fixture.isScanThrottleEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager, never()).isScanThrottleEnabled
        verify(fixture).minVersionR()
        verify(fixture).minVersionQ()
    }

    @Test
    fun isScanThrottleEnabledWithAndroidP() {
        // Arrange
        doReturn(false).whenever(fixture).minVersionR()
        doReturn(false).whenever(fixture).minVersionQ()
        // Act
        val actual = fixture.isScanThrottleEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager, never()).isScanThrottleEnabled
        verify(fixture).minVersionR()
        verify(fixture).minVersionQ()
    }

    @Test
    fun isScanThrottleEnabledWithAndroidR() {
        // Arrange
        doReturn(true).whenever(fixture).minVersionR()
        doReturn(true).whenever(wifiManager).isScanThrottleEnabled
        // Act
        val actual = fixture.isScanThrottleEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(wifiManager).isScanThrottleEnabled
        verify(fixture).minVersionR()
        verify(fixture, never()).minVersionQ()
    }

    @Test
    fun minVersionR() {
        // Act
        val actual = fixture.minVersionR()
        // Assert
        assertThat(actual).isEqualTo(buildMinVersionR())
    }

    @Test
    fun minVersionQ() {
        // Act
        val actual = fixture.minVersionQ()
        // Assert
        assertThat(actual).isEqualTo(buildMinVersionQ())
    }

    private fun switchScanThrottle(value: Int) {
        Settings.Global.putInt(contentResolver, "wifi_scan_throttle_enabled", value)
    }
}
