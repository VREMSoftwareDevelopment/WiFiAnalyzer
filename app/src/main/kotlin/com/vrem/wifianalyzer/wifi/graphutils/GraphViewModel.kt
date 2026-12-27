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
package com.vrem.wifianalyzer.wifi.graphutils

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.predicate.makeOtherPredicate
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OpenClass
class GraphViewModel(
    private val settings: Settings = MainContext.INSTANCE.settings,
    private val scannerService: ScannerService = MainContext.INSTANCE.scannerService,
) : ViewModel() {
    val uiState: StateFlow<GraphUiState> =
        scannerService
            .wiFiData()
            .map(::uiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, GraphUiState())

    fun refresh(): Unit = scannerService.update()

    private fun uiState(wiFiData: WiFiData): GraphUiState =
        GraphUiState(
            settings.wiFiBand(),
            wiFiData.wiFiDetails(makeOtherPredicate(settings), settings.sortBy()),
            settings.graphMaximumY(),
        )
}
