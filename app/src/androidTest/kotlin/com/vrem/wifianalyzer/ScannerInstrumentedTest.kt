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
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.performClick

class ScannerInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        verifyPauseResumeToggle()
        verifyPausedStateHolds()
    }

    private fun verifyPauseResumeToggle() {
        toggle(PAUSE, PLAY)
        toggle(PLAY, PAUSE)
    }

    private fun verifyPausedStateHolds() {
        toggle(PAUSE, PLAY)
        pauseShort()
        toggle(PLAY, PAUSE)
    }

    private fun toggle(
        from: String,
        to: String,
    ) {
        composeTestRule.onNodeWithContentDescription(from).assertIsDisplayed().performClick()
        composeTestRule.onNodeWithContentDescription(to).assertIsDisplayed()
    }
}
