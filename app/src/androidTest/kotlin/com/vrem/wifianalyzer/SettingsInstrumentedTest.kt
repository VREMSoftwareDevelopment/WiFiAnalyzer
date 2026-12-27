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
package com.vrem.wifianalyzer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.isSelected
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.pressBack
import org.assertj.core.api.Assertions.assertThat

private const val SETTINGS = "Settings"
private const val CONNECTION_DISPLAY = "Connection Display"
private val CONNECTION_DISPLAY_CHOICES = listOf("Complete", "Compact", "Hide")
private const val COUNTRY = "Country"
private const val MATCHING_COUNTRY = "Canada"

class SettingsInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.selectMenuItem(SETTINGS)
        verifySettings()
        verifyConnectionDisplayStaysOnSettings()
        verifyCountrySearch()
        pressBack()
    }

    private fun verifySettings() {
        listOf(
            "Scan Interval",
            "Sort Access Points By",
            "Group Access Points By",
            CONNECTION_DISPLAY,
            "Access Point Display",
            "Graph Maximum Signal Strength",
            "Theme",
            "Keep screen on",
            COUNTRY,
            "Language",
            "Reset",
        ).forEach { composeTestRule.scrollToAndVerify(it) }
    }

    private fun verifyConnectionDisplayStaysOnSettings() {
        composeTestRule.scrollToAndVerify(CONNECTION_DISPLAY)
        composeTestRule.onNodeWithText(CONNECTION_DISPLAY).performClick()
        composeTestRule.waitForIdle()
        val original = CONNECTION_DISPLAY_CHOICES.first { composeTestRule.isChoiceSelected(it) }
        composeTestRule.selectChoice(CONNECTION_DISPLAY_CHOICES.first { it != original })
        composeTestRule.verifyToolbarTitle(SETTINGS)
        composeTestRule.onNodeWithText(CONNECTION_DISPLAY).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.selectChoice(original)
        composeTestRule.verifyToolbarTitle(SETTINGS)
    }

    private fun ComposeTestRule.isChoiceSelected(text: String): Boolean =
        onAllNodes(isSelectable() and isSelected() and hasText(text)).fetchSemanticsNodes().isNotEmpty()

    private fun ComposeTestRule.selectChoice(text: String) {
        onNode(isSelectable() and hasText(text)).performClick()
        waitForIdle()
    }

    private fun verifyCountrySearch() {
        composeTestRule.scrollToAndVerify(COUNTRY)
        composeTestRule.onNodeWithText(COUNTRY).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput(MATCHING_COUNTRY)
        closeSoftKeyboard()
        composeTestRule.onNode(isSelectable() and hasText(MATCHING_COUNTRY)).assertIsDisplayed()
        assertThat(composeTestRule.onAllNodes(isSelectable() and !inDrawer).fetchSemanticsNodes()).hasSize(1)
        pressBack()
    }
}
