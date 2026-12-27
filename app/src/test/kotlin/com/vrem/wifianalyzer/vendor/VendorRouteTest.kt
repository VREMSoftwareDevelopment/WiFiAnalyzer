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
package com.vrem.wifianalyzer.vendor

import android.os.Build
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.EMPTY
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
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VendorRouteTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val vendorName = "CISCO SYSTEMS INC"
    private val vendorService = MainContextHelper.INSTANCE.vendorService

    @Before
    fun setUp() {
        doReturn(listOf(vendorName)).whenever(vendorService).findVendors(String.EMPTY)
        doReturn(listOf("00:00:0C", "00:01:42")).whenever(vendorService).findMacAddresses(vendorName)
    }

    @After
    fun tearDown() {
        verify(vendorService).findVendors(String.EMPTY)
        verify(vendorService).findMacAddresses(vendorName)
        verifyNoMoreInteractions(vendorService)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun vendorRoute() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(vendorName).assertExists()
        composeTestRule.onNodeWithText("00:00:0C, 00:01:42").assertExists()
    }

    @Test
    fun search() {
        // Arrange
        showRoute()
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("CISCO")
        // Assert
        composeTestRule.onNodeWithText("No Data").assertExists()
        verify(vendorService).findVendors("CISCO")
    }

    private fun showRoute() {
        composeTestRule.setContent { ScreenHost(NavigationMenu.VENDORS) }
    }
}
