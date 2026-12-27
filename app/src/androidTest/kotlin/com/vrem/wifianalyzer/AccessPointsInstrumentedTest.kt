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

import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown

class AccessPointsInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.verifyToolbarTitle("Access Points")
        verifyListDisplayed()
        composeTestRule.verifyCurrentConnectionDisplayed()
        verifySwipeRefresh()
        verifyAccessPointPopup()
    }

    private fun verifyListDisplayed() {
        composeTestRule.onNode(hasScrollAction() and !inDrawer).assertIsDisplayed()
    }

    private fun verifySwipeRefresh() {
        composeTestRule.onNode(hasScrollAction() and !inDrawer).performTouchInput { swipeDown() }
        pauseShort()
        composeTestRule.onNode(hasScrollAction() and !inDrawer).assertIsDisplayed()
    }

    private fun verifyAccessPointPopup() {
        composeTestRule
            .onAllNodes(hasClickAction() and SemanticsMatcher.keyIsDefined(SemanticsProperties.Text))
            .onFirst()
            .performClick()
        composeTestRule.waitForIdle()
        composeTestRule.dismissPopup()
    }
}
