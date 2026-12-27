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
package com.vrem.wifianalyzer

import com.vrem.wifianalyzer.settings.ThemeStyle
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.atLeastOnce
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class MainReloadTest {
    private val settings = MainContextHelper.INSTANCE.settings
    private lateinit var fixture: MainReload

    @Before
    fun setUp() {
        doReturn(ThemeStyle.DARK).whenever(settings).themeStyle()
        fixture = MainReload(settings)
    }

    @After
    fun tearDown() {
        verify(settings, atLeastOnce()).themeStyle()
        verifyNoMoreInteractions(settings)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun shouldNotReloadWithNoThemeChanges() {
        // Act
        val actual = fixture.shouldReload(settings)
        // Assert
        assertThat(actual).isFalse
        assertThat(fixture.themeStyle).isEqualTo(ThemeStyle.DARK)
    }

    @Test
    fun shouldReloadWithThemeChange() {
        // Arrange
        val expected = ThemeStyle.LIGHT
        doReturn(expected).whenever(settings).themeStyle()
        // Act
        val actual = fixture.shouldReload(settings)
        // Assert
        assertThat(actual).isTrue
        assertThat(fixture.themeStyle).isEqualTo(expected)
    }
}
