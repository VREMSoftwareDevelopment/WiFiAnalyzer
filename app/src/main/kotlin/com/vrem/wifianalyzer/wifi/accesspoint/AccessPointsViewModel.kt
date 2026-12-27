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
package com.vrem.wifianalyzer.wifi.accesspoint

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.model.GroupBy
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.predicate.makeAccessPointsPredicate
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

@OpenClass
class AccessPointsViewModel(
    private val settings: Settings = MainContext.INSTANCE.settings,
    private val scannerService: ScannerService = MainContext.INSTANCE.scannerService,
) : ViewModel() {
    private val expandedState = MutableStateFlow(emptySet<String>())
    private var groupBy = GroupBy.NONE

    val uiState: StateFlow<AccessPointsUiState> =
        combine(scannerService.wiFiData(), expandedState) { wiFiData, _ -> uiState(wiFiData) }
            .stateIn(viewModelScope, SharingStarted.Eagerly, AccessPointsUiState())

    fun refresh(): Unit = scannerService.update()

    fun onGroupExpanded(wiFiDetail: WiFiDetail) {
        group(wiFiDetail)?.let { group -> expandedState.update { it + group } }
    }

    fun onGroupCollapsed(wiFiDetail: WiFiDetail) {
        group(wiFiDetail)?.let { group -> expandedState.update { it - group } }
    }

    private fun group(wiFiDetail: WiFiDetail): String? = wiFiDetail.takeIf { it.hasChildren }?.let(groupBy.group)

    private fun uiState(wiFiData: WiFiData): AccessPointsUiState {
        updateGroupBy()
        val predicate = makeAccessPointsPredicate(settings)
        val expanded = expandedState.value
        val accessPoints =
            wiFiData
                .wiFiDetails(predicate, settings.sortBy(), groupBy)
                .map { accessPointItem(it, expanded) }
        return AccessPointsUiState(accessPoints, settings.accessPointView())
    }

    private fun accessPointItem(
        wiFiDetail: WiFiDetail,
        expanded: Set<String>,
    ): AccessPointItem {
        val key = groupBy.group(wiFiDetail)
        return AccessPointItem(wiFiDetail, key in expanded, key)
    }

    private fun updateGroupBy() {
        val currentGroupBy = settings.groupBy()
        if (currentGroupBy != groupBy) {
            expandedState.value = emptySet()
            groupBy = currentGroupBy
        }
    }
}
