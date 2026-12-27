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
package com.vrem.wifianalyzer.wifi.scanner

import android.app.Activity
import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.manager.WiFiManagerWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiData
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.StateFlow

interface ScannerService {
    fun update()

    fun wiFiData(): StateFlow<WiFiData>

    fun wiFiDataPublished(): StateFlow<Boolean>

    fun pause()

    fun running(): StateFlow<Boolean>

    fun resume()

    fun stop()

    fun toggle()
}

fun makeScannerService(
    activity: Activity,
    wiFiManagerWrapper: WiFiManagerWrapper,
    permissionService: PermissionService,
    coroutineScope: CoroutineScope,
    settings: Settings,
): ScannerService {
    val cache = Cache(settings)
    val transformer = Transformer(cache)
    val scanner = Scanner(wiFiManagerWrapper, settings, permissionService, transformer)
    scanner.periodicScan = PeriodicScan(scanner, coroutineScope, settings)
    scanner.scannerCallback = ScannerCallback(wiFiManagerWrapper, cache)
    scanner.scanResultsReceiver = ScanResultsReceiver(activity, scanner.scannerCallback)
    return scanner
}
