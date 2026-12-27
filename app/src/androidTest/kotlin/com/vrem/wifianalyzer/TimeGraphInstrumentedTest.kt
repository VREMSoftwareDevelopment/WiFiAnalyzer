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

import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.espresso.Espresso.closeSoftKeyboard

private const val TIME_GRAPH = "Time Graph"
private const val BOTTOM_EDGE_SWEEP_START = 0.10f
private const val BOTTOM_EDGE_SWEEP_STEP = 0.04f
private const val BOTTOM_EDGE_SWEEP_PRESSES = 21

class TimeGraphInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        navigateToTimeGraph()
        composeTestRule.verifyToolbarTitle(TIME_GRAPH)
        composeTestRule.verifyGraphDisplayed()
        composeTestRule.verifyCurrentConnectionDisplayed()
        verifyGraphPopup()
        verifyHiddenAccessPointIsNotPressable()
    }

    private fun navigateToTimeGraph() {
        composeTestRule.navigateToBottomNav(TIME_GRAPH)
        pauseLong()
    }

    private fun verifyGraphPopup() {
        composeTestRule.clickGraphAt(0.15f)
        composeTestRule.waitForIdle()
        composeTestRule.dismissPopup()
    }

    private fun verifyHiddenAccessPointIsNotPressable() {
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput(UNMATCHED_SSID)
        closeSoftKeyboard()
        composeTestRule.onNodeWithText(APPLY).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        pauseLong()
        repeat(BOTTOM_EDGE_SWEEP_PRESSES) {
            composeTestRule.clickGraphBottomEdgeAt(BOTTOM_EDGE_SWEEP_START + it * BOTTOM_EDGE_SWEEP_STEP)
            composeTestRule.waitForIdle()
            composeTestRule.onNode(isDialog()).assertDoesNotExist()
        }
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        composeTestRule.onNodeWithText(RESET).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }
}
