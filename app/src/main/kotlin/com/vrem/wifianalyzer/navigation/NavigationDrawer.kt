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

import android.view.ContextThemeWrapper
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.DrawerDefaults
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.focusProperties
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

private val DRAWER_MARGIN_MIN = 64.dp
private val DRAWER_WIDTH_MAX = 280.dp
private val DIVIDER_PADDING_VERTICAL = 8.dp
private val HEADER_HEIGHT = 110.dp
private val ITEM_HEIGHT = 48.dp
private val ITEM_LABEL_PADDING_START = 20.dp

@Composable
fun NavigationDrawer(
    drawerState: DrawerState,
    navigationMenu: NavigationMenu,
    onSelect: (NavigationMenu) -> Unit,
) {
    ModalDrawerSheet(
        drawerState,
        Modifier.width(drawerWidth()),
        RectangleShape,
        MaterialTheme.colorScheme.surface,
        MaterialTheme.colorScheme.onSurfaceVariant,
        windowInsets = DrawerDefaults.windowInsets.only(WindowInsetsSides.Horizontal + WindowInsetsSides.Bottom),
    ) {
        Column(Modifier.verticalScroll(rememberScrollState())) {
            NavigationDrawerHeader()
            NAVIGATION_GROUPS.forEachIndexed { index, group ->
                if (index > 0) HorizontalDivider(Modifier.padding(vertical = DIVIDER_PADDING_VERTICAL))
                group.forEach { NavigationDrawerRow(it, it == navigationMenu, drawerState.isOpen, onSelect) }
            }
        }
    }
}

@Composable
private fun drawerWidth(): Dp =
    minOf(DRAWER_WIDTH_MAX, LocalWindowInfo.current.containerDpSize.width - DRAWER_MARGIN_MIN)

@Composable
private fun NavigationDrawerHeader() {
    Row(
        Modifier
            .fillMaxWidth()
            .height(HEADER_HEIGHT)
            .background(AppColors.background)
            .padding(Spacing.large),
        verticalAlignment = Alignment.Bottom,
    ) {
        Image(painterResource(R.drawable.ic_app), null)
        Text(
            stringResource(R.string.app_full_name),
            Modifier.padding(horizontal = Spacing.large),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun NavigationDrawerRow(
    navigationMenu: NavigationMenu,
    selected: Boolean,
    open: Boolean,
    onSelect: (NavigationMenu) -> Unit,
) {
    NavigationDrawerItem(
        label(navigationMenu.title, selected),
        selected,
        select(onSelect, navigationMenu),
        Modifier
            .height(ITEM_HEIGHT)
            .focusProperties { canFocus = open },
        icon(navigationMenu.icon),
        shape = RectangleShape,
        colors =
            NavigationDrawerItemDefaults.colors(
                selectedContainerColor = AppColors.drawerSelectedBackground,
                unselectedContainerColor = Color.Transparent,
                selectedIconColor = AppColors.selected,
                unselectedIconColor = AppColors.regular,
                selectedTextColor = AppColors.selected,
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
            Modifier.padding(start = ITEM_LABEL_PADDING_START),
            fontWeight = if (selected) FontWeight.Bold else null,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

@LightDarkPreviews
@Composable
fun NavigationDrawerPreview() {
    val themedContext = ContextThemeWrapper(LocalContext.current, R.style.ThemeSystemNoActionBar)
    CompositionLocalProvider(LocalContext provides themedContext) {
        WiFiAnalyzerTheme {
            NavigationDrawer(rememberDrawerState(DrawerValue.Open), NavigationMenu.CHANNEL_RATING, onSelect = {})
        }
    }
}
