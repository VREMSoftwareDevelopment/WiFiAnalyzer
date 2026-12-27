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
package com.vrem.wifianalyzer.navigation

import android.os.Build
import android.view.View
import androidx.activity.ComponentActivity
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.Text
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotDisplayed
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.swipeRight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.height
import androidx.compose.ui.unit.width
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val APP_NAME = "WiFiAnalyzer (open-source)"
private const val BAND_6_GHZ = "6 GHz"
private const val CHANNEL_RATING = "Channel Rating"
private const val MESSAGE = "Message"
private const val OPEN_NAVIGATION_DRAWER = "Open navigation drawer"
private const val SCANNING = "Scanning …"
private const val SCREEN = "Screen"
private const val TIME_GRAPH = "Time Graph"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AppFrameTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val selected = mutableListOf<NavigationMenu>()
    private val selectedOptions = mutableListOf<OptionAction>()
    private var backCount = 0
    private var dismissMessageCount = 0
    private lateinit var view: View
    private val inDrawer = hasAnyAncestor(SemanticsMatcher.keyIsDefined(SemanticsProperties.PaneTitle))

    @Test
    fun appFrameShowsToolbarStatusScreenAndBottomNavigation() {
        // Act
        setContent(NavigationMenu.CHANNEL_RATING)
        // Assert
        composeTestRule.onNode(hasText(CHANNEL_RATING) and isHeading()).assertIsDisplayed()
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertIsDisplayed()
        composeTestRule.onNodeWithText(SCANNING).assertIsDisplayed()
        composeTestRule.onNodeWithText(SCREEN).assertIsDisplayed()
        composeTestRule.onNode(hasText(TIME_GRAPH) and !inDrawer).assertIsDisplayed()
    }

    @Test
    fun appFrameHidesStatusWhenMenuHidesIt() {
        // Act
        setContent(NavigationMenu.SETTINGS)
        // Assert
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertDoesNotExist()
        composeTestRule.onNodeWithText(SCANNING).assertDoesNotExist()
        composeTestRule.onNodeWithText(SCREEN).assertIsDisplayed()
    }

    @Test
    fun drawerIsClosedAtStart() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsNotDisplayed()
    }

    @Test
    fun toolbarOpensDrawer() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        // Act
        openDrawer()
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsDisplayed()
    }

    @Test
    fun swipeDoesNotOpenClosedDrawer() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        // Act
        composeTestRule.onRoot().performTouchInput { swipeRight() }
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsNotDisplayed()
    }

    @Test
    fun swipeClosesOpenDrawer() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        openDrawer()
        // Act
        composeTestRule.onRoot().performTouchInput { swipeLeft() }
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsNotDisplayed()
    }

    @Test
    fun drawerItemSelectsAndClosesDrawer() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        openDrawer()
        // Act
        composeTestRule.onNodeWithText("Vendors").performClick()
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsNotDisplayed()
        assertThat(selected).containsExactly(NavigationMenu.VENDORS)
    }

    @Test
    fun bottomNavigationSelects() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        // Act
        composeTestRule.onNode(hasText(TIME_GRAPH) and !inDrawer).performClick()
        // Assert
        assertThat(selected).containsExactly(NavigationMenu.TIME_GRAPH)
    }

    @Test
    fun toolbarSelectsOption() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS, OptionMenuState(filter = FilterOption(false)))
        // Act
        composeTestRule.onNodeWithContentDescription("Filter").performClick()
        // Assert
        assertThat(selectedOptions).containsExactly(OptionAction.FILTER)
    }

    @Test
    fun backOnMainNavigationMenuIsLeftToTheSystem() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        assertThat(composeTestRule.activity.onBackPressedDispatcher.hasEnabledCallbacks()).isFalse
    }

    @Test
    fun backOnOtherMenuCallsOnBack() {
        // Arrange
        setContent(NavigationMenu.SETTINGS)
        // Act
        pressBack()
        // Assert
        assertThat(backCount).isEqualTo(1)
    }

    @Test
    fun backWithDrawerOpenClosesOnlyTheDrawer() {
        // Arrange
        setContent(NavigationMenu.SETTINGS)
        openDrawer()
        // Act
        pressBack()
        // Assert
        composeTestRule.onNodeWithText(APP_NAME).assertIsNotDisplayed()
        assertThat(backCount).isEqualTo(0)
    }

    @Test
    fun toolbarSitsBelowStatusBar() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        val insets =
            WindowInsetsCompat
                .Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 24, 0, 0))
                .build()
        // Act
        composeTestRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).assertTopPositionInRootIsEqualTo(32.dp)
    }

    @Test
    fun screenEndsAboveKeyboard() {
        // Arrange
        setContent(NavigationMenu.SETTINGS)
        // Act
        showKeyboard()
        // Assert
        val rootHeight = composeTestRule.onRoot().getUnclippedBoundsInRoot().height
        assertThat(composeTestRule.onNodeWithText(SCREEN).getUnclippedBoundsInRoot().bottom).isEqualTo(
            rootHeight - 316.dp,
        )
    }

    @Test
    fun screenEndsAboveKeyboardWithBottomNavigation() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        // Act
        showKeyboard()
        // Assert
        val rootHeight = composeTestRule.onRoot().getUnclippedBoundsInRoot().height
        assertThat(composeTestRule.onNodeWithText(SCREEN).getUnclippedBoundsInRoot().bottom).isEqualTo(
            rootHeight - 316.dp,
        )
    }

    @Test
    fun screenFillsFrameWidth() {
        // Act
        setContent(NavigationMenu.SETTINGS)
        // Assert
        val rootWidth = composeTestRule.onRoot().getUnclippedBoundsInRoot().width
        composeTestRule.onNodeWithText(SCREEN).assertWidthIsEqualTo(rootWidth - 32.dp)
    }

    @Test
    fun screenKeepsThemeContentColor() {
        // Arrange
        var actual = Color.Unspecified
        // Act
        composeTestRule.setContent {
            WiFiAnalyzerTheme {
                AppFrame(
                    NavigationMenu.SETTINGS,
                    OptionMenuState(),
                    wiFiStatusHeader = {},
                    warning = {},
                    null,
                    onBack = {},
                    onSelect = {},
                    onSelectOption = {},
                    onSelectWiFiBand = {},
                    onDismissMessage = {},
                ) {
                    actual = LocalContentColor.current
                }
            }
        }
        // Assert
        assertThat(actual).isEqualTo(Color(0x8A000000))
    }

    @Test
    fun snackbarShowsMessageAndDismisses() {
        // Arrange
        setContent(NavigationMenu.SETTINGS, message = MESSAGE)
        // Act
        composeTestRule.onNodeWithText(MESSAGE).assertIsDisplayed()
        composeTestRule.mainClock.advanceTimeBy(5000)
        // Assert
        composeTestRule.onNodeWithText(MESSAGE).assertDoesNotExist()
        assertThat(dismissMessageCount).isEqualTo(1)
    }

    @Test
    fun appFramePreview() {
        // Act
        composeTestRule.setContent { AppFramePreview() }
        // Assert
        composeTestRule.onNode(hasText(CHANNEL_RATING) and isHeading()).assertIsDisplayed()
    }

    private fun setContent(
        navigationMenu: NavigationMenu,
        optionMenuState: OptionMenuState = OptionMenuState(),
        message: String? = null,
    ) {
        composeTestRule.setContent {
            view = LocalView.current
            AppFrame(
                navigationMenu,
                optionMenuState,
                wiFiStatusHeader = { Text(BAND_6_GHZ) },
                warning = { Text(SCANNING) },
                message,
                onBack = { backCount++ },
                onSelect = selected::add,
                onSelectOption = selectedOptions::add,
                onSelectWiFiBand = {},
                onDismissMessage = { dismissMessageCount++ },
            ) {
                Text(SCREEN, Modifier.fillMaxHeight())
            }
        }
    }

    private fun showKeyboard() {
        val insets =
            WindowInsetsCompat
                .Builder()
                .setInsets(WindowInsetsCompat.Type.ime(), Insets.of(0, 0, 0, 300))
                .build()
        composeTestRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        composeTestRule.waitForIdle()
    }

    private fun openDrawer() {
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).performClick()
        composeTestRule.waitForIdle()
    }

    private fun pressBack() {
        composeTestRule.runOnUiThread { composeTestRule.activity.onBackPressedDispatcher.onBackPressed() }
        composeTestRule.waitForIdle()
    }
}
