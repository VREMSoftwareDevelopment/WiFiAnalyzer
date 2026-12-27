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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.isPopup
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.longClick
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDirection
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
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

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WiFiDetailDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val title = "SSID (BSSID)"
    private val vendorName = "VENDOR NAME"
    private val capabilities = "[WPS-capabilities][WPA2-XYZ][XYZ-FT]"
    private var dismissCount = 0

    @Test
    fun wiFiDetailDialog() {
        // Act
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        // Assert
        listOf(title, capabilities).forEach { composeTestRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
    }

    @Test
    fun wiFiDetailDialogDismiss() {
        // Arrange
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        // Act
        composeTestRule.onNodeWithText("OK").performClick()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun wiFiDetailDialogBackDismisses() {
        // Arrange
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        // Act
        Espresso.pressBack()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun wiFiDetailDialogTextDirectionIsContent() {
        // Arrange
        composeTestRule.setContent {
            WiFiAnalyzerTheme { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(capabilities)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.textDirection).isEqualTo(TextDirection.Content)
    }

    @Test
    fun wiFiDetailDialogTitleColor() {
        // Arrange
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }, Color.Red) }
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
    fun wiFiDetailDialogTitleIsSelectable() {
        // Arrange
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        // Act
        composeTestRule.onNodeWithText(title).performTouchInput { longClick() }
        // Assert
        assertThat(composeTestRule.onAllNodes(isPopup()).fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun wiFiDetailDialogVendorIsSelectable() {
        // Arrange
        composeTestRule.setContent { WiFiDetailDialog(withWiFiDetail(), onDismiss = { dismissCount++ }) }
        // Act
        composeTestRule.onNodeWithText(vendorName).performScrollTo().performTouchInput { longClick() }
        // Assert
        assertThat(composeTestRule.onAllNodes(isPopup()).fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun showPopupSetsWiFiDetail() {
        // Arrange
        val popup = mutableStateOf<WiFiDetail?>(null)
        val wiFiDetail = withWiFiDetail()
        // Act
        showPopup(popup, wiFiDetail)()
        // Assert
        assertThat(popup.value).isSameAs(wiFiDetail)
    }

    @Test
    fun closePopupClearsWiFiDetail() {
        // Arrange
        val popup = mutableStateOf<WiFiDetail?>(withWiFiDetail())
        // Act
        closePopup(popup)()
        // Assert
        assertThat(popup.value).isNull()
    }

    private fun withWiFiDetail(): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("SSID", "BSSID"),
            WiFiSecurity(capabilities),
            WiFiSignal(2432, 2437, WiFiWidth.MHZ_40, -65),
            WiFiAdditional(vendorName),
        )
}
