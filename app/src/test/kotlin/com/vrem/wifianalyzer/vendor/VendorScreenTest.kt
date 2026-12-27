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
package com.vrem.wifianalyzer.vendor

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CLEAR_QUERY = "Clear query"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class VendorScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val cisco = "CISCO SYSTEMS INC"
    private val aruba = "ARUBA NETWORKS"
    private val macAddresses = mapOf(cisco to listOf("00:00:0C", "00:01:42"), aruba to listOf("00:0B:86"))
    private val vendors = mapOf("" to listOf(aruba, cisco), "CISCO" to listOf(cisco), "NONE" to listOf())

    @Test
    fun vendorScreen() {
        // Act
        composeTestRule.setContent { VendorScreen(vendors::getValue, macAddresses::getValue) }
        // Assert
        listOf(cisco, "00:00:0C, 00:01:42", aruba, "00:0B:86").forEach { text ->
            composeTestRule.onNodeWithText(text).assertIsDisplayed()
        }
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).assertDoesNotExist()
        assertThat(composeTestRule.onAllNodesWithTag(VENDOR_ROW).fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun vendorScreenSearch() {
        // Arrange
        composeTestRule.setContent { VendorScreen(vendors::getValue, macAddresses::getValue) }
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("  CISCO  ")
        // Assert
        composeTestRule.onNodeWithText(cisco).assertIsDisplayed()
        composeTestRule.onNodeWithText(aruba).assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).assertIsDisplayed()
    }

    @Test
    fun vendorScreenClearSearch() {
        // Arrange
        composeTestRule.setContent { VendorScreen(vendors::getValue, macAddresses::getValue) }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("CISCO")
        // Act
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).performClick()
        // Assert
        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("00:0C:41 CISCO", "")
        composeTestRule.onNodeWithText(aruba).assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).assertDoesNotExist()
    }

    @Test
    fun vendorScreenNoData() {
        // Arrange
        composeTestRule.setContent { VendorScreen(vendors::getValue, macAddresses::getValue) }
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("NONE")
        // Assert
        composeTestRule.onNodeWithText("No Data").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithTag(VENDOR_ROW).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun vendorScreenPreview() {
        // Act
        composeTestRule.setContent { VendorScreenPreview() }
        // Assert
        composeTestRule.onNodeWithText("CISCO MERAKI").assertIsDisplayed()
    }
}
