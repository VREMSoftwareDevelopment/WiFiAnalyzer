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

import androidx.appcompat.app.AppCompatDelegate
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.assertj.core.api.Assertions.assertThat

private const val SETTINGS = "Settings"

private const val THEME = "Theme"

class ThemeInstrumentedTest(
    private val composeTestRule: ComposeTestRule,
) : Runnable {
    override fun run() {
        listOf(
            "Light" to AppCompatDelegate.MODE_NIGHT_NO,
            "System" to AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM,
            "Black" to AppCompatDelegate.MODE_NIGHT_YES,
            "Dark" to AppCompatDelegate.MODE_NIGHT_YES,
        ).forEach { (themeName, expectedNightMode) ->
            changeThemeAndVerify(themeName, expectedNightMode)
        }
    }

    private fun changeThemeAndVerify(
        themeName: String,
        expectedNightMode: Int,
    ) {
        navigateToTheme()
        verifyThemeNotSelected(themeName)
        selectTheme(themeName)
        pauseShort()
        navigateToTheme()
        verifyThemeSelected(themeName)
        verifyNightMode(themeName, expectedNightMode)
    }

    private fun verifyThemeNotSelected(themeName: String) {
        composeTestRule.onNodeWithText(themeName).assertDoesNotExist()
    }

    private fun selectTheme(themeName: String) {
        composeTestRule.onNodeWithText(THEME).performClick()
        composeTestRule.onNodeWithText(themeName).assertIsDisplayed()
        composeTestRule.onNodeWithText(themeName).performClick()
    }

    private fun verifyThemeSelected(themeName: String) {
        composeTestRule.onNodeWithText(themeName).assertIsDisplayed()
    }

    private fun verifyNightMode(
        themeName: String,
        expectedNightMode: Int,
    ) {
        assertThat(AppCompatDelegate.getDefaultNightMode())
            .withFailMessage("Theme %s should set night mode to %s", themeName, expectedNightMode)
            .isEqualTo(expectedNightMode)
    }

    private fun navigateToTheme() {
        composeTestRule.selectMenuItem(SETTINGS)
        composeTestRule.scrollToAndVerify(THEME)
    }
}
