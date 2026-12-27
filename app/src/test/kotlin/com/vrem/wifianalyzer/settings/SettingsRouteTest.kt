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
package com.vrem.wifianalyzer.settings

import android.os.Build
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.ScreenHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val RESET = "Reset"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsRouteTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val settings = MainContext.INSTANCE.settings

    @After
    fun tearDown() {
        settings.reset()
    }

    @Test
    fun settingsRoute() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText("Scan Interval").assertExists()
        composeTestRule.onNodeWithText("Cache off").assertExists()
    }

    @Test
    fun reset() {
        // Arrange
        settings.saveKeepScreenOn(true)
        showRoute()
        // Act
        composeTestRule.onNodeWithText(RESET).performScrollTo().performClick()
        composeTestRule.onNode(hasText(RESET) and hasAnyAncestor(isDialog())).performClick()
        // Assert
        assertThat(settings.keepScreenOn()).isFalse
    }

    private fun showRoute() {
        composeTestRule.setContent { ScreenHost(NavigationMenu.SETTINGS) }
    }
}
