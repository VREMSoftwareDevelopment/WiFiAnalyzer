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
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.settings.Settings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OpenClass
class NavigationMenuController(
    private val settings: Settings,
) {
    private val navigationMenuState = MutableStateFlow(NavigationMenu.ACCESS_POINTS)

    fun currentNavigationMenu(): NavigationMenu = navigationMenuState.value

    fun navigationMenu(): StateFlow<NavigationMenu> = navigationMenuState

    fun selectNavigationMenu(
        activity: Activity,
        navigationMenu: NavigationMenu,
    ) {
        navigationMenuState.value = navigationMenu
        saveSelectedMenu(navigationMenu)
        activity.title = activity.getString(navigationMenu.title)
    }

    fun selectedMenu(): NavigationMenu = settings.selectedMenu(NavigationMenu.entries, NavigationMenu.ACCESS_POINTS)

    fun accessPointsSelected(): Boolean = NavigationMenu.ACCESS_POINTS == currentNavigationMenu()

    private fun saveSelectedMenu(navigationMenu: NavigationMenu) {
        if (navigationMenu.mainNavigation()) {
            settings.saveSelectedMenu(navigationMenu)
        }
    }
}
