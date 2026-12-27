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

import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.manager.WiFiManagerWrapper
import com.vrem.wifianalyzer.wifi.model.WiFiData
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

@OpenClass
class Scanner(
    val wiFiManagerWrapper: WiFiManagerWrapper,
    val settings: Settings,
    val permissionService: PermissionService,
    val transformer: Transformer,
) : ScannerService {
    private val wiFiDataState = MutableStateFlow(WiFiData.EMPTY)
    private val wiFiDataPublishedState = MutableStateFlow(false)

    private var initialScan = false
    private var wiFiEnableRequested = false

    lateinit var periodicScan: PeriodicScan
    lateinit var scannerCallback: ScannerCallback
    lateinit var scanResultsReceiver: ScanResultsReceiver

    override fun update() {
        requestWiFiEnableOnce()
        if (permissionService.enabled()) {
            scanResultsReceiver.register()
            wiFiManagerWrapper.startScan()
            if (!initialScan) {
                scannerCallback.onSuccess()
                initialScan = true
            }
        }
        wiFiDataState.value = transformer.transformToWiFiData()
        wiFiDataPublishedState.value = true
    }

    override fun wiFiData(): StateFlow<WiFiData> = wiFiDataState.asStateFlow()

    override fun wiFiDataPublished(): StateFlow<Boolean> = wiFiDataPublishedState.asStateFlow()

    override fun pause() {
        periodicScan.stop()
        scanResultsReceiver.unregister()
    }

    override fun running(): StateFlow<Boolean> = periodicScan.running()

    override fun resume(): Unit = periodicScan.start()

    override fun stop() {
        periodicScan.stop()
        wiFiEnableRequested = false
        if (settings.wiFiOffOnExit()) {
            wiFiManagerWrapper.disableWiFi()
        }
        scanResultsReceiver.unregister()
    }

    override fun toggle(): Unit =
        if (periodicScan.running().value) {
            periodicScan.stop()
        } else {
            periodicScan.start()
        }

    private fun requestWiFiEnableOnce() {
        if (!wiFiEnableRequested) {
            wiFiManagerWrapper.enableWiFi()
            wiFiEnableRequested = true
        }
    }
}
