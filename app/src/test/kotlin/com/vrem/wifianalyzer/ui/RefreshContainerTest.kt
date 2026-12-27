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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RefreshContainerTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val content = "content"
    private var refreshCount = 0

    @Test
    fun refreshContainerShowsContent() {
        // Act
        setContent()
        // Assert
        composeTestRule.onNodeWithText(content).assertIsDisplayed()
    }

    @Test
    fun refreshContainerRefresh() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(content).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isEqualTo(1)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun refreshContainerRefreshDisabledOnAndroidP() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(content).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isZero
    }

    private fun setContent() {
        composeTestRule.setContent {
            RefreshContainer(onRefresh = { refreshCount++ }, Modifier.fillMaxSize()) {
                Text(content, Modifier.fillMaxSize().verticalScroll(rememberScrollState()))
            }
        }
    }
}
