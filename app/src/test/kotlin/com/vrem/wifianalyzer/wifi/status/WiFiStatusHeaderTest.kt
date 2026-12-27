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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CURRENT_CONNECTION = "Current connection"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WiFiStatusHeaderTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val title = "SSID (BSSID)"
    private val capabilities = "[WPA2-PSK-CCMP][ESS]"

    @Test
    fun wiFiStatusHeaderEmpty() {
        // Act
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState()) }
        // Assert
        assertThat(composeTestRule.onRoot().fetchSemanticsNode().children).isEmpty()
    }

    @Test
    fun wiFiStatusHeaderComplete() {
        // Act
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState(withConnection())) }
        // Assert
        listOf(CURRENT_CONNECTION, title, "[WPA2]", "11Mbps", "IP-ADDRESS").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun wiFiStatusHeaderCompact() {
        // Act
        composeTestRule.setContent {
            WiFiStatusHeader(WiFiStatusHeaderUiState(withConnection(), ConnectionViewType.COMPACT))
        }
        // Assert
        listOf(CURRENT_CONNECTION, title, "11Mbps", "IP-ADDRESS").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
        composeTestRule.onNodeWithText("[WPA2]").assertDoesNotExist()
    }

    @Test
    fun wiFiStatusHeaderUpdatesLinkSpeedAndIpAddress() {
        // Arrange
        var ipAddress by mutableStateOf("IP-ADDRESS")
        var linkSpeed by mutableIntStateOf(11)
        composeTestRule.setContent {
            WiFiStatusHeader(WiFiStatusHeaderUiState(withConnection(ipAddress, linkSpeed)))
        }
        // Act
        ipAddress = "OTHER-ADDRESS"
        linkSpeed = 22
        // Assert
        listOf("22Mbps", "OTHER-ADDRESS").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
        listOf("11Mbps", "IP-ADDRESS").forEach {
            composeTestRule.onNodeWithText(it).assertDoesNotExist()
        }
    }

    @Test
    fun wiFiStatusHeaderRowOpensDialog() {
        // Arrange
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState(withConnection())) }
        // Act
        composeTestRule.onNodeWithText(title).performClick()
        // Assert
        composeTestRule.onNodeWithText(capabilities).assertIsDisplayed()
    }

    @Test
    fun wiFiStatusHeaderDialogCloses() {
        // Arrange
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState(withConnection())) }
        composeTestRule.onNodeWithText(title).performClick()
        // Act
        composeTestRule.onNodeWithText("OK").performClick()
        // Assert
        composeTestRule.onNodeWithText(capabilities).assertDoesNotExist()
    }

    @Test
    fun wiFiStatusHeaderUnsupportedWiFiBand() {
        // Act
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState(unsupportedWiFiBand = WiFiBand.GHZ6)) }
        // Assert
        composeTestRule.onNodeWithText("6 GHz").assertIsDisplayed()
        composeTestRule.onNodeWithText(CURRENT_CONNECTION).assertDoesNotExist()
    }

    @Test
    fun wiFiStatusHeaderThrottling() {
        // Act
        composeTestRule.setContent { WiFiStatusHeader(WiFiStatusHeaderUiState(throttling = true)) }
        // Assert
        composeTestRule.onNodeWithText("Wi-Fi scan throttling is enabled").assertIsDisplayed()
        composeTestRule.onNodeWithText(CURRENT_CONNECTION).assertDoesNotExist()
    }

    private fun withConnection(
        ipAddress: String = "IP-ADDRESS",
        linkSpeed: Int = 11,
    ): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("SSID", "BSSID"),
            WiFiSecurity(capabilities),
            WiFiSignal(2432, 2437, WiFiWidth.MHZ_40, -65),
            WiFiAdditional(wiFiConnection = WiFiConnection(WiFiIdentifier("SSID", "BSSID"), ipAddress, linkSpeed)),
        )
}
