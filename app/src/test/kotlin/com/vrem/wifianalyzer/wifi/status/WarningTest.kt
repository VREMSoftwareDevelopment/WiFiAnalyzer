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
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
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
class WarningTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val scanning = "Scanning …"
    private val noData = "No Data"
    private val throttling = "Android 9 introduced Wi-Fi scan throttling."
    private val permission = "As of Android Marshmallow, location permissions are required"
    private val location = "This app can get your precise location"
    private val faq = "Please visit the frequently asked questions section on our website."
    private val url = "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#faq"
    private val turnOnWiFi = "Turn on Wi-Fi"
    private val turnOnLocation = "Turn on location"

    @Test
    fun warningNotVisible() {
        // Act
        composeTestRule.setContent { Warning(WarningUiState(), onEnableWiFi = {}, onEnableLocation = {}) }
        // Assert
        assertThat(composeTestRule.onRoot().fetchSemanticsNode().children).isEmpty()
    }

    @Test
    fun warningNoData() {
        // Act
        composeTestRule.setContent { Warning(WarningUiState(noData = true), onEnableWiFi = {}, onEnableLocation = {}) }
        // Assert
        listOf(scanning, noData, faq, url).forEach {
            composeTestRule.onNodeWithText(it).performScrollTo().assertIsDisplayed()
        }
        listOf(throttling, permission, location, turnOnWiFi, turnOnLocation).forEach {
            composeTestRule.onNodeWithText(it, substring = true).assertDoesNotExist()
        }
    }

    @Test
    fun warningWiFiOff() {
        // Arrange
        var enableWiFiCount = 0
        composeTestRule.setContent {
            Warning(WarningUiState(wiFiOff = true), onEnableWiFi = { enableWiFiCount++ }, onEnableLocation = {})
        }
        // Act
        composeTestRule.onNodeWithText(turnOnWiFi).performScrollTo().performClick()
        // Assert
        assertThat(enableWiFiCount).isEqualTo(1)
    }

    @Test
    fun warningNoLocation() {
        // Act
        composeTestRule.setContent {
            Warning(WarningUiState(noLocation = true), onEnableWiFi = {}, onEnableLocation = {})
        }
        // Assert
        listOf(scanning, throttling, permission, location, faq, url).forEach {
            composeTestRule.onNodeWithText(it, substring = true).performScrollTo().assertIsDisplayed()
        }
        listOf(noData, turnOnLocation).forEach {
            composeTestRule.onNodeWithText(it, substring = true).assertDoesNotExist()
        }
    }

    @Test
    fun warningLocationOff() {
        // Arrange
        var enableLocationCount = 0
        composeTestRule.setContent {
            Warning(
                WarningUiState(noLocation = true, locationOff = true),
                onEnableWiFi = {},
                onEnableLocation = { enableLocationCount++ },
            )
        }
        // Act
        composeTestRule.onNodeWithText(turnOnLocation).performScrollTo().performClick()
        // Assert
        assertThat(enableLocationCount).isEqualTo(1)
    }

    @Test
    fun warningPreview() {
        // Act
        composeTestRule.setContent { WarningPreview() }
        composeTestRule.onNodeWithText(turnOnWiFi).performScrollTo().performClick()
        // Assert
        listOf(noData, throttling, permission, location, turnOnWiFi, turnOnLocation).forEach {
            composeTestRule.onNodeWithText(it, substring = true).performScrollTo().assertIsDisplayed()
        }
    }
}
