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
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.filter.FiltersAdapter
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn

private val SCANNER_RUNNING = ScannerOption(R.drawable.ic_pause, R.string.scanner_pause)
private val SCANNER_STOPPED = ScannerOption(R.drawable.ic_play_arrow, R.string.scanner_play)

class OptionMenu(
    navigationMenuController: () -> NavigationMenuController = MainContext.INSTANCE::navigationMenuController,
    private val settings: () -> Settings = MainContext.INSTANCE::settings,
    scannerService: () -> ScannerService = MainContext.INSTANCE::scannerService,
    private val filtersAdapter: () -> FiltersAdapter = MainContext.INSTANCE::filtersAdapter,
) {
    private val refreshes =
        MutableSharedFlow<Unit>(replay = 1, onBufferOverflow = BufferOverflow.DROP_OLDEST).apply { tryEmit(Unit) }

    // Unconfined: Dispatchers.Main.immediate posts every value after the first, so a cold start shows Play.
    private val optionMenuState: StateFlow<OptionMenuState> =
        combine(
            navigationMenuController().navigationMenu(),
            scannerService().running(),
            refreshes,
        ) { navigationMenu, running, _ -> optionMenuState(navigationMenu, running) }
            .stateIn(CoroutineScope(Dispatchers.Unconfined), SharingStarted.Eagerly, OptionMenuState())

    fun state(): StateFlow<OptionMenuState> = optionMenuState

    fun refresh() {
        refreshes.tryEmit(Unit)
    }

    private fun optionMenuState(
        navigationMenu: NavigationMenu,
        running: Boolean,
    ): OptionMenuState =
        OptionMenuState(
            wiFiBand = if (navigationMenu.wiFiBandVisible) settings().wiFiBand() else null,
            scanner = if (navigationMenu.mainNavigation()) scannerOption(running) else null,
            filter = if (navigationMenu.filterVisible) FilterOption(filtersAdapter().isActive()) else null,
        )

    private fun scannerOption(running: Boolean): ScannerOption = if (running) SCANNER_RUNNING else SCANNER_STOPPED
}

data class ScannerOption(
    @get:DrawableRes @param:DrawableRes val icon: Int,
    @get:StringRes @param:StringRes val title: Int,
)

data class FilterOption(
    val active: Boolean,
)

data class OptionMenuState(
    val wiFiBand: WiFiBand? = null,
    val scanner: ScannerOption? = null,
    val filter: FilterOption? = null,
)

enum class OptionAction(
    val action: () -> Unit,
) {
    SCANNER({ MainContext.INSTANCE.scannerService.toggle() }),
    FILTER({ MainContext.INSTANCE.filter.show() }),
}
