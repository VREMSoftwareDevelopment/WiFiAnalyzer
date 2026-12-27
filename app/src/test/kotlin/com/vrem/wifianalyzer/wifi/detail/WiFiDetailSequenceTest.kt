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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CLOSE = "Close"
private const val OK = "OK"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class WiFiDetailSequenceTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val wiFiDetails =
        mapOf(
            withWiFiDetail("SSID1", "BSSID1") to Color.Red,
            withWiFiDetail("SSID2", "BSSID2") to Color.Green,
            withWiFiDetail("SSID3", "BSSID3") to Color.Blue,
        )
    private var dismissCount = 0

    @Test
    fun wiFiDetailSequenceShowsFirst() {
        // Act
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        // Assert
        listOf("SSID1 (BSSID1)", CLOSE, OK).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        composeTestRule.onNodeWithText("SSID2 (BSSID2)").assertDoesNotExist()
    }

    @Test
    fun wiFiDetailSequenceOkShowsNext() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        listOf("SSID2 (BSSID2)", CLOSE, OK).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        composeTestRule.onNodeWithText("SSID1 (BSSID1)").assertDoesNotExist()
        assertThat(dismissCount).isZero
    }

    @Test
    @Config(qualifiers = "h240dp")
    fun wiFiDetailSequenceOkShowsNextFromTop() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        composeTestRule.onNodeWithText("VENDOR").performScrollTo()
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        composeTestRule.onNodeWithText("SSID2 (BSSID2)").assertIsDisplayed()
    }

    @Test
    fun wiFiDetailSequenceDoubleOkShowsLast() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        composeTestRule.onNodeWithText(OK).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.mainClock.autoAdvance = false
        // Act
        repeat(2) { composeTestRule.onNodeWithText(OK).performSemanticsAction(SemanticsActions.OnClick) }
        composeTestRule.mainClock.autoAdvance = true
        // Assert
        composeTestRule.onNodeWithText("SSID3 (BSSID3)").assertIsDisplayed()
        composeTestRule.onNodeWithText(OK).assertDoesNotExist()
    }

    @Test
    fun wiFiDetailSequenceLastHasNoOk() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        // Act
        repeat(2) { composeTestRule.onNodeWithText(OK).performClick() }
        // Assert
        listOf("SSID3 (BSSID3)", CLOSE).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        composeTestRule.onNodeWithText(OK).assertDoesNotExist()
    }

    @Test
    fun wiFiDetailSequenceCloseDismisses() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        // Act
        composeTestRule.onNodeWithText(CLOSE).performClick()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun wiFiDetailSequenceBackDismisses() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        // Act
        Espresso.pressBack()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun wiFiDetailSequenceTitleColor() {
        // Arrange
        composeTestRule.setContent { WiFiDetailSequence(wiFiDetails, onDismiss = { dismissCount++ }) }
        composeTestRule.onNodeWithText(OK).performClick()
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText("SSID2 (BSSID2)")
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Green)
    }

    private fun withWiFiDetail(
        ssid: String,
        bssid: String,
    ): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier(ssid, bssid),
            wiFiSignal = WiFiSignal(2432, 2437, WiFiWidth.MHZ_40, -65),
            wiFiAdditional = WiFiAdditional("VENDOR"),
        )
}
