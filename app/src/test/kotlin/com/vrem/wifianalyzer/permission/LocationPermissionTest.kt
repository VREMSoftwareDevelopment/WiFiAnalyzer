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
package com.vrem.wifianalyzer.permission

import android.content.Context
import android.location.LocationManager
import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class LocationPermissionTest {
    private val context: Context = mock()
    private val locationManager: LocationManager = mock()
    private val fixture = LocationPermission(context)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context, locationManager)
    }

    @Test
    fun enabledWhenGPSProviderIsEnabled() {
        // Arrange
        doReturn(locationManager).whenever(context).getSystemService(LocationManager::class.java)
        doReturn(false).whenever(locationManager).isLocationEnabled
        doReturn(false).whenever(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        doReturn(true).whenever(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isTrue
        verify(context).getSystemService(LocationManager::class.java)
        verify(locationManager).isLocationEnabled
        verify(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        verify(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    @Test
    fun enabledWhenLocationEnabled() {
        // Arrange
        doReturn(locationManager).whenever(context).getSystemService(LocationManager::class.java)
        doReturn(true).whenever(locationManager).isLocationEnabled
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isTrue
        verify(context).getSystemService(LocationManager::class.java)
        verify(locationManager).isLocationEnabled
    }

    @Test
    fun enabledWhenNetworkProviderEnabled() {
        // Arrange
        doReturn(locationManager).whenever(context).getSystemService(LocationManager::class.java)
        doReturn(false).whenever(locationManager).isLocationEnabled
        doReturn(true).whenever(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isTrue
        verify(context).getSystemService(LocationManager::class.java)
        verify(locationManager).isLocationEnabled
        verify(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
    }

    @Test
    fun enabledWhenAllProvidersAreDisabled() {
        // Arrange
        doReturn(locationManager).whenever(context).getSystemService(LocationManager::class.java)
        doReturn(false).whenever(locationManager).isLocationEnabled
        doReturn(false).whenever(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        doReturn(false).whenever(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isFalse
        verify(context).getSystemService(LocationManager::class.java)
        verify(locationManager).isLocationEnabled
        verify(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        verify(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    @Test
    fun enabledWhenAllProvidersThrowException() {
        // Arrange
        doReturn(locationManager).whenever(context).getSystemService(LocationManager::class.java)
        doThrow(RuntimeException()).whenever(locationManager).isLocationEnabled
        doThrow(RuntimeException()).whenever(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        doThrow(RuntimeException()).whenever(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isFalse
        verify(context).getSystemService(LocationManager::class.java)
        verify(locationManager).isLocationEnabled
        verify(locationManager).isProviderEnabled(LocationManager.NETWORK_PROVIDER)
        verify(locationManager).isProviderEnabled(LocationManager.GPS_PROVIDER)
    }

    @Test
    fun enabledWhenException() {
        // Arrange
        doThrow(RuntimeException()).whenever(context).getSystemService(LocationManager::class.java)
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isFalse
        verify(context).getSystemService(LocationManager::class.java)
    }
}
