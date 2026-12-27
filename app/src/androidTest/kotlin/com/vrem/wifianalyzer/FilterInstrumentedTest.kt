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

import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.closeSoftKeyboard

private const val CLOSE = "Close"

class FilterInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        verifyDialogAndReset()
        verifyWifiBandFilter()
        verifySsidFilter()
        verifyApplyAndResetWhilePaused()
    }

    private fun verifyDialogAndReset() {
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNode(inDialog(FILTER)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Wi-Fi Band").assertIsDisplayed()
        composeTestRule.onNodeWithText("Security").assertIsDisplayed()
        composeTestRule.onNodeWithText(RESET).performClick()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    private fun verifyWifiBandFilter() {
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNode(inDialog(FILTER)).assertIsDisplayed()
        composeTestRule.onNodeWithText("5 GHz").performClick()
        composeTestRule.onNodeWithText(CLOSE).performClick()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    private fun verifySsidFilter() {
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("test")
        closeSoftKeyboard()
        pauseShort()
        composeTestRule.onNodeWithText(CLOSE).performClick()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNodeWithText(RESET).performClick()
    }

    private fun verifyApplyAndResetWhilePaused() {
        composeTestRule.onNodeWithContentDescription(PAUSE).performClick()
        composeTestRule.onNodeWithContentDescription(PLAY).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput(UNMATCHED_SSID)
        closeSoftKeyboard()
        composeTestRule.onNodeWithText(APPLY).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onAllNodes(accessPointRow()).assertCountEquals(0)
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNodeWithText(RESET).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onAllNodes(accessPointRow()).onFirst().assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(PLAY).performClick()
        composeTestRule.onNodeWithContentDescription(PAUSE).assertIsDisplayed()
    }

    private fun inDialog(text: String) = hasText(text) and hasAnyAncestor(isDialog())

    private fun accessPointRow() = hasClickAction() and hasAnyAncestor(hasScrollAction() and !inDrawer)
}
