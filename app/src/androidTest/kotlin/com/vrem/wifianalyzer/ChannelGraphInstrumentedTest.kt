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

import androidx.compose.ui.test.junit4.ComposeTestRule

private const val CHANNEL_GRAPH = "Channel Graph"

class ChannelGraphInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.navigateToBottomNav(CHANNEL_GRAPH)
        composeTestRule.verifyToolbarTitle(CHANNEL_GRAPH)
        composeTestRule.verifyGraphDisplayed()
        composeTestRule.verifyCurrentConnectionDisplayed()
        verifyGraphPopup()
    }

    private fun verifyGraphPopup() {
        composeTestRule.clickGraphAt(0.49f)
        composeTestRule.waitForIdle()
        composeTestRule.dismissPopup()
    }
}
