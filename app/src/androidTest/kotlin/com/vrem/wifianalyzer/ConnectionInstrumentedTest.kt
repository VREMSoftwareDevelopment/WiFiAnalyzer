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
import androidx.compose.ui.test.hasAnySibling
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.performClick

class ConnectionInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.verifyCurrentConnectionDisplayed()
        verifyIpAddressDisplayed()
        verifyConnectionPopup()
    }

    private fun verifyIpAddressDisplayed() {
        val ipv4Pattern = Regex("\\b(?:[0-9]{1,3}\\.){3}[0-9]{1,3}\\b")
        composeTestRule.onNode(hasTextMatching(ipv4Pattern)).assertIsDisplayed()
    }

    private fun verifyConnectionPopup() {
        composeTestRule.onNode(hasClickAction() and hasAnySibling(hasText(CURRENT_CONNECTION))).performClick()
        composeTestRule.waitForIdle()
        composeTestRule.dismissPopup()
    }

    private fun hasTextMatching(regex: Regex): SemanticsMatcher =
        SemanticsMatcher("Text matches $regex") { node ->
            node.config.getOrElse(SemanticsProperties.Text) { listOf() }.any { regex.matches(it.text) }
        }
}
