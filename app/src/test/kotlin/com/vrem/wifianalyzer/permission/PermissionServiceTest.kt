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
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class PermissionServiceTest {
    private val context: Context = mock()
    private val locationPermission: LocationPermission = mock()
    private val applicationPermission: ApplicationPermission = mock()
    private val fixture = PermissionService(context, locationPermission, applicationPermission)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context, applicationPermission, locationPermission)
    }

    @Test
    fun enabled() {
        // Arrange
        doReturn(true).whenever(locationPermission).enabled()
        doReturn(true).whenever(applicationPermission).granted()
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isTrue
        verify(locationPermission).enabled()
        verify(applicationPermission).granted()
    }

    @Test
    fun enabledWhenLocationPermissionIsNotEnabled() {
        // Arrange
        doReturn(false).whenever(locationPermission).enabled()
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isFalse
        verify(locationPermission).enabled()
    }

    @Test
    fun enabledWhenApplicationPermissionAreNotGranted() {
        // Arrange
        doReturn(true).whenever(locationPermission).enabled()
        doReturn(false).whenever(applicationPermission).granted()
        // Act
        val actual = fixture.enabled()
        // Assert
        assertThat(actual).isFalse
        verify(locationPermission).enabled()
        verify(applicationPermission).granted()
    }

    @Test
    fun systemEnabled() {
        // Arrange
        doReturn(true).whenever(locationPermission).enabled()
        // Act
        val actual = fixture.locationEnabled()
        // Assert
        assertThat(actual).isTrue
        verify(locationPermission).enabled()
    }

    @Test
    fun permissionGranted() {
        // Arrange
        doReturn(true).whenever(applicationPermission).granted()
        // Act
        val actual = fixture.permissionGranted()
        // Assert
        assertThat(actual).isTrue
        verify(applicationPermission).granted()
    }
}
