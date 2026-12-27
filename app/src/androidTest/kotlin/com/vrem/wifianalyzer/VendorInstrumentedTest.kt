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
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.performTextClearance
import androidx.compose.ui.test.performTextReplacement
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.espresso.Espresso.pressBack
import com.vrem.wifianalyzer.vendor.VENDOR_ROW
import org.assertj.core.api.Assertions.assertThat

class VendorInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        composeTestRule.selectMenuItem("Vendors")
        verifySearchField()
        val totalCount = getListCount()
        verifySearch(totalCount)
        verifyClearSearch(totalCount)
        pressBack()
    }

    private fun verifySearchField() {
        composeTestRule.onNode(hasSetTextAction()).assertIsDisplayed()
    }

    private fun verifySearch(totalCount: Int) {
        composeTestRule.onNode(hasSetTextAction()).performTextReplacement("CISCO")
        closeSoftKeyboard()
        pauseShort()
        val filteredCount = getListCount()
        assertThat(filteredCount)
            .withFailMessage("Filtered count ($filteredCount) should be less than initial count ($totalCount)")
            .isLessThan(totalCount)
    }

    private fun verifyClearSearch(totalCount: Int) {
        composeTestRule.onNode(hasSetTextAction()).performTextClearance()
        closeSoftKeyboard()
        pauseShort()
        val restoredCount = getListCount()
        assertThat(restoredCount)
            .withFailMessage("Restored count ($restoredCount) should equal initial count ($totalCount)")
            .isEqualTo(totalCount)
    }

    private fun getListCount(): Int = composeTestRule.onAllNodesWithTag(VENDOR_ROW).fetchSemanticsNodes().size
}
