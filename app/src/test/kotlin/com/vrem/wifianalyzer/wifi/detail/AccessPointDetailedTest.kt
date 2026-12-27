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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getBoundsInRoot
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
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
class AccessPointDetailedTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val vendorName = "VENDOR NAME"
    private val repeatedTexts = listOf("CH", "40 MHz")
    private val capabilities = "[WPS-capabilities][WPA2-XYZ][XYZ-FT]"
    private val securityTypes =
        "[DPP EAP OPEN OSEN PASSPOINT_R1_R2 PASSPOINT_R3 PSK WAPI_CERT WAPI_PSK WEP EAP_WPA3_ENTERPRISE EAP_WPA3_ENTERPRISE_192_BIT OWE SAE]"
    private val texts =
        listOf(
            "SSID (BSSID)",
            "-65dBm",
            "5(6)",
            "2432MHz",
            withWiFiDetail().wiFiSignal.distance,
            "5",
            "2417 - 2457",
            "[WPS WEP WPA2 WPA3]",
            "2.4 GHz",
            "2",
            "->",
            "10",
            "802.11ac",
            "802.11k 802.11r 802.11v OKC",
            capabilities,
            securityTypes,
        )

    @Test
    fun accessPointDetailed() {
        // Arrange
        val wiFiDetail = withWiFiDetail(WiFiAdditional(vendorName, WiFiConnection.EMPTY))
        // Act
        composeTestRule.setContent { AccessPointDetailed(wiFiDetail) }
        // Assert
        (texts + vendorName).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        repeatedTexts.forEach {
            assertThat(composeTestRule.onAllNodesWithText(it).fetchSemanticsNodes()).hasSize(2)
        }
        assertThat(composeTestRule.onAllNodesWithText("802.11mc").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointDetailedWithNoVendor() {
        // Act
        composeTestRule.setContent { AccessPointDetailed(withWiFiDetail()) }
        // Assert
        texts.forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        assertThat(composeTestRule.onAllNodesWithText(vendorName).fetchSemanticsNodes()).isEmpty()
        assertThat(composeTestRule.onAllNodes(hasText("")).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointDetailedWith80211mc() {
        // Act
        composeTestRule.setContent { AccessPointDetailed(withWiFiDetail(is80211mc = true)) }
        // Assert
        composeTestRule.onNodeWithText("802.11mc").assertIsDisplayed()
    }

    @Test
    fun accessPointDetailedVendorIsLastRow() {
        // Arrange
        val wiFiDetail = withWiFiDetail(WiFiAdditional(vendorName, WiFiConnection.EMPTY))
        composeTestRule.setContent { AccessPointDetailed(wiFiDetail) }
        // Act
        val securityTypesBounds = composeTestRule.onNodeWithText(securityTypes).getBoundsInRoot()
        val vendorBounds = composeTestRule.onNodeWithText(vendorName).getBoundsInRoot()
        // Assert
        assertThat(vendorBounds.top.value).isGreaterThanOrEqualTo(securityTypesBounds.bottom.value)
    }

    @Test
    fun accessPointDetailedWrapsWithoutEllipsis() {
        // Arrange
        val longVendorName = "VENDOR NAME ".repeat(4).trim()
        val wiFiDetail = withWiFiDetail(WiFiAdditional(longVendorName, WiFiConnection.EMPTY))
        composeTestRule.setContent { Box(Modifier.width(150.dp)) { AccessPointDetailed(wiFiDetail) } }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        listOf(capabilities, securityTypes, longVendorName).forEach { text ->
            composeTestRule
                .onNodeWithText(text)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        }
        // Assert
        assertThat(textLayoutResults).hasSize(3)
        textLayoutResults.forEach {
            assertThat(it.lineCount).isGreaterThan(1)
            assertThat((0 until it.lineCount).none(it::isLineEllipsized)).isTrue
        }
    }

    @Test
    fun accessPointDetailedTitleColor() {
        // Arrange
        composeTestRule.setContent { AccessPointDetailed(withWiFiDetail(), titleColor = Color.Red) }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText("SSID (BSSID)")
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Red)
    }

    @Test
    fun accessPointDetailedPreview() {
        // Act
        composeTestRule.setContent { AccessPointDetailedPreview() }
        // Assert
        composeTestRule.onNodeWithText("802.11mc").assertIsDisplayed()
    }

    private fun withWiFiDetail(
        wiFiAdditional: WiFiAdditional = WiFiAdditional.EMPTY,
        is80211mc: Boolean = false,
    ): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("SSID", "BSSID"),
            WiFiSecurity(capabilities, WiFiSecurityTypeTest.ALL),
            WiFiSignal(
                2432,
                2437,
                WiFiWidth.MHZ_40,
                -65,
                WiFiSignalExtra(is80211mc, WiFiStandard.AC, FastRoaming.entries.toList()),
            ),
            wiFiAdditional,
        )
}
