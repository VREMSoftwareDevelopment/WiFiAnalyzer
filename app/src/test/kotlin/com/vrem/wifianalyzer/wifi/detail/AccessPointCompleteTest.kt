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
package com.vrem.wifianalyzer.wifi.detail

import android.os.Build
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.FastRoaming
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSecurityTypeTest
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.model.WiFiSignalExtra
import com.vrem.wifianalyzer.wifi.model.WiFiStandard
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AccessPointCompleteTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val vendorName = "VENDOR NAME"
    private val title = "SSID (BSSID)"
    private val texts =
        listOf(
            title,
            "-65dBm",
            "CH",
            "5(6)",
            "2432MHz",
            withWiFiDetail().wiFiSignal.distance,
            "5",
            "2417 - 2457",
            "40 MHz",
            "[WPS WEP WPA2 WPA3]",
        )
    private var clickCount = 0

    @Test
    fun accessPointComplete() {
        // Arrange
        val wiFiDetail = withWiFiDetail(WiFiAdditional(vendorName, WiFiConnection.EMPTY))
        // Act
        composeTestRule.setContent { AccessPointComplete(wiFiDetail) }
        // Assert
        (texts + vendorName).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun accessPointCompleteWithNoVendor() {
        // Act
        composeTestRule.setContent { AccessPointComplete(withWiFiDetail()) }
        // Assert
        texts.forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        assertThat(composeTestRule.onAllNodesWithText(vendorName).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointCompleteEllipsizesVendorNameOnOneLine() {
        // Arrange
        val longVendorName = "V".repeat(100)
        val wiFiDetail = withWiFiDetail(WiFiAdditional(longVendorName, WiFiConnection.EMPTY))
        composeTestRule.setContent { Box(Modifier.width(300.dp)) { AccessPointComplete(wiFiDetail) } }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(longVendorName)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.lineCount).isEqualTo(1)
        assertThat(textLayoutResult.isLineEllipsized(0)).isTrue
    }

    @Test
    fun accessPointCompleteWithVendor() {
        // Arrange
        val wiFiDetail = withWiFiDetail(WiFiAdditional(vendorName, WiFiConnection.EMPTY))
        // Act
        composeTestRule.setContent { AccessPointComplete(wiFiDetail, vendor = { Text("VENDOR SLOT") }) }
        // Assert
        composeTestRule.onNodeWithText("VENDOR SLOT").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText(vendorName).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointCompleteWithIndicator() {
        // Act
        composeTestRule.setContent { AccessPointComplete(withWiFiDetail(), indicator = { Text("INDICATOR") }) }
        // Assert
        composeTestRule.onNodeWithText("INDICATOR").assertIsDisplayed()
    }

    @Test
    fun accessPointCompleteModifier() {
        // Arrange
        composeTestRule.setContent { AccessPointComplete(withWiFiDetail(), Modifier.clickable { clickCount++ }) }
        // Act
        composeTestRule.onNodeWithText(title).performClick()
        // Assert
        assertThat(clickCount).isEqualTo(1)
    }

    @Test
    fun accessPointCompleteTitleColor() {
        // Arrange
        composeTestRule.setContent { AccessPointComplete(withWiFiDetail(), titleColor = Color.Red) }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(title)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Red)
    }

    @Test
    fun accessPointCompleteTitleFollowsContentColor() {
        // Arrange
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContentColor provides Color.Blue) { AccessPointComplete(withWiFiDetail()) }
        }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(title)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Blue)
    }

    @Test
    fun accessPointCompleteLevelColor() {
        // Arrange
        composeTestRule.setContent {
            Column { listOf(-65, -71).forEach { AccessPointComplete(withWiFiDetail(level = it)) } }
        }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        listOf("-65dBm", "-71dBm").forEach { text ->
            composeTestRule
                .onNodeWithText(text)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        }
        // Assert
        assertThat(textLayoutResults.map { it.layoutInput.style.color })
            .containsExactly(Color(0xFF4CAF50), Color(0xFFF44336))
    }

    @Test
    fun accessPointCompletePreview() {
        // Act
        composeTestRule.setContent { AccessPointCompletePreview() }
        // Assert
        composeTestRule.onNodeWithText("VENDOR NAME").assertIsDisplayed()
    }

    private fun withWiFiDetail(
        wiFiAdditional: WiFiAdditional = WiFiAdditional.EMPTY,
        level: Int = -65,
    ): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("SSID", "BSSID"),
            WiFiSecurity("[WPS-capabilities][WPA2-XYZ][XYZ-FT]", WiFiSecurityTypeTest.ALL),
            WiFiSignal(
                2432,
                2437,
                WiFiWidth.MHZ_40,
                level,
                WiFiSignalExtra(false, WiFiStandard.AC, FastRoaming.entries.toList()),
            ),
            wiFiAdditional,
        )
}
