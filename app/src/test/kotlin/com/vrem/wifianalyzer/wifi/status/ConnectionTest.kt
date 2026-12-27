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
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ConnectionTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val wiFiIdentifier = WiFiIdentifier("SSID", "BSSID")

    @Test
    fun connection() {
        // Act
        composeTestRule.setContent { Connection(WiFiConnection(wiFiIdentifier, "IP-ADDRESS", 11)) { Text("ROW") } }
        // Assert
        listOf("Current connection", "ROW", "11Mbps", "IP-ADDRESS").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
    }

    @Test
    fun connectionWithUnknownLinkSpeed() {
        // Act
        composeTestRule.setContent { Connection(WiFiConnection(wiFiIdentifier, "IP-ADDRESS", -1)) { Text("ROW") } }
        // Assert
        composeTestRule.onNodeWithText("IP-ADDRESS").assertIsDisplayed()
        composeTestRule.onNodeWithText("Mbps", substring = true).assertDoesNotExist()
    }

    @Test
    fun connectionModifier() {
        // Act
        composeTestRule.setContent {
            Connection(WiFiConnection(wiFiIdentifier, "IP-ADDRESS", 11), Modifier.testTag("CONNECTION")) { Text("ROW") }
        }
        // Assert
        composeTestRule.onNodeWithTag("CONNECTION").assertIsDisplayed()
    }

    @Test
    fun connectionPreview() {
        // Act
        composeTestRule.setContent { ConnectionPreview() }
        // Assert
        listOf("HOME (00:11:22:33:44:55)", "866Mbps", "192.0.2.10").forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed()
        }
    }
}
