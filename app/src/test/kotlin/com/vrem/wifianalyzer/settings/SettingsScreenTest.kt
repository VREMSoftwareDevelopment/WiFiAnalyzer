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
package com.vrem.wifianalyzer.settings

import android.os.Build
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsOff
import androidx.compose.ui.test.assertIsOn
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isSelectable
import androidx.compose.ui.test.junit4.StateRestorationTester
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextInput
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CACHE_OFF = "Cache off"
private const val CANADA = "Canada"
private const val CANCEL = "Cancel"
private const val CHANNEL = "Channel"
private const val COTE_D_IVOIRE = "Côte d'Ivoire"
private const val COUNTRY = "Country"
private const val GERMANY = "Germany"
private const val KEEP_SCREEN_ON = "Keep screen on"
private const val RESET = "Reset"
private const val RESET_ALL_SETTINGS = "Reset all settings?"
private const val SIGNAL_STRENGTH = "Signal Strength"
private const val SORT_ACCESS_POINTS_BY = "Sort Access Points By"
private const val SSID = "SSID"
private const val THEME = "Theme"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class SettingsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val sortChoices = listOf(Data("0", SIGNAL_STRENGTH), Data("1", SSID), Data("2", CHANNEL))
    private val countryChoices = listOf(Data("CA", CANADA), Data("CI", COTE_D_IVOIRE), Data("DE", GERMANY))
    private var sortBy = "1"
    private var countryCode = "DE"
    private var keepScreenOn = false
    private var cacheOff = true
    private var resets = 0
    private val sortSetting =
        ChoiceSetting(
            R.string.sort_by_title,
            R.drawable.ic_sort,
            R.string.sort_by_summary,
            sortChoices,
            false,
            { sortBy },
            { sortBy = it },
        )
    private val countrySetting =
        ChoiceSetting(
            R.string.country_code_title,
            R.drawable.ic_location_on,
            R.string.country_code_summary,
            countryChoices,
            true,
            { countryCode },
            { countryCode = it },
        )
    private val keepScreenOnSetting =
        SwitchSetting(
            R.string.keep_screen_on_title,
            R.drawable.ic_brightness_low,
            { keepScreenOn },
            { keepScreenOn = it },
        )
    private val cacheOffSetting =
        SwitchSetting(R.string.cache_off_title, R.drawable.ic_history, { cacheOff }, { cacheOff = it })
    private val resetButton = hasText(RESET) and hasAnyAncestor(isDialog())

    @Test
    fun settingsScreen() {
        // Act
        setContent()
        // Assert
        listOf(
            SORT_ACCESS_POINTS_BY,
            SSID,
            KEEP_SCREEN_ON,
            COUNTRY,
            GERMANY,
            RESET,
            "Experimental",
            CACHE_OFF,
        ).forEach { composeTestRule.onNodeWithText(it).performScrollTo().assertIsDisplayed() }
        composeTestRule.onNodeWithText(KEEP_SCREEN_ON).assertIsOff()
        composeTestRule.onNodeWithText(CACHE_OFF).assertIsOn()
    }

    @Test
    fun choiceDialogChecksCurrentValue() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(SORT_ACCESS_POINTS_BY).performClick()
        // Assert
        composeTestRule.onNode(isDialog()).assertIsDisplayed()
        composeTestRule.onNode(isSelectable() and hasText(SSID)).assertIsSelected()
        composeTestRule.onNode(isSelectable() and hasText(CHANNEL)).assertIsNotSelected()
        composeTestRule.onNodeWithText(CANCEL).assertIsDisplayed()
        composeTestRule.onNode(hasSetTextAction()).assertDoesNotExist()
    }

    @Test
    fun choiceDialogSavesSelectionAndCloses() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(SORT_ACCESS_POINTS_BY).performClick()
        // Act
        composeTestRule.onNodeWithText(CHANNEL).performClick()
        // Assert
        assertThat(sortBy).isEqualTo("2")
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onNodeWithText(CHANNEL).assertIsDisplayed()
    }

    @Test
    fun choiceDialogCancelKeepsValue() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(SORT_ACCESS_POINTS_BY).performClick()
        // Act
        composeTestRule.onNodeWithText(CANCEL).performClick()
        // Assert
        assertThat(sortBy).isEqualTo("1")
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun searchChoiceDialogChecksCurrentValue() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Assert
        composeTestRule.onNode(hasSetTextAction()).assertIsDisplayed()
        composeTestRule.onNode(isDialog()).assertIsDisplayed()
        composeTestRule.onNode(isSelectable() and hasText(GERMANY)).assertIsSelected()
        composeTestRule.onNode(isSelectable() and hasText(CANADA)).assertIsNotSelected()
    }

    @Test
    fun searchChoiceDialogOpensAtCurrentValue() {
        // Arrange
        val countries =
            ChoiceSetting(
                R.string.country_code_title,
                R.drawable.ic_location_on,
                R.string.country_code_summary,
                (1..100).map { Data("$it", "Country $it") },
                true,
                { "90" },
                {},
            )
        composeTestRule.setContent { SettingsScreen(listOf(listOf(countries)), listOf(), onReset = {}) }
        // Act
        composeTestRule.onNodeWithText(COUNTRY).performClick()
        // Assert
        composeTestRule.onNode(isSelectable() and hasText("Country 90")).assertIsDisplayed()
    }

    @Test
    fun searchChoiceDialogFiltersIgnoringDiacritics() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("cote")
        // Assert
        composeTestRule.onNodeWithText(COTE_D_IVOIRE).assertIsNotSelected()
        composeTestRule.onNodeWithText(CANADA).assertDoesNotExist()
    }

    @Test
    fun searchChoiceDialogFiltersByCode() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("ca")
        // Assert
        composeTestRule.onNodeWithText(CANADA).assertIsDisplayed()
        composeTestRule.onNodeWithText(COTE_D_IVOIRE).assertDoesNotExist()
    }

    @Test
    fun searchChoiceDialogNoData() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Act
        composeTestRule.onNode(hasSetTextAction()).performTextInput("xyz")
        // Assert
        composeTestRule.onNodeWithText("No Data").assertIsDisplayed()
    }

    @Test
    fun searchChoiceDialogSavesSelectionAndCloses() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Act
        composeTestRule.onNodeWithText(CANADA).performClick()
        // Assert
        assertThat(countryCode).isEqualTo("CA")
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onNodeWithText(CANADA).assertIsDisplayed()
    }

    @Test
    fun searchChoiceDialogCancelKeepsValue() {
        // Arrange
        setContent()
        composeTestRule.onNodeWithText(COUNTRY).performScrollTo().performClick()
        // Act
        composeTestRule.onNodeWithText(CANCEL).performClick()
        // Assert
        assertThat(countryCode).isEqualTo("DE")
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun searchChoiceDialogSurvivesRecreation() {
        // Arrange
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent {
            SettingsScreen(listOf(listOf(countrySetting)), listOf(), onReset = { resets++ })
        }
        composeTestRule.onNodeWithText(COUNTRY).performClick()
        composeTestRule.onNode(hasSetTextAction()).performTextInput("ca")
        // Act
        restorationTester.emulateSavedInstanceStateRestore()
        // Assert
        composeTestRule.onNode(isDialog()).assertIsDisplayed()
        composeTestRule.onNodeWithText(CANADA).assertIsDisplayed()
        composeTestRule.onNodeWithText(COTE_D_IVOIRE).assertDoesNotExist()
    }

    @Test
    fun switchSavesToggle() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(KEEP_SCREEN_ON).performScrollTo().performClick()
        // Assert
        assertThat(keepScreenOn).isTrue
        composeTestRule.onNodeWithText(KEEP_SCREEN_ON).assertIsOn()
    }

    @Test
    fun resetAsksForConfirmation() {
        // Arrange
        setContent()
        // Act
        composeTestRule.onNodeWithText(RESET).performScrollTo().performClick()
        // Assert
        assertThat(resets).isEqualTo(0)
        composeTestRule.onNode(isDialog()).assertIsDisplayed()
        composeTestRule.onNodeWithText(RESET_ALL_SETTINGS).assertIsDisplayed()
        composeTestRule.onNode(resetButton).assertIsDisplayed()
        composeTestRule.onNodeWithText(CANCEL).assertIsDisplayed()
    }

    @Test
    fun resetConfirmedRereadsEverySetting() {
        // Arrange
        setContent()
        sortBy = "0"
        cacheOff = false
        composeTestRule.onNodeWithText(RESET).performScrollTo().performClick()
        // Act
        composeTestRule.onNode(resetButton).performClick()
        // Assert
        assertThat(resets).isEqualTo(1)
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onNodeWithText(SIGNAL_STRENGTH).assertIsDisplayed()
        composeTestRule.onNodeWithText(CACHE_OFF).performScrollTo().assertIsOff()
    }

    @Test
    fun resetCancelChangesNothing() {
        // Arrange
        setContent()
        sortBy = "0"
        composeTestRule.onNodeWithText(RESET).performScrollTo().performClick()
        // Act
        composeTestRule.onNodeWithText(CANCEL).performClick()
        // Assert
        assertThat(resets).isEqualTo(0)
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
        composeTestRule.onNodeWithText(SSID).assertIsDisplayed()
    }

    @Test
    fun resetConfirmationSurvivesRecreation() {
        // Arrange
        val restorationTester = StateRestorationTester(composeTestRule)
        restorationTester.setContent { SettingsScreen(listOf(listOf(sortSetting)), listOf(), onReset = { resets++ }) }
        composeTestRule.onNodeWithText(RESET).performClick()
        // Act
        restorationTester.emulateSavedInstanceStateRestore()
        // Assert
        composeTestRule.onNodeWithText(RESET_ALL_SETTINGS).assertIsDisplayed()
    }

    @Test
    fun settingsScreenPreview() {
        // Arrange
        composeTestRule.setContent { SettingsScreenPreview() }
        // Act
        composeTestRule.onNodeWithText(THEME).performClick()
        composeTestRule.onNodeWithText("Light").performClick()
        listOf(KEEP_SCREEN_ON, RESET).forEach {
            composeTestRule.onNodeWithText(it).performScrollTo().performClick()
        }
        composeTestRule.onNode(resetButton).performClick()
        composeTestRule.onNodeWithText(CACHE_OFF).performScrollTo().performClick()
        // Assert
        composeTestRule.onNodeWithText(THEME).assertIsDisplayed()
        composeTestRule.onNodeWithText("Dark").assertIsDisplayed()
    }

    private fun setContent() {
        composeTestRule.setContent {
            SettingsScreen(
                listOf(listOf(sortSetting, keepScreenOnSetting), listOf(countrySetting)),
                listOf(cacheOffSetting),
                onReset = { resets++ },
            )
        }
    }
}
