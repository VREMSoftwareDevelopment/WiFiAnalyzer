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

import android.os.Build
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onChildren
import androidx.compose.ui.test.onRoot
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.wifi.model.WiFiData
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ScreenHostTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val scannerService = MainContextHelper.INSTANCE.scannerService
    private val vendorService = MainContextHelper.INSTANCE.vendorService
    private val wiFiData = MutableStateFlow(WiFiData.EMPTY)
    private val navigationMenu = mutableStateOf(NavigationMenu.ACCESS_POINTS)

    @Before
    fun setUp() {
        doReturn(wiFiData).whenever(scannerService).wiFiData()
    }

    @After
    fun tearDown() {
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun navigateAwayClearsViewModel() {
        // Arrange
        showHost()
        // Act
        navigationMenu.value = NavigationMenu.VENDORS
        composeTestRule.waitForIdle()
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(0)
        verify(vendorService).findVendors(String.EMPTY)
    }

    @Test
    fun navigateBackCreatesViewModel() {
        // Arrange
        showHost()
        navigationMenu.value = NavigationMenu.VENDORS
        composeTestRule.waitForIdle()
        // Act
        navigationMenu.value = NavigationMenu.ACCESS_POINTS
        composeTestRule.waitForIdle()
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(1)
        verify(scannerService, times(2)).update()
    }

    @Test
    fun exportHasNoScreen() {
        // Arrange
        navigationMenu.value = NavigationMenu.EXPORT
        // Act
        showHost()
        // Assert
        composeTestRule.onRoot().onChildren().assertCountEquals(0)
    }

    private fun showHost() {
        composeTestRule.setContent { ScreenHost(navigationMenu.value) }
        composeTestRule.waitForIdle()
    }
}
