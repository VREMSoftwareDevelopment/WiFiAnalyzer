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
package com.vrem.wifianalyzer.wifi.status

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val THROTTLING_ENABLED = "Wi-Fi scan throttling is enabled"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BannerTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun wiFiSupportBanner() {
        // Act
        composeTestRule.setContent { WiFiSupportBanner(WiFiBand.GHZ5) }
        // Assert
        composeTestRule.onNodeWithText("5 GHz").assertIsDisplayed()
    }

    @Test
    fun throttlingBanner() {
        // Act
        composeTestRule.setContent { ThrottlingBanner() }
        // Assert
        composeTestRule.onNodeWithText(THROTTLING_ENABLED).assertIsDisplayed()
    }

    @Test
    fun wiFiSupportBannerPreview() {
        // Act
        composeTestRule.setContent { WiFiSupportBannerPreview() }
        // Assert
        composeTestRule.onNodeWithText("6 GHz").assertIsDisplayed()
    }

    @Test
    fun throttlingBannerPreview() {
        // Act
        composeTestRule.setContent { ThrottlingBannerPreview() }
        // Assert
        composeTestRule.onNodeWithText(THROTTLING_ENABLED).assertIsDisplayed()
    }
}
