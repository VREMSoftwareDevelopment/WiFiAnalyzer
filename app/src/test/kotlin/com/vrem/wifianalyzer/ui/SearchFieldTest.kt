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
package com.vrem.wifianalyzer.ui

import android.os.Build
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CLEAR_QUERY = "Clear query"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SearchFieldTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun searchField() {
        // Act
        composeTestRule.setContent {
            SearchField(rememberTextFieldState(), R.string.vendor_search_hint, KeyboardCapitalization.None)
        }
        // Assert
        composeTestRule.onNodeWithText("00:0C:41 CISCO").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).assertDoesNotExist()
    }

    @Test
    fun searchFieldClear() {
        // Arrange
        composeTestRule.setContent {
            SearchField(rememberTextFieldState(), R.string.vendor_search_hint, KeyboardCapitalization.None)
        }
        composeTestRule.onNode(hasSetTextAction()).performTextInput("CISCO")
        // Act
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).performClick()
        // Assert
        composeTestRule.onNode(hasSetTextAction()).assertTextEquals("00:0C:41 CISCO", "")
        composeTestRule.onNodeWithContentDescription(CLEAR_QUERY).assertDoesNotExist()
    }
}
