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

import android.Manifest
import android.content.Context
import android.graphics.Color
import android.location.LocationManager
import android.net.wifi.WifiManager
import android.os.Build
import android.os.Looper
import android.provider.Settings.ACTION_LOCATION_SOURCE_SETTINGS
import android.provider.Settings.Panel
import android.view.WindowManager
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.OptionAction
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.filter.Filter
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.Robolectric
import org.robolectric.Shadows
import org.robolectric.annotation.Config

private const val BAND_6_GHZ = "6\nGHz"
private const val CHANNEL_RATING = "Channel Rating"
private const val MESSAGE = "Message"
private const val OK = "OK"
private const val OPEN_NAVIGATION_DRAWER = "Open navigation drawer"
private const val SCANNING = "Scanning …"
private const val VENDORS = "Vendors"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class MainActivityTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private val controller =
        Robolectric
            .buildActivity(MainActivity::class.java)
            .create()
            .resume()
    private val fixture = controller.get()

    @After
    fun tearDown() {
        controller.destroy()
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun mainActivity() {
        // Act
        val actual = MainContext.INSTANCE.scannerService.running()
        // Assert
        assertThat(actual.value).isFalse
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.UPSIDE_DOWN_CAKE])
    @Suppress("DEPRECATION")
    fun systemBarsEdgeToEdgeBelowApi35() {
        // Act
        val actual = fixture.window
        // Assert
        assertThat(actual.statusBarColor).isEqualTo(Color.TRANSPARENT)
        assertThat(actual.navigationBarColor).isEqualTo(Color.argb(0x80, 0x1B, 0x1B, 0x1B))
    }

    @Test
    fun wiFiStatusShowsWarning() {
        // Act
        controller.visible()
        // Assert
        composeTestRule.onNodeWithText(SCANNING).assertIsDisplayed()
    }

    @Test
    @Suppress("DEPRECATION")
    fun wiFiStatusHidesWarningInFirstFrame() {
        // Arrange
        val wifiManager = fixture.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        wifiManager.isWifiEnabled = true
        val locationManager = fixture.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(locationManager).setLocationEnabled(true)
        Shadows.shadowOf(fixture.application).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        composeTestRule.mainClock.autoAdvance = false
        // Act
        controller.visible()
        // Assert
        composeTestRule.onNodeWithText(SCANNING).assertDoesNotExist()
    }

    @Test
    @Suppress("DEPRECATION")
    fun wiFiStatusShowsNoDataAfterEmptyWiFiDataPublished() {
        // Arrange
        val wifiManager = fixture.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        wifiManager.isWifiEnabled = true
        val locationManager = fixture.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(locationManager).setLocationEnabled(true)
        Shadows.shadowOf(fixture.application).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        // Act
        controller.visible()
        // Assert
        composeTestRule.onNodeWithText("No Data").assertIsDisplayed()
    }

    @Test
    @Suppress("DEPRECATION")
    fun wiFiWarningEnablesWiFi() {
        // Arrange
        val wifiManager = fixture.applicationContext.getSystemService(Context.WIFI_SERVICE) as WifiManager
        wifiManager.isWifiEnabled = false
        controller.visible()
        // Act
        composeTestRule.onNodeWithText("Turn on Wi-Fi").performClick()
        // Assert
        assertThat(Shadows.shadowOf(fixture).nextStartedActivity.action).isEqualTo(Panel.ACTION_WIFI)
    }

    @Test
    fun locationWarningOpensLocationSettings() {
        // Arrange
        val locationManager = fixture.applicationContext.getSystemService(Context.LOCATION_SERVICE) as LocationManager
        Shadows.shadowOf(locationManager).setLocationEnabled(false)
        Shadows.shadowOf(fixture.application).grantPermissions(Manifest.permission.ACCESS_FINE_LOCATION)
        controller.visible()
        // Act
        composeTestRule.onNodeWithText("Turn on location").performClick()
        // Assert
        assertThat(Shadows.shadowOf(fixture).nextStartedActivity.action).isEqualTo(ACTION_LOCATION_SOURCE_SETTINGS)
    }

    @Test
    fun wiFiStatusFollowsCurrentNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        fixture.onNavigationMenuSelected(NavigationMenu.CHANNEL_AVAILABLE)
        // Assert
        composeTestRule.onNodeWithText(SCANNING).assertDoesNotExist()
    }

    @Test
    fun screenFollowsCurrentNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        fixture.onNavigationMenuSelected(NavigationMenu.VENDORS)
        // Assert
        composeTestRule.onNodeWithText("00:0C:41 CISCO").assertIsDisplayed()
    }

    @Test
    fun bottomNavigationFollowsCurrentNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        fixture.onNavigationMenuSelected(NavigationMenu.VENDORS)
        // Assert
        composeTestRule.onNode(bottomNavigationLabel(CHANNEL_RATING)).assertDoesNotExist()
    }

    @Test
    fun bottomNavigationSelectsNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        composeTestRule.onNode(bottomNavigationLabel(CHANNEL_RATING)).performClick()
        val actual = MainContext.INSTANCE.navigationMenuController.currentNavigationMenu()
        // Assert
        composeTestRule.onNode(hasText(CHANNEL_RATING) and isHeading()).assertIsDisplayed()
        assertThat(actual).isEqualTo(NavigationMenu.CHANNEL_RATING)
    }

    @Test
    fun toolbarTitleFollowsCurrentNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        fixture.onNavigationMenuSelected(NavigationMenu.VENDORS)
        // Assert
        composeTestRule.onNode(hasText(VENDORS) and isHeading()).assertIsDisplayed()
    }

    @Test
    fun toolbarOpensDrawer() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).performClick()
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithText("WiFiAnalyzer (open-source)").assertIsDisplayed()
    }

    @Test
    fun drawerSelectsNavigationMenu() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).performClick()
        composeTestRule.waitForIdle()
        // Act
        composeTestRule.onNodeWithText(VENDORS).performClick()
        composeTestRule.waitForIdle()
        val actual = MainContext.INSTANCE.navigationMenuController.currentNavigationMenu()
        // Assert
        composeTestRule.onNode(hasText(VENDORS) and isHeading()).assertIsDisplayed()
        assertThat(actual).isEqualTo(NavigationMenu.VENDORS)
    }

    @Test
    fun snackbarShowsPublishedMessage() {
        // Arrange
        controller.visible()
        composeTestRule.waitForIdle()
        // Act
        MainContext.INSTANCE.messageRequest.show(MESSAGE)
        // Assert
        composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed()
    }

    @Test
    fun snackbarDismissesPublishedMessageAfterShown() {
        // Arrange
        val messageRequest = MainContext.INSTANCE.messageRequest
        controller.visible()
        messageRequest.show(MESSAGE)
        composeTestRule.waitForIdle()
        // Act
        composeTestRule.mainClock.advanceTimeBy(5000)
        // Assert
        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
        assertThat(messageRequest.message().value).isNull()
    }

    @Test
    fun returnToSelectedMenu() {
        // Arrange
        val navigationMenuController = MainContextHelper.INSTANCE.navigationMenuController
        doReturn(NavigationMenu.CHANNEL_GRAPH).whenever(navigationMenuController).selectedMenu()
        // Act
        fixture.returnToSelectedMenu()
        // Assert
        verify(navigationMenuController).selectNavigationMenu(fixture, NavigationMenu.CHANNEL_GRAPH)
    }

    @Test
    fun onOptionSelectedRunsAction() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        // Act
        fixture.onOptionSelected(OptionAction.SCANNER)
        // Assert
        verify(scannerService).toggle()
    }

    @Test
    fun onWiFiBandSelectedSavesBandAndUpdatesOptions() {
        // Arrange
        fixture.onNavigationMenuSelected(NavigationMenu.CHANNEL_RATING)
        controller.visible()
        composeTestRule.waitForIdle()
        val settings = MainContextHelper.INSTANCE.settings
        doReturn(WiFiBand.GHZ6).whenever(settings).wiFiBand()
        // Act
        fixture.onWiFiBandSelected(WiFiBand.GHZ6)
        // Assert
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertIsDisplayed()
        verify(settings).saveWiFiBand(WiFiBand.GHZ6)
    }

    @Test
    fun onPermissionResultWithPermissionGrantedWillNotFinishActivity() {
        // Act
        fixture.onPermissionResult(true)
        // Assert
        assertThat(fixture.isFinishing).isFalse
    }

    @Test
    fun onPermissionResultWithPermissionDeniedWillFinishActivity() {
        // Act
        fixture.onPermissionResult(false)
        // Assert
        assertThat(fixture.isFinishing).isTrue
    }

    @Test
    fun onPauseWillPauseScanner() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        // Act
        fixture.onPause()
        // Assert
        verify(scannerService).pause()
    }

    @Test
    fun onResumeWithPermissionGrantedWillResumeScanner() {
        // Arrange
        val permissionService = MainContextHelper.INSTANCE.permissionService
        val scannerService = MainContextHelper.INSTANCE.scannerService
        doReturn(true).whenever(permissionService).permissionGranted()
        // Act
        fixture.onResume()
        // Assert
        assertThat(Shadows.shadowOf(fixture).nextStartedActivity).isNull()
        verify(permissionService).permissionGranted()
        verify(permissionService, never()).locationEnabled()
        verify(scannerService).resume()
    }

    @Test
    fun onResumeWithPermissionNotGrantedWillPauseScanner() {
        // Arrange
        val permissionService = MainContextHelper.INSTANCE.permissionService
        val scannerService = MainContextHelper.INSTANCE.scannerService
        doReturn(false).whenever(permissionService).permissionGranted()
        // Act
        fixture.onResume()
        // Assert
        verify(scannerService).pause()
        verify(permissionService).permissionGranted()
        verify(permissionService, never()).locationEnabled()
    }

    @Test
    fun onStartWithPermissionGrantedLeavesScannerToOnResume() {
        // Arrange
        val permissionService = MainContextHelper.INSTANCE.permissionService
        val scannerService = MainContextHelper.INSTANCE.scannerService
        doReturn(true).whenever(permissionService).permissionGranted()
        // Act
        fixture.onStart()
        // Assert
        assertThat(fixture.permissionRequest.visible().value).isFalse
        verify(permissionService).permissionGranted()
        verify(permissionService, never()).locationEnabled()
        verify(scannerService, never()).resume()
    }

    @Test
    fun onStartWithPermissionNotGrantedShowsPermissionDialog() {
        // Arrange
        val permissionService = MainContextHelper.INSTANCE.permissionService
        doReturn(false).whenever(permissionService).permissionGranted()
        controller.visible()
        // Act
        fixture.onStart()
        // Assert
        composeTestRule.onNode(hasText(OK) and hasAnyAncestor(isDialog())).assertIsDisplayed()
        verify(permissionService).permissionGranted()
        verify(permissionService, never()).locationEnabled()
    }

    @Test
    fun permissionDialogConfirmRequestsPermission() {
        // Arrange
        showPermissionDialog()
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        val actual = Shadows.shadowOf(fixture).lastRequestedPermission.requestedPermissions
        assertThat(actual).containsExactly(Manifest.permission.ACCESS_FINE_LOCATION)
    }

    @Test
    fun permissionDialogCancelFinishesActivity() {
        // Arrange
        showPermissionDialog()
        // Act
        composeTestRule.onNodeWithText("Cancel").performClick()
        // Assert
        assertThat(fixture.isFinishing).isTrue
    }

    @Test
    fun permissionDialogBackDismisses() {
        // Arrange
        showPermissionDialog()
        // Act
        Espresso.pressBack()
        // Assert
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        assertThat(fixture.isFinishing).isFalse
    }

    @Test
    fun filterDialogApplyAppliesFilter() {
        // Arrange
        val filter = showFilterDialog()
        // Act
        composeTestRule.onNodeWithText("Apply").performClick()
        // Assert
        verify(filter).apply()
    }

    @Test
    fun filterDialogResetResetsFilter() {
        // Arrange
        val filter = showFilterDialog()
        // Act
        composeTestRule.onNodeWithText("Reset").performClick()
        // Assert
        verify(filter).reset()
    }

    @Test
    fun filterDialogCloseClosesFilter() {
        // Arrange
        val filter = showFilterDialog()
        // Act
        composeTestRule.onNodeWithText("Close").performClick()
        // Assert
        verify(filter).close()
    }

    @Test
    fun filterDialogBackDismissesFilter() {
        // Arrange
        val filter = showFilterDialog()
        // Act
        Espresso.pressBack()
        // Assert
        verify(filter).dismiss()
    }

    @Test
    fun onStop() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        // Act
        fixture.onStop()
        // Assert
        verify(scannerService).stop()
    }

    @Test
    fun onStopHidesPermissionDialog() {
        // Arrange
        showPermissionDialog()
        // Act
        fixture.onStop()
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun updateShouldUpdateScanner() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        // Act
        fixture.update()
        // Assert
        verify(scannerService).update()
    }

    @Test
    fun updateRefreshesOptions() {
        // Arrange
        fixture.onNavigationMenuSelected(NavigationMenu.CHANNEL_RATING)
        controller.visible()
        composeTestRule.waitForIdle()
        doReturn(WiFiBand.GHZ6).whenever(MainContextHelper.INSTANCE.settings).wiFiBand()
        // Act
        fixture.update()
        // Assert
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertIsDisplayed()
    }

    @Test
    fun onSettingsChangedShouldUpdateScanner() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        val settings = MainContext.INSTANCE.settings
        // Act
        fixture.onSettingsChanged(settings)
        // Assert
        verify(scannerService).update()
    }

    @Test
    fun onSettingsChangedReloadsFilters() {
        // Arrange
        val filtersAdapter = MainContextHelper.INSTANCE.filterAdapter
        val settings = MainContext.INSTANCE.settings
        // Act
        fixture.onSettingsChanged(settings)
        // Assert
        verify(filtersAdapter).reload()
    }

    @Test
    fun onSettingsChangedWithReloadStopsScannerAndRecreates() {
        // Arrange
        val scannerService = MainContextHelper.INSTANCE.scannerService
        val settings = MainContext.INSTANCE.settings
        val mainReload: MainReload = mock()
        doReturn(true).whenever(mainReload).shouldReload(settings)
        fixture.mainReload = mainReload
        // Act
        fixture.onSettingsChanged(settings)
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        // Assert
        assertThat(controller.get()).isNotSameAs(fixture)
        assertThat(fixture.isDestroyed).isTrue
        verify(scannerService, times(2)).stop()
    }

    @Test
    fun settingsChangesReachOnSettingsChanged() {
        // Arrange
        val settings = MainContext.INSTANCE.settings
        val keepScreenOn = settings.keepScreenOn()
        // Act
        settings.saveKeepScreenOn(!keepScreenOn)
        val toggled = awaitKeepScreenOn(!keepScreenOn)
        settings.saveKeepScreenOn(keepScreenOn)
        val restored = awaitKeepScreenOn(keepScreenOn)
        // Assert
        assertThat(toggled).isEqualTo(!keepScreenOn)
        assertThat(restored).isEqualTo(keepScreenOn)
    }

    private fun showPermissionDialog() {
        doReturn(false).whenever(MainContextHelper.INSTANCE.permissionService).permissionGranted()
        controller.visible()
        fixture.onStart()
        composeTestRule.waitForIdle()
    }

    private fun showFilterDialog(): Filter {
        val filter = MainContextHelper.INSTANCE.filter
        doReturn(MutableStateFlow(true)).whenever(filter).visible()
        doReturn(MainContext.INSTANCE.filtersAdapter).whenever(filter).filtersAdapter()
        controller.visible()
        composeTestRule.waitForIdle()
        return filter
    }

    private fun bottomNavigationLabel(title: String) =
        hasText(title) and !isHeading() and
            !hasAnyAncestor(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))

    private fun awaitKeepScreenOn(keepScreenOn: Boolean): Boolean {
        runCatching {
            composeTestRule.waitUntil {
                Shadows.shadowOf(Looper.getMainLooper()).idle()
                keepScreenOnFlag() == keepScreenOn
            }
        }
        return keepScreenOnFlag()
    }

    private fun keepScreenOnFlag(): Boolean =
        fixture.window.attributes.flags and WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON != 0
}
