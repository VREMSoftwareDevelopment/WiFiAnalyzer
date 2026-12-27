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

import android.app.Activity
import android.content.Intent
import android.content.IntentFilter
import android.net.wifi.WifiManager
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.spy
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class ScanResultsReceiverTest {
    private val activity: Activity = mock()
    private val callback: Callback = mock()
    private val intentFilter: IntentFilter = mock()
    private val intent: Intent = mock()
    private val fixture = spy(ScanResultsReceiver(activity, callback))

    @Before
    fun setUp() {
        doReturn(intentFilter).whenever(fixture).makeIntentFilter(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION)
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(activity, callback)
    }

    @Test
    fun registerOnce() {
        // Act
        fixture.register()
        // Assert
        verify(activity).registerReceiver(fixture, intentFilter)
    }

    @Test
    fun registerMoreThanOnce() {
        // Act
        fixture.register()
        fixture.register()
        // Assert
        verify(activity).registerReceiver(fixture, intentFilter)
    }

    @Test
    fun unregisterOnce() {
        // Arrange
        fixture.register()
        // Act
        fixture.unregister()
        // Assert
        verify(activity).registerReceiver(fixture, intentFilter)
        verify(activity).unregisterReceiver(fixture)
    }

    @Test
    fun unregisterMoreThanOnce() {
        // Arrange
        fixture.register()
        // Act
        fixture.unregister()
        fixture.unregister()
        // Assert
        verify(activity).registerReceiver(fixture, intentFilter)
        verify(activity).unregisterReceiver(fixture)
    }

    @Test
    fun onReceiveWithScanResultsAction() {
        // Arrange
        doReturn(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION).whenever(intent).action
        doReturn(true).whenever(intent).getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
        // Act
        fixture.onReceive(activity, intent)
        // Assert
        verify(intent).action
        verify(intent).getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
        verify(callback).onSuccess()
    }

    @Test
    fun onReceiveWithSomeOtherAction() {
        // Arrange
        doReturn(WifiManager.ACTION_PICK_WIFI_NETWORK).whenever(intent).action
        // Act
        fixture.onReceive(activity, intent)
        // Assert
        verify(intent).action
        verify(intent, never()).getBooleanExtra(any(), any())
        verify(callback, never()).onSuccess()
    }

    @Test
    fun onReceiveWithBooleanExtraFalse() {
        // Arrange
        doReturn(WifiManager.SCAN_RESULTS_AVAILABLE_ACTION).whenever(intent).action
        doReturn(false).whenever(intent).getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
        // Act
        fixture.onReceive(activity, intent)
        // Assert
        verify(intent).action
        verify(intent).getBooleanExtra(WifiManager.EXTRA_RESULTS_UPDATED, false)
        verify(callback, never()).onSuccess()
    }
}
