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
package com.vrem.wifianalyzer.wifi.status

import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.manager.WiFiManagerWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

class WiFiStatus(
    private val settings: Settings = MainContext.INSTANCE.settings,
    private val wiFiManagerWrapper: WiFiManagerWrapper = MainContext.INSTANCE.wiFiManagerWrapper,
    private val permissionService: PermissionService = MainContext.INSTANCE.permissionService,
) {
    fun header(
        wiFiData: WiFiData,
        mainNavigation: Boolean,
        wiFiBandVisible: Boolean,
    ): WiFiStatusHeaderUiState {
        val connectionViewType = settings.connectionViewType()
        val wiFiBand = settings.wiFiBand()
        return WiFiStatusHeaderUiState(
            connection(wiFiData.connection(), connectionViewType),
            connectionViewType,
            if (wiFiBandVisible && !wiFiBand.available()) wiFiBand else null,
            mainNavigation && wiFiManagerWrapper.isScanThrottleEnabled(),
        )
    }

    fun warning(
        wiFiData: WiFiData,
        mainNavigation: Boolean,
        wiFiDataPublished: Boolean,
    ): WarningUiState =
        WarningUiState(
            noData = mainNavigation && wiFiDataPublished && wiFiData.wiFiDetails.isEmpty(),
            noLocation = mainNavigation && !permissionService.enabled(),
            wiFiOff = mainNavigation && !wiFiManagerWrapper.wiFiEnabled(),
            locationOff = mainNavigation && !permissionService.locationEnabled(),
        )

    private fun connection(
        connection: WiFiDetail,
        connectionViewType: ConnectionViewType,
    ): WiFiDetail? =
        if (connectionViewType.hide || !connection.wiFiAdditional.wiFiConnection.connected) {
            null
        } else {
            connection
        }
}
