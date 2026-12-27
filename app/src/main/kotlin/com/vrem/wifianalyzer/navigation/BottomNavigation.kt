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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarDefaults
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

private val NAVIGATION_BAR_HEIGHT = 56.dp

@Composable
fun BottomNavigation(
    navigationMenu: NavigationMenu,
    onSelect: (NavigationMenu) -> Unit,
) {
    if (!navigationMenu.mainNavigation()) return
    val containerColor = AppColors.bottomNavigationBackground
    NavigationBar(
        Modifier
            .background(containerColor)
            .windowInsetsPadding(NavigationBarDefaults.windowInsets)
            .height(NAVIGATION_BAR_HEIGHT),
        containerColor,
        windowInsets = WindowInsets(0.dp),
    ) {
        MAIN_NAVIGATION.forEach { BottomNavigationItem(it, it == navigationMenu, onSelect) }
    }
}

@Composable
private fun RowScope.BottomNavigationItem(
    navigationMenu: NavigationMenu,
    selected: Boolean,
    onSelect: (NavigationMenu) -> Unit,
) {
    NavigationBarItem(
        selected,
        select(onSelect, navigationMenu),
        icon(navigationMenu.icon),
        label = label(navigationMenu.title, selected),
        colors =
            NavigationBarItemDefaults.colors(
                selectedIconColor = AppColors.selected,
                selectedTextColor = AppColors.selected,
                indicatorColor = Color.Transparent,
                unselectedIconColor = AppColors.regular,
                unselectedTextColor = AppColors.regular,
            ),
    )
}

private fun select(
    onSelect: (NavigationMenu) -> Unit,
    navigationMenu: NavigationMenu,
): () -> Unit = { onSelect(navigationMenu) }

private fun icon(
    @DrawableRes icon: Int,
): @Composable () -> Unit = { Icon(painterResource(icon), null) }

private fun label(
    @StringRes title: Int,
    selected: Boolean,
): @Composable () -> Unit =
    {
        Text(
            stringResource(title),
            fontWeight = if (selected) FontWeight.Bold else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

@LightDarkPreviews
@Composable
fun BottomNavigationPreview() {
    WiFiAnalyzerTheme {
        BottomNavigation(NavigationMenu.CHANNEL_RATING, onSelect = {})
    }
}
