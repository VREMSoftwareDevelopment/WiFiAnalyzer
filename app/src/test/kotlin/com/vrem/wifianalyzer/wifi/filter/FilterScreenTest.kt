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
package com.vrem.wifianalyzer.wifi.filter

import android.os.Build
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isToggleable
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.test.performTextReplacement
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val BAND_5_GHZ = "5 GHz"
private const val SIGNAL_STRENGTH = "Signal Strength"
private const val WI_FI_BAND = "Wi-Fi Band"
private const val WPA2 = "WPA2"
private const val WPA3 = "WPA3"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilterScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val ssidAdapter = SSIDAdapter(setOf("HOME", "OFFICE"))
    private val wiFiBandAdapter = WiFiBandAdapter(WiFiBand.entries.toSet())
    private val strengthAdapter = StrengthAdapter(Strength.entries.toSet())
    private val securityAdapter = SecurityAdapter(Security.entries.toSet())

    @Test
    fun filterScreen() {
        // Act
        composeTestRule.setContent { FilterScreen(ssidAdapter, wiFiBandAdapter, strengthAdapter, securityAdapter) }
        // Assert
        listOf("SSID (case sensitive)", WI_FI_BAND, "2.4 GHz", BAND_5_GHZ, "6 GHz", SIGNAL_STRENGTH, "Security")
            .forEach { composeTestRule.onNodeWithText(it).assertExists() }
        listOf(
            "None",
            "WPS",
            "WEP",
            "WPA",
            WPA2,
            WPA3,
        ).forEach { composeTestRule.onNodeWithText(it).assertExists() }
        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("HOME OFFICE")
        composeTestRule.onAllNodes(isToggleable()).assertCountEquals(14)
    }

    @Test
    @Config(qualifiers = "pt")
    fun securityLabelsDoNotBreakInsideWords() {
        // Arrange
        composeTestRule.setContent {
            Box(Modifier.width(180.dp)) {
                FilterScreen(ssidAdapter, wiFiBandAdapter, strengthAdapter, securityAdapter)
            }
        }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        listOf("Nenhuma", "WPS", "WEP", "WPA", WPA2, WPA3).forEach { text ->
            composeTestRule
                .onNodeWithText(text)
                .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        }
        // Assert
        assertThat(textLayoutResults).hasSize(6)
        assertThat(textLayoutResults.map { it.lineCount }).containsOnly(1)
    }

    @Test
    fun filterScreenWithoutWiFiBand() {
        // Act
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Assert
        composeTestRule.onNodeWithText(WI_FI_BAND).assertDoesNotExist()
        composeTestRule.onNodeWithText(BAND_5_GHZ).assertDoesNotExist()
        composeTestRule.onAllNodes(isToggleable()).assertCountEquals(11)
    }

    @Test
    fun ssidInputUpdatesSelections() {
        // Arrange
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement(" ABS   ADF ")
        composeTestRule.waitForIdle()
        // Assert
        assertThat(ssidAdapter.selections).containsExactly("ABS", "ADF")
    }

    @Test
    fun ssidInputStopsAtMaxLength() {
        // Arrange
        val ssidAdapter = SSIDAdapter(setOf("A".repeat(25)))
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("B")
        // Assert
        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("A".repeat(25))
    }

    @Test
    fun ssidInputKeepsFirstCharactersWhenTextIsTooLong() {
        // Arrange
        val ssidAdapter = SSIDAdapter(setOf())
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("abcdefghijklmnopqrstuvwxyz0123")
        // Assert
        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("abcdefghijklmnopqrstuvwxy")
    }

    @Test
    fun wiFiBandClickTogglesSelection() {
        // Arrange
        composeTestRule.setContent { FilterScreen(ssidAdapter, wiFiBandAdapter, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNodeWithText(BAND_5_GHZ).performClick()
        // Assert
        composeTestRule.onNodeWithText(BAND_5_GHZ).assertIsOff()
        assertThat(wiFiBandAdapter.selections).containsExactlyInAnyOrder(WiFiBand.GHZ2, WiFiBand.GHZ6)
    }

    @Test
    fun strengthClickTogglesSelection() {
        // Arrange
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        val strengthTwo = composeTestRule.onAllNodes(isToggleable())[Strength.TWO.ordinal]
        // Act
        strengthTwo.performClick()
        // Assert
        strengthTwo.assertIsOff()
        assertThat(strengthAdapter.selections).doesNotContain(Strength.TWO).hasSize(4)
    }

    @Test
    fun securityClickTogglesSelection() {
        // Arrange
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNodeWithText(WPA2).performClick()
        // Assert
        composeTestRule.onNodeWithText(WPA2).assertIsOff()
        assertThat(securityAdapter.selections).doesNotContain(Security.WPA2).hasSize(5)
    }

    @Test
    fun lastSelectionStaysSelected() {
        // Arrange
        val securityAdapter = SecurityAdapter(setOf(Security.WPA3))
        composeTestRule.setContent { FilterScreen(ssidAdapter, null, strengthAdapter, securityAdapter) }
        // Act
        composeTestRule.onNodeWithText(WPA3).performClick()
        // Assert
        composeTestRule.onNodeWithText(WPA3).assertIsOn()
        composeTestRule.onNodeWithText(WPA2).assertIsOff()
        assertThat(securityAdapter.selections).containsExactly(Security.WPA3)
    }

    @Test
    fun filterScreenPreview() {
        // Act
        composeTestRule.setContent { FilterScreenPreview() }
        // Assert
        composeTestRule.onNodeWithText(SIGNAL_STRENGTH).assertIsDisplayed()
    }
}
