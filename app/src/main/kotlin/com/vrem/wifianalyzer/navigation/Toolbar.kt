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
import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand

private val TOOLBAR_HEIGHT = 56.dp
private val TOOLBAR_CONTENT_COLOR = Color.White
private val TITLE_PADDING_START = 16.dp
private val TITLE_TEXT_SIZE = 20.sp
private val WIFI_BAND_BUTTON_MIN_WIDTH = 48.dp
private val WIFI_BAND_LINE_HEIGHT = 16.sp
private val WIFI_BAND_MENU_TEXT_SIZE = 16.sp

@Composable
fun Toolbar(
    @StringRes title: Int,
    optionMenuState: OptionMenuState,
    onOpenDrawer: () -> Unit,
    onSelect: (OptionAction) -> Unit,
    onSelectWiFiBand: (WiFiBand) -> Unit,
) {
    TopAppBar(
        toolbarTitle(title),
        navigationIcon = navigationIcon(onOpenDrawer),
        actions = actions(optionMenuState, onSelect, onSelectWiFiBand),
        expandedHeight = TOOLBAR_HEIGHT,
        windowInsets = TopAppBarDefaults.windowInsets.only(WindowInsetsSides.Horizontal),
        colors =
            TopAppBarDefaults.topAppBarColors(
                containerColor = AppColors.toolbarBackground,
                navigationIconContentColor = TOOLBAR_CONTENT_COLOR,
                titleContentColor = TOOLBAR_CONTENT_COLOR,
                actionIconContentColor = AppColors.regular,
            ),
    )
}

private fun toolbarTitle(
    @StringRes title: Int,
): @Composable () -> Unit =
    {
        Text(
            stringResource(title),
            Modifier.padding(start = TITLE_PADDING_START).semantics { heading() },
            fontSize = TITLE_TEXT_SIZE,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }

private fun navigationIcon(onOpenDrawer: () -> Unit): @Composable () -> Unit =
    {
        IconButton(onOpenDrawer) {
            Icon(painterResource(R.drawable.ic_menu), stringResource(R.string.navigation_drawer_open))
        }
    }

private fun actions(
    optionMenuState: OptionMenuState,
    onSelect: (OptionAction) -> Unit,
    onSelectWiFiBand: (WiFiBand) -> Unit,
): @Composable RowScope.() -> Unit =
    {
        optionMenuState.wiFiBand?.let { WiFiBandAction(it, onSelectWiFiBand) }
        optionMenuState.filter?.let { FilterAction(it, onSelect) }
        optionMenuState.scanner?.let { ScannerAction(it, onSelect) }
    }

@Composable
private fun WiFiBandAction(
    wiFiBand: WiFiBand,
    onSelectWiFiBand: (WiFiBand) -> Unit,
) {
    val expanded = remember { mutableStateOf(false) }
    Box {
        TextButton(
            expand(expanded),
            Modifier.widthIn(min = WIFI_BAND_BUTTON_MIN_WIDTH),
            colors = ButtonDefaults.textButtonColors(contentColor = AppColors.selected),
        ) {
            Text(
                twoLineWiFiBandText(stringResource(wiFiBand.textResource)),
                textAlign = TextAlign.Center,
                lineHeight = WIFI_BAND_LINE_HEIGHT,
            )
        }
        DropdownMenu(
            expanded.value,
            collapse(expanded),
            containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        ) {
            WiFiBand.entries.forEach { band ->
                DropdownMenuItem(wiFiBandText(band), collapseAndSelect(expanded, onSelectWiFiBand, band))
            }
        }
    }
}

@Composable
private fun FilterAction(
    filter: FilterOption,
    onSelect: (OptionAction) -> Unit,
) {
    IconButton(select(onSelect, OptionAction.FILTER)) {
        Icon(
            painterResource(R.drawable.ic_filter_list),
            stringResource(R.string.filter_title),
            tint = if (filter.active) AppColors.selected else AppColors.regular,
        )
    }
}

@Composable
private fun ScannerAction(
    scanner: ScannerOption,
    onSelect: (OptionAction) -> Unit,
) {
    IconButton(select(onSelect, OptionAction.SCANNER)) {
        Icon(painterResource(scanner.icon), stringResource(scanner.title))
    }
}

private fun twoLineWiFiBandText(text: String): String = text.replace(' ', '\n')

private fun wiFiBandText(wiFiBand: WiFiBand): @Composable () -> Unit =
    {
        Text(
            stringResource(wiFiBand.textResource),
            fontSize = WIFI_BAND_MENU_TEXT_SIZE,
            fontWeight = FontWeight.Normal,
        )
    }

private fun expand(expanded: MutableState<Boolean>): () -> Unit = { expanded.value = true }

private fun collapse(expanded: MutableState<Boolean>): () -> Unit = { expanded.value = false }

private fun collapseAndSelect(
    expanded: MutableState<Boolean>,
    onSelectWiFiBand: (WiFiBand) -> Unit,
    wiFiBand: WiFiBand,
): () -> Unit =
    {
        expanded.value = false
        onSelectWiFiBand(wiFiBand)
    }

private fun select(
    onSelect: (OptionAction) -> Unit,
    optionAction: OptionAction,
): () -> Unit = { onSelect(optionAction) }

@LightDarkPreviews
@Composable
fun ToolbarPreview() {
    val themedContext = ContextThemeWrapper(LocalContext.current, R.style.ThemeSystemNoActionBar)
    CompositionLocalProvider(LocalContext provides themedContext) {
        WiFiAnalyzerTheme {
            Toolbar(
                R.string.action_channel_rating,
                OptionMenuState(
                    WiFiBand.GHZ2,
                    ScannerOption(R.drawable.ic_pause, R.string.scanner_pause),
                    FilterOption(true),
                ),
                onOpenDrawer = {},
                onSelect = {},
                onSelectWiFiBand = {},
            )
        }
    }
}
