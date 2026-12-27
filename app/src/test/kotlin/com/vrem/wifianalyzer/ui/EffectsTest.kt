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
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.mock
import org.mockito.kotlin.never
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class EffectsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val action: () -> Unit = mock()
    private val shown = mutableStateOf(true)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(action)
    }

    @Test
    fun runOnDisposeWaitsForDispose() {
        // Act
        showEffect()
        // Assert
        verify(action, never()).invoke()
    }

    @Test
    fun runOnDisposeRunsActionOnDispose() {
        // Arrange
        showEffect()
        // Act
        shown.value = false
        composeTestRule.waitForIdle()
        // Assert
        verify(action).invoke()
    }

    private fun showEffect() {
        composeTestRule.setContent {
            if (shown.value) {
                DisposableEffect(Unit, effect = runOnDispose(action))
            }
        }
        composeTestRule.waitForIdle()
    }
}
