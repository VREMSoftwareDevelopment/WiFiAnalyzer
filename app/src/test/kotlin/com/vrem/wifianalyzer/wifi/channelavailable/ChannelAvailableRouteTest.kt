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
package com.vrem.wifianalyzer.wifi.channelavailable

import android.os.Build
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.ScreenHost
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChannelAvailableRouteTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val locale = Locale.JAPAN
    private val settings = MainContextHelper.INSTANCE.settings

    @Before
    fun setUp() {
        doReturn(locale.country).whenever(settings).countryCode()
        doReturn(Locale.US).whenever(settings).languageLocale()
    }

    @After
    fun tearDown() {
        verify(settings).countryCode()
        verify(settings).languageLocale()
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun channelAvailableRoute() {
        // Act
        composeTestRule.setContent { ScreenHost(NavigationMenu.CHANNEL_AVAILABLE) }
        // Assert
        composeTestRule.onNodeWithText(locale.country).assertExists()
        composeTestRule.onNodeWithText(locale.displayCountry).assertExists()
        availableChannels(locale.country).values.flatMap { it.values }.forEach { channels ->
            composeTestRule.onNodeWithText(channels).assertExists()
        }
    }
}
