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
package com.vrem.wifianalyzer.permission

import android.os.Build
import androidx.activity.result.ActivityResultLauncher
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDirection
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CANCEL = "Cancel"
private const val DISMISS = "Dismiss"
private const val OK = "OK"
private const val PERMISSION_MESSAGE = "location permissions are required"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class PermissionDialogTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val permissionLauncher: ActivityResultLauncher<String> = mock()
    private var cancelCount = 0
    private val fixture = PermissionRequest(permissionLauncher, onCancel = { cancelCount++ })
    private val selected = mutableListOf<String>()

    @After
    fun tearDown() {
        verifyNoMoreInteractions(permissionLauncher)
    }

    @Test
    fun visible() {
        // Act
        val actual = fixture.visible().value
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun show() {
        // Act
        fixture.show()
        // Assert
        assertThat(fixture.visible().value).isTrue
    }

    @Test
    fun dismiss() {
        // Arrange
        fixture.show()
        // Act
        fixture.dismiss()
        // Assert
        assertThat(fixture.visible().value).isFalse
        assertThat(cancelCount).isZero
    }

    @Test
    fun confirm() {
        // Arrange
        fixture.show()
        // Act
        fixture.confirm()
        // Assert
        assertThat(fixture.visible().value).isFalse
        assertThat(cancelCount).isZero
        verify(permissionLauncher).launch(LOCATION_PERMISSION)
    }

    @Test
    fun cancel() {
        // Arrange
        fixture.show()
        // Act
        fixture.cancel()
        // Assert
        assertThat(fixture.visible().value).isFalse
        assertThat(cancelCount).isEqualTo(1)
    }

    @Test
    fun permissionDialog() {
        // Act
        setPermissionDialog()
        // Assert
        listOf("WiFiAnalyzer (open-source)", OK, CANCEL)
            .forEach { composeTestRule.onNodeWithText(it).assertExists() }
        listOf("Wi-Fi scan throttling", PERMISSION_MESSAGE, "Location services", "#faq")
            .forEach { composeTestRule.onNodeWithText(it, substring = true).assertExists() }
    }

    @Test
    fun permissionDialogConfirm() {
        // Arrange
        setPermissionDialog()
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        assertThat(selected).containsExactly(OK)
    }

    @Test
    fun permissionDialogCancel() {
        // Arrange
        setPermissionDialog()
        // Act
        composeTestRule.onNodeWithText(CANCEL).performClick()
        // Assert
        assertThat(selected).containsExactly(CANCEL)
    }

    @Test
    fun permissionDialogBackDismisses() {
        // Arrange
        setPermissionDialog()
        // Act
        Espresso.pressBack()
        // Assert
        assertThat(selected).containsExactly(DISMISS)
    }

    @Test
    fun permissionDialogTextDirectionIsContent() {
        // Arrange
        setPermissionDialog()
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(PERMISSION_MESSAGE, substring = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.textDirection).isEqualTo(TextDirection.Content)
    }

    private fun setPermissionDialog() {
        composeTestRule.setContent {
            WiFiAnalyzerTheme {
                PermissionDialog(
                    onConfirm = { selected.add(OK) },
                    onCancel = { selected.add(CANCEL) },
                    onDismiss = { selected.add(DISMISS) },
                )
            }
        }
    }
}
