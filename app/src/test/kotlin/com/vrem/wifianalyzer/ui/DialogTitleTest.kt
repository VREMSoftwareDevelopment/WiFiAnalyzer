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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val APP_FULL_NAME = "WiFiAnalyzer (open-source)"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class DialogTitleTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun dialogTitle() {
        // Act
        composeTestRule.setContent { DialogTitle(R.drawable.ic_app, R.string.app_full_name) }
        // Assert
        composeTestRule.onNodeWithText(APP_FULL_NAME).assertIsDisplayed()
    }

    @Test
    fun dialogTitleEllipsizesOnTwoLines() {
        // Arrange
        composeTestRule.setContent {
            Box(Modifier.width(100.dp)) { DialogTitle(R.drawable.ic_app, R.string.app_full_name) }
        }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(APP_FULL_NAME)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.lineCount).isEqualTo(2)
        assertThat(textLayoutResult.isLineEllipsized(1)).isTrue
    }
}
