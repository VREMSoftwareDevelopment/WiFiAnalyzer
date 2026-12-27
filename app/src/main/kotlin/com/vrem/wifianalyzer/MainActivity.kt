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

import android.graphics.Color
import android.os.Bundle
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.ActivityResultLauncher
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.lifecycleScope
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.navigation.AppFrame
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.OptionAction
import com.vrem.wifianalyzer.navigation.ScreenHost
import com.vrem.wifianalyzer.permission.PermissionDialog
import com.vrem.wifianalyzer.permission.PermissionRequest
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.filter.FilterDialog
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.status.Warning
import com.vrem.wifianalyzer.wifi.status.WiFiStatus
import com.vrem.wifianalyzer.wifi.status.WiFiStatusHeader
import kotlinx.coroutines.launch

private val NAVIGATION_BAR_SCRIM = Color.argb(0x80, 0x1B, 0x1B, 0x1B)

@OpenClass
class MainActivity : AppCompatActivity() {
    lateinit var mainReload: MainReload

    private val permissionLauncher: ActivityResultLauncher<String> =
        registerForActivityResult(ActivityResultContracts.RequestPermission(), ::onPermissionResult)
    val permissionRequest = PermissionRequest(permissionLauncher, ::finish)

    override fun onCreate(savedInstanceState: Bundle?) {
        val mainContext = MainContext.INSTANCE
        mainContext.initialize(this)

        val settings = mainContext.settings
        settings.themeStyle().setTheme(this)

        mainReload = MainReload(settings)

        super.onCreate(savedInstanceState)
        settings.migrateLanguage()
        installSplashScreen()
        enableEdgeToEdge(SystemBarStyle.dark(Color.TRANSPARENT), SystemBarStyle.dark(NAVIGATION_BAR_SCRIM))

        collectSettingsChanges()

        keepScreenOn(settings)

        onNavigationMenuSelected(mainContext.navigationMenuController.selectedMenu())

        setFrameContent(settings)
    }

    private fun setFrameContent(settings: Settings) {
        val black = settings.themeStyle().black
        val navigationMenu = MainContext.INSTANCE.navigationMenuController.navigationMenu()
        val optionMenuState = MainContext.INSTANCE.optionMenu.state()
        val wiFiData = MainContext.INSTANCE.scannerService.wiFiData()
        val wiFiDataPublished = MainContext.INSTANCE.scannerService.wiFiDataPublished()
        val wiFiStatus = WiFiStatus()
        val messageRequest = MainContext.INSTANCE.messageRequest
        setContent {
            WiFiAnalyzerTheme(black = black) {
                val currentNavigationMenu by navigationMenu.collectAsStateWithLifecycle()
                val currentOptionMenuState by optionMenuState.collectAsStateWithLifecycle()
                val data by wiFiData.collectAsStateWithLifecycle()
                val currentWiFiDataPublished by wiFiDataPublished.collectAsStateWithLifecycle()
                val currentMessage by messageRequest.message().collectAsStateWithLifecycle()
                AppFrame(
                    currentNavigationMenu,
                    currentOptionMenuState,
                    wiFiStatusHeader = { WiFiHeader(wiFiStatus, data, currentNavigationMenu) },
                    warning = { WiFiWarning(wiFiStatus, data, currentNavigationMenu, currentWiFiDataPublished) },
                    currentMessage,
                    ::returnToSelectedMenu,
                    ::onNavigationMenuSelected,
                    ::onOptionSelected,
                    ::onWiFiBandSelected,
                    messageRequest::dismiss,
                ) {
                    ScreenHost(currentNavigationMenu)
                }
                Dialogs()
            }
        }
    }

    @Composable
    private fun WiFiHeader(
        wiFiStatus: WiFiStatus,
        wiFiData: WiFiData,
        navigationMenu: NavigationMenu,
    ) {
        WiFiStatusHeader(
            wiFiStatus.header(wiFiData, navigationMenu.mainNavigation(), navigationMenu.wiFiBandVisible),
        )
    }

    @Composable
    private fun WiFiWarning(
        wiFiStatus: WiFiStatus,
        wiFiData: WiFiData,
        navigationMenu: NavigationMenu,
        wiFiDataPublished: Boolean,
    ) {
        Warning(
            wiFiStatus.warning(wiFiData, navigationMenu.mainNavigation(), wiFiDataPublished),
            MainContext.INSTANCE.wiFiManagerWrapper::enableWiFi,
            ::startLocationSettings,
        )
    }

    @Composable
    private fun Dialogs() {
        val filter = MainContext.INSTANCE.filter
        val filterVisible by filter.visible().collectAsStateWithLifecycle()
        val permissionDialogVisible by permissionRequest.visible().collectAsStateWithLifecycle()
        if (filterVisible) {
            FilterDialog(filter.filtersAdapter(), filter::reset, filter::close, filter::apply, filter::dismiss)
        }
        if (permissionDialogVisible) {
            PermissionDialog(permissionRequest::confirm, permissionRequest::cancel, permissionRequest::dismiss)
        }
    }

    fun onPermissionResult(granted: Boolean) {
        if (!granted) {
            finish()
        }
    }

    private fun collectSettingsChanges() {
        val settings = MainContext.INSTANCE.settings
        val changes = settings.changes()
        lifecycleScope.launch {
            changes.collect { onSettingsChanged(settings) }
        }
    }

    fun onSettingsChanged(settings: Settings) {
        if (mainReload.shouldReload(settings)) {
            MainContext.INSTANCE.scannerService.stop()
            recreate()
        } else {
            MainContext.INSTANCE.filtersAdapter.reload()
            keepScreenOn(settings)
            update()
        }
    }

    fun update() {
        MainContext.INSTANCE.scannerService.update()
        MainContext.INSTANCE.optionMenu.refresh()
    }

    fun onNavigationMenuSelected(navigationMenu: NavigationMenu) = navigationMenu.activateNavigationMenu(this)

    fun returnToSelectedMenu() = onNavigationMenuSelected(MainContext.INSTANCE.navigationMenuController.selectedMenu())

    public override fun onPause() {
        val scannerService = MainContext.INSTANCE.scannerService
        scannerService.pause()
        super.onPause()
    }

    public override fun onResume() {
        super.onResume()
        val scannerService = MainContext.INSTANCE.scannerService
        if (MainContext.INSTANCE.permissionService.permissionGranted()) {
            scannerService.resume()
        } else {
            scannerService.pause()
        }
    }

    public override fun onStop() {
        permissionRequest.dismiss()
        MainContext.INSTANCE.scannerService.stop()
        super.onStop()
    }

    public override fun onStart() {
        super.onStart()
        if (!MainContext.INSTANCE.permissionService.permissionGranted()) {
            permissionRequest.show()
        }
    }

    fun onOptionSelected(optionAction: OptionAction) = optionAction.action()

    fun onWiFiBandSelected(wiFiBand: WiFiBand) {
        MainContext.INSTANCE.settings.saveWiFiBand(wiFiBand)
        MainContext.INSTANCE.optionMenu.refresh()
    }
}
