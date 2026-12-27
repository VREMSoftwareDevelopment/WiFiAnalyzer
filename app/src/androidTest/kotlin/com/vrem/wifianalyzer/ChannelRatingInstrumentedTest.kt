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
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import com.vrem.wifianalyzer.wifi.channelrating.CHANNEL_RATING_LIST

private const val CHANNEL_RATING = "Channel Rating"

class ChannelRatingInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.navigateToBottomNav(CHANNEL_RATING)
        composeTestRule.verifyToolbarTitle(CHANNEL_RATING)
        verifyChannelListDisplayed()
        verifyBestChannels()
        composeTestRule.verifyCurrentConnectionDisplayed()
    }

    private fun verifyChannelListDisplayed() {
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).assertIsDisplayed()
    }

    private fun verifyBestChannels() {
        composeTestRule.onNodeWithText("Best Channels:").assertIsDisplayed()
    }
}
