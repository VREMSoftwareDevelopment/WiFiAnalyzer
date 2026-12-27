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
package com.vrem.wifianalyzer.wifi.channelrating

import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.lifecycle.Lifecycle
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.ScreenHost
import com.vrem.wifianalyzer.wifi.band.WiFiBand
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
class ChannelRatingRouteTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val scanner = MainContextHelper.INSTANCE.scannerService
    private val settings = MainContextHelper.INSTANCE.settings
    private val wiFiData = MutableStateFlow(WiFiData.EMPTY)
    private val shown = mutableStateOf(true)

    @Before
    fun setUp() {
        doReturn(wiFiData).whenever(scanner).wiFiData()
        doReturn(WiFiBand.GHZ2).whenever(settings).wiFiBand()
        doReturn("US").whenever(settings).countryCode()
    }

    @After
    fun tearDown() {
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun channelRatingRoute() {
        // Act
        showRoute()
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(1)
        verify(scanner).update()
    }

    @Test
    fun resumeRefreshes() {
        // Arrange
        showRoute()
        // Act
        composeTestRule.activityRule.scenario
            .moveToState(Lifecycle.State.STARTED)
            .moveToState(Lifecycle.State.RESUMED)
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(1)
        verify(scanner, times(2)).update()
    }

    @Test
    fun leaveClearsViewModel() {
        // Arrange
        showRoute()
        // Act
        shown.value = false
        composeTestRule.waitForIdle()
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(0)
    }

    @Test
    fun returnSubscribesAgain() {
        // Arrange
        showRoute()
        shown.value = false
        composeTestRule.waitForIdle()
        // Act
        shown.value = true
        composeTestRule.waitForIdle()
        // Assert
        assertThat(wiFiData.subscriptionCount.value).isEqualTo(1)
        verify(scanner, times(2)).update()
    }

    @Test
    fun refreshEnabled() {
        // Arrange
        showRoute()
        // Act
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        verify(scanner, times(2)).update()
    }

    @Config(sdk = [Build.VERSION_CODES.P])
    @Test
    fun refreshDisabled() {
        // Arrange
        showRoute()
        // Act
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        verify(scanner).update()
    }

    private fun showRoute() {
        composeTestRule.setContent {
            if (shown.value) {
                ScreenHost(NavigationMenu.CHANNEL_RATING)
            }
        }
        composeTestRule.waitForIdle()
    }
}
