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

import android.app.Activity
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.Settings
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class NavigationMenuControllerTest {
    private val title = "title"
    private val settings: Settings = mock()
    private val activity: Activity = mock()
    private val fixture = NavigationMenuController(settings)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings, activity)
    }

    @Test
    fun selectNavigationMenuUpdatesMenuAndTitle() {
        // Arrange
        val navigationMenu = NavigationMenu.VENDORS
        doReturn(title).whenever(activity).getString(navigationMenu.title)
        // Act
        fixture.selectNavigationMenu(activity, navigationMenu)
        // Assert
        assertThat(fixture.navigationMenu().value).isEqualTo(navigationMenu)
        verify(activity).getString(navigationMenu.title)
        verify(activity).title = title
    }

    @Test
    fun getCurrentNavigationMenu() {
        // Act
        val actual = fixture.currentNavigationMenu()
        // Assert
        assertThat(actual).isEqualTo(NavigationMenu.ACCESS_POINTS)
    }

    @Test
    fun selectNavigationMenuSavesMenuInMainNavigation() {
        // Arrange
        val expected = NavigationMenu.CHANNEL_GRAPH
        doReturn(title).whenever(activity).getString(R.string.action_channel_graph)
        // Act
        fixture.selectNavigationMenu(activity, expected)
        // Assert
        assertThat(fixture.currentNavigationMenu()).isEqualTo(expected)
        verify(settings).saveSelectedMenu(expected)
        verify(activity).getString(R.string.action_channel_graph)
        verify(activity).title = title
    }

    @Test
    fun selectNavigationMenuDoesNotSaveMenuOutsideMainNavigation() {
        // Arrange
        doReturn(title).whenever(activity).getString(R.string.action_about)
        // Act
        fixture.selectNavigationMenu(activity, NavigationMenu.ABOUT)
        // Assert
        assertThat(fixture.currentNavigationMenu()).isEqualTo(NavigationMenu.ABOUT)
        verify(activity).getString(R.string.action_about)
        verify(activity).title = title
    }

    @Test
    fun selectedMenuReadsSettingsWithAccessPointsAsDefault() {
        // Arrange
        doReturn(NavigationMenu.CHANNEL_GRAPH)
            .whenever(settings)
            .selectedMenu(NavigationMenu.entries, NavigationMenu.ACCESS_POINTS)
        // Act
        val actual = fixture.selectedMenu()
        // Assert
        assertThat(actual).isEqualTo(NavigationMenu.CHANNEL_GRAPH)
        verify(settings).selectedMenu(NavigationMenu.entries, NavigationMenu.ACCESS_POINTS)
    }

    @Test
    fun accessPointsSelectedWhenAccessPointsIsCurrent() {
        // Act
        val actual = fixture.accessPointsSelected()
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun accessPointsSelectedIsFalseWhenAnotherMenuIsCurrent() {
        // Arrange
        doReturn(title).whenever(activity).getString(R.string.action_vendors)
        fixture.selectNavigationMenu(activity, NavigationMenu.VENDORS)
        // Act
        val actual = fixture.accessPointsSelected()
        // Assert
        assertThat(actual).isFalse
        verify(activity).getString(R.string.action_vendors)
        verify(activity).title = title
    }
}
