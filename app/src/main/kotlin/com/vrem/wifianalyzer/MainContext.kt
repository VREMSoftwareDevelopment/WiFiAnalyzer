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
package com.vrem.wifianalyzer

import android.content.Context
import android.net.wifi.WifiManager
import android.os.Handler
import android.os.Looper
import com.vrem.wifianalyzer.navigation.NavigationMenuController
import com.vrem.wifianalyzer.navigation.OptionMenu
import com.vrem.wifianalyzer.permission.PermissionService
import com.vrem.wifianalyzer.settings.AppLocales
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.settings.makeRepository
import com.vrem.wifianalyzer.ui.MessageRequest
import com.vrem.wifianalyzer.vendor.VendorService
import com.vrem.wifianalyzer.wifi.filter.Filter
import com.vrem.wifianalyzer.wifi.filter.FiltersAdapter
import com.vrem.wifianalyzer.wifi.manager.WiFiManagerWrapper
import com.vrem.wifianalyzer.wifi.manager.WiFiSwitch
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import com.vrem.wifianalyzer.wifi.scanner.makeScannerService
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.android.asCoroutineDispatcher

enum class MainContext {
    INSTANCE,
    ;

    lateinit var settings: Settings
    lateinit var wiFiManagerWrapper: WiFiManagerWrapper
    lateinit var permissionService: PermissionService
    lateinit var scannerService: ScannerService
    lateinit var vendorService: VendorService
    lateinit var navigationMenuController: NavigationMenuController
    lateinit var filtersAdapter: FiltersAdapter
    lateinit var filter: Filter
    lateinit var coroutineScope: CoroutineScope
    lateinit var messageRequest: MessageRequest
    lateinit var optionMenu: OptionMenu
    lateinit var applicationContext: Context

    fun initialize(activity: MainActivity) {
        applicationContext = activity.applicationContext
        val repository = makeRepository(applicationContext)
        val appLocales = AppLocales(applicationContext)
        val wiFiManager = applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        val wiFiSwitch = WiFiSwitch(wiFiManager, activity)
        settings = Settings(repository, appLocales)
        vendorService = VendorService(activity.resources)
        wiFiManagerWrapper = WiFiManagerWrapper(wiFiManager, applicationContext.contentResolver, wiFiSwitch)
        permissionService = PermissionService(activity)
        // Not Dispatchers.Main: its async messages skip the frame's sync barrier, so a scan lays out mid-layout.
        coroutineScope = CoroutineScope(SupervisorJob() + Handler(Looper.getMainLooper()).asCoroutineDispatcher())
        scannerService =
            makeScannerService(
                activity,
                wiFiManagerWrapper,
                permissionService,
                coroutineScope,
                settings,
            )
        navigationMenuController = NavigationMenuController(settings)
        filtersAdapter = FiltersAdapter(settings, navigationMenuController::accessPointsSelected)
        optionMenu = OptionMenu()
        filter = Filter(filtersAdapter)
        messageRequest = MessageRequest()
    }
}
