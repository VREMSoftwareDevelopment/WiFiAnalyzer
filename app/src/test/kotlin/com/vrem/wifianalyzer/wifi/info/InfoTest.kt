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
package com.vrem.wifianalyzer.wifi.info

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class InfoTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val throttling = "Android 9 introduced Wi-Fi scan throttling."
    private val permission = "As of Android Marshmallow, location permissions are required"
    private val location = "This app can get your precise location"
    private val faq = "Please visit the frequently asked questions section on our website."
    private val url = "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#faq"
    private val turnOnWiFi = "Turn on Wi-Fi"
    private val turnOnLocation = "Turn on location"

    @Test
    fun wiFiOffInfo() {
        // Arrange
        var enableWiFiCount = 0
        composeTestRule.setContent { WiFiOffInfo(onEnableWiFi = { enableWiFiCount++ }) }
        // Act
        composeTestRule.onNodeWithText(turnOnWiFi).performClick()
        // Assert
        assertThat(enableWiFiCount).isEqualTo(1)
    }

    @Test
    fun locationOffInfo() {
        // Arrange
        var enableLocationCount = 0
        composeTestRule.setContent { LocationOffInfo(onEnableLocation = { enableLocationCount++ }) }
        // Act
        composeTestRule.onNodeWithText(turnOnLocation).performClick()
        // Assert
        assertThat(enableLocationCount).isEqualTo(1)
    }

    @Test
    fun throttlingInfo() {
        // Act
        composeTestRule.setContent { ThrottlingInfo() }
        // Assert
        composeTestRule.onNodeWithText(throttling, substring = true).assertIsDisplayed()
    }

    @Test
    fun locationInfo() {
        // Act
        composeTestRule.setContent { LocationInfo() }
        // Assert
        listOf(permission, location).forEach {
            composeTestRule.onNodeWithText(it, substring = true).assertIsDisplayed()
        }
    }

    @Test
    fun faqInfo() {
        // Act
        composeTestRule.setContent { FaqInfo() }
        // Assert
        listOf(faq, url).forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun infoPreview() {
        // Act
        composeTestRule.setContent { InfoPreview() }
        composeTestRule.onNodeWithText(turnOnWiFi).performClick()
        composeTestRule.onNodeWithText(turnOnLocation).performClick()
        // Assert
        listOf(turnOnWiFi, turnOnLocation, throttling, permission, location).forEach {
            composeTestRule.onNodeWithText(it, substring = true).assertExists()
        }
    }
}
