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
import android.view.View
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDirection
import androidx.core.view.drawToBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val MESSAGE = "Message"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class MessageSnackbarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val fixture = MessageRequest()
    private var dismissCount = 0

    @Test
    fun snackbarShowsMessage() {
        // Act
        composeTestRule.setContent { MessageSnackbar(MESSAGE) { dismissCount++ } }
        // Assert
        composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed()
        composeTestRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)).assertExists()
        assertThat(dismissCount).isEqualTo(0)
    }

    @Test
    fun snackbarDismissesAfterShown() {
        // Arrange
        composeTestRule.setContent { MessageSnackbar(MESSAGE) { dismissCount++ } }
        // Act
        composeTestRule.mainClock.advanceTimeBy(5000)
        // Assert
        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun snackbarNotShownWithoutMessage() {
        // Act
        composeTestRule.setContent { MessageSnackbar(null) { dismissCount++ } }
        // Assert
        composeTestRule.onNode(SemanticsMatcher.keyIsDefined(SemanticsProperties.LiveRegion)).assertDoesNotExist()
        assertThat(dismissCount).isEqualTo(0)
    }

    @Test
    fun snackbarTextDirectionIsContent() {
        // Arrange
        composeTestRule.setContent { WiFiAnalyzerTheme { MessageSnackbar(MESSAGE) { dismissCount++ } } }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(MESSAGE)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.textDirection).isEqualTo(TextDirection.Content)
    }

    @Test
    fun snackbarColors() {
        // Arrange
        lateinit var view: View
        val colorScheme = lightColorScheme(surfaceContainerHigh = Color(0xFF123456), onSurface = Color(0xFF654321))
        composeTestRule.setContent {
            view = LocalView.current
            MaterialTheme(colorScheme) { MessageSnackbar(MESSAGE) { dismissCount++ } }
        }
        // Act
        val actual =
            composeTestRule.runOnIdle {
                view
                    .drawToBitmap()
                    .asImageBitmap()
                    .toPixelMap()
                    .buffer
                    .toSet()
            }
        // Assert
        assertThat(actual).contains(0xFF123456.toInt(), 0xFF654321.toInt())
    }

    @Test
    fun messageSnackbarPreview() {
        // Act
        composeTestRule.setContent { MessageSnackbarPreview() }
        // Assert
        composeTestRule.onNodeWithText("Export failed").assertIsDisplayed()
    }

    @Test
    fun message() {
        // Act
        val actual = fixture.message().value
        // Assert
        assertThat(actual).isNull()
    }

    @Test
    fun show() {
        // Act
        fixture.show(MESSAGE)
        // Assert
        assertThat(fixture.message().value).isEqualTo(MESSAGE)
    }

    @Test
    fun showThrowable() {
        // Act
        fixture.show(RuntimeException("error"))
        // Assert
        assertThat(fixture.message().value).isEqualTo("error")
    }

    @Test
    fun showThrowableWithoutMessage() {
        // Act
        fixture.show(RuntimeException())
        // Assert
        assertThat(fixture.message().value).isEqualTo("java.lang.RuntimeException")
    }

    @Test
    fun dismiss() {
        // Arrange
        fixture.show(MESSAGE)
        // Act
        fixture.dismiss()
        // Assert
        assertThat(fixture.message().value).isNull()
    }
}
