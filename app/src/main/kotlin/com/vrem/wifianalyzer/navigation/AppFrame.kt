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
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.consumeWindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.material3.DrawerState
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.Scaffold
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.MessageSnackbar
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.launch

private val DRAWER_SCRIM_COLOR = Color(0x99000000)

@Composable
fun AppFrame(
    navigationMenu: NavigationMenu,
    optionMenuState: OptionMenuState,
    wiFiStatusHeader: @Composable () -> Unit,
    warning: @Composable () -> Unit,
    message: String?,
    onBack: () -> Unit,
    onSelect: (NavigationMenu) -> Unit,
    onSelectOption: (OptionAction) -> Unit,
    onSelectWiFiBand: (WiFiBand) -> Unit,
    onDismissMessage: () -> Unit,
    screen: @Composable () -> Unit,
) {
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val coroutineScope = rememberCoroutineScope()
    BackHandler(!navigationMenu.mainNavigation(), onBack)
    ModalNavigationDrawer(
        drawerContent(drawerState, navigationMenu, closeAndSelect(coroutineScope, drawerState, onSelect)),
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        scrimColor = DRAWER_SCRIM_COLOR,
    ) {
        Scaffold(
            topBar =
                topBar(
                    navigationMenu,
                    optionMenuState,
                    open(coroutineScope, drawerState),
                    onSelectOption,
                    onSelectWiFiBand,
                ),
            bottomBar = bottomBar(navigationMenu, onSelect),
            snackbarHost = snackbarHost(message, onDismissMessage),
            contentColor = MaterialTheme.colorScheme.onSurfaceVariant,
            content = frameContent(navigationMenu, wiFiStatusHeader, warning, screen),
        )
    }
}

private fun drawerContent(
    drawerState: DrawerState,
    navigationMenu: NavigationMenu,
    onSelect: (NavigationMenu) -> Unit,
): @Composable () -> Unit = { NavigationDrawer(drawerState, navigationMenu, onSelect) }

private fun topBar(
    navigationMenu: NavigationMenu,
    optionMenuState: OptionMenuState,
    onOpenDrawer: () -> Unit,
    onSelectOption: (OptionAction) -> Unit,
    onSelectWiFiBand: (WiFiBand) -> Unit,
): @Composable () -> Unit =
    {
        Column {
            StatusBarBackground()
            Toolbar(navigationMenu.title, optionMenuState, onOpenDrawer, onSelectOption, onSelectWiFiBand)
        }
    }

@Composable
private fun StatusBarBackground() {
    Spacer(
        Modifier
            .fillMaxWidth()
            .background(AppColors.statusBarBackground)
            .windowInsetsTopHeight(WindowInsets.statusBars),
    )
}

private fun bottomBar(
    navigationMenu: NavigationMenu,
    onSelect: (NavigationMenu) -> Unit,
): @Composable () -> Unit = { BottomNavigation(navigationMenu, onSelect) }

private fun snackbarHost(
    message: String?,
    onDismissMessage: () -> Unit,
): @Composable () -> Unit = { MessageSnackbar(message, onDismissMessage) }

private fun frameContent(
    navigationMenu: NavigationMenu,
    wiFiStatusHeader: @Composable () -> Unit,
    warning: @Composable () -> Unit,
    screen: @Composable () -> Unit,
): @Composable (PaddingValues) -> Unit =
    { padding ->
        val wiFiStatusVisible = navigationMenu.wiFiStatusVisible
        Column(
            Modifier
                .fillMaxSize()
                .padding(padding)
                .consumeWindowInsets(padding)
                .imePadding(),
        ) {
            if (wiFiStatusVisible) wiFiStatusHeader()
            Column(Modifier.weight(1f).padding(Spacing.large)) {
                if (wiFiStatusVisible) warning()
                Box(Modifier.fillMaxWidth(), propagateMinConstraints = true) { screen() }
            }
        }
    }

private fun open(
    coroutineScope: CoroutineScope,
    drawerState: DrawerState,
): () -> Unit = { coroutineScope.launch { drawerState.open() } }

private fun closeAndSelect(
    coroutineScope: CoroutineScope,
    drawerState: DrawerState,
    onSelect: (NavigationMenu) -> Unit,
): (NavigationMenu) -> Unit =
    { navigationMenu ->
        coroutineScope.launch { drawerState.close() }
        onSelect(navigationMenu)
    }

@LightDarkPreviews
@Composable
fun AppFramePreview() {
    val themedContext = ContextThemeWrapper(LocalContext.current, R.style.ThemeSystemNoActionBar)
    CompositionLocalProvider(LocalContext provides themedContext) {
        WiFiAnalyzerTheme {
            AppFrame(
                NavigationMenu.CHANNEL_RATING,
                OptionMenuState(),
                wiFiStatusHeader = {},
                warning = {},
                null,
                onBack = {},
                onSelect = {},
                onSelectOption = {},
                onSelectWiFiBand = {},
                onDismissMessage = {},
                screen = {},
            )
        }
    }
}
