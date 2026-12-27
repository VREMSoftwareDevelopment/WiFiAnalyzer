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
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.width
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.rememberDrawerState
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.InputMode
import androidx.compose.ui.input.InputModeManager
import androidx.compose.ui.platform.LocalInputModeManager
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsFocused
import androidx.compose.ui.test.assertIsNotFocused
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.assertTopPositionInRootIsEqualTo
import androidx.compose.ui.test.assertWidthIsEqualTo
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.requestFocus
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.test.ext.junit.runners.AndroidJUnit4
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val ABOUT = "About"
private const val ACCESS_POINTS = "Access Points"
private const val AVAILABLE_CHANNELS = "Available Channels"
private const val CHANNEL_RATING = "Channel Rating"
private const val TIME_GRAPH = "Time Graph"
private const val VENDORS = "Vendors"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class NavigationDrawerTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<NavigationMenu>()
    private lateinit var inputModeManager: InputModeManager
    private lateinit var view: View

    @Test
    fun navigationDrawerShowsHeader() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        composeTestRule.onNodeWithText("WiFiAnalyzer (open-source)").assertIsDisplayed()
    }

    @Test
    fun navigationDrawerShowsEveryMenuAndMarksTheCurrentOne() {
        // Act
        setContent(NavigationMenu.CHANNEL_GRAPH)
        // Assert
        drawerItem("Channel Graph").assertIsSelected()
        listOf(
            ACCESS_POINTS,
            CHANNEL_RATING,
            TIME_GRAPH,
            "Export",
            AVAILABLE_CHANNELS,
            VENDORS,
            "Settings",
            ABOUT,
        ).forEach {
            drawerItem(it).performScrollTo().assertIsNotSelected()
        }
    }

    @Test
    fun navigationDrawerItemHeight() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        drawerItem(VENDORS).assertHeightIsEqualTo(48.dp)
    }

    @Test
    @Config(qualifiers = "w411dp-h891dp")
    fun navigationDrawerWidth() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        composeTestRule.onRoot().assertWidthIsEqualTo(280.dp)
    }

    @Test
    @Config(qualifiers = "w320dp-h640dp")
    fun navigationDrawerLeavesScrimMarginOnNarrowWindow() {
        // Act
        setContent(NavigationMenu.ACCESS_POINTS)
        // Assert
        composeTestRule.onRoot().assertWidthIsEqualTo(256.dp)
    }

    @Test
    fun navigationDrawerClearsDisplayCutoutAndExtendsBehindStatusBar() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        val insets =
            WindowInsetsCompat
                .Builder()
                .setInsets(WindowInsetsCompat.Type.statusBars(), Insets.of(0, 24, 0, 0))
                .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(100, 0, 0, 0))
                .build()
        // Act
        composeTestRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        composeTestRule.waitForIdle()
        // Assert
        drawerItem(ACCESS_POINTS).assertLeftPositionInRootIsEqualTo(100.dp)
        drawerItem(ACCESS_POINTS).assertTopPositionInRootIsEqualTo(110.dp)
    }

    @Test
    fun navigationDrawerLabelEllipsized() {
        // Arrange
        composeTestRule.setContent {
            Box(Modifier.width(150.dp)) {
                NavigationDrawer(rememberDrawerState(DrawerValue.Open), NavigationMenu.ACCESS_POINTS, selected::add)
            }
        }
        // Act
        val actual = textLayoutResult(AVAILABLE_CHANNELS)
        // Assert
        assertThat(actual.lineCount).isEqualTo(1)
        assertThat(actual.isLineEllipsized(0)).isTrue
    }

    @Test
    fun navigationDrawerSelects() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS)
        // Act
        drawerItem(ABOUT).performScrollTo().performClick()
        // Assert
        assertThat(selected).containsExactly(NavigationMenu.ABOUT)
    }

    @Test
    fun navigationDrawerSelectedLabelIsBold() {
        // Arrange
        setContent(NavigationMenu.CHANNEL_RATING)
        // Act
        val actualSelected = fontWeight(CHANNEL_RATING)
        val actualNotSelected = fontWeight(TIME_GRAPH)
        // Assert
        assertThat(actualSelected).isEqualTo(FontWeight.Bold)
        assertThat(actualNotSelected).isNotEqualTo(FontWeight.Bold)
    }

    @Test
    fun closedDrawerRowDoesNotTakeFocus() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS, DrawerValue.Closed)
        // Act
        requestFocus(VENDORS)
        // Assert
        drawerItem(VENDORS).assertIsNotFocused()
    }

    @Test
    fun openDrawerRowTakesFocus() {
        // Arrange
        setContent(NavigationMenu.ACCESS_POINTS, DrawerValue.Open)
        // Act
        requestFocus(VENDORS)
        // Assert
        drawerItem(VENDORS).assertIsFocused()
    }

    @Test
    fun navigationDrawerPreview() {
        // Act
        composeTestRule.setContent { NavigationDrawerPreview() }
        // Assert
        drawerItem(CHANNEL_RATING).assertIsSelected()
    }

    private fun setContent(
        navigationMenu: NavigationMenu,
        drawerValue: DrawerValue = DrawerValue.Open,
    ) {
        composeTestRule.setContent {
            inputModeManager = LocalInputModeManager.current
            view = LocalView.current
            NavigationDrawer(rememberDrawerState(drawerValue), navigationMenu, selected::add)
        }
    }

    private fun drawerItem(text: String): SemanticsNodeInteraction =
        composeTestRule.onNode(hasClickAction() and hasText(text))

    private fun requestFocus(text: String) {
        composeTestRule.runOnIdle { inputModeManager.requestInputMode(InputMode.Keyboard) }
        drawerItem(text).requestFocus()
        composeTestRule.waitForIdle()
    }

    private fun fontWeight(text: String): FontWeight? = textLayoutResult(text).layoutInput.style.fontWeight

    private fun textLayoutResult(text: String): TextLayoutResult {
        val results = mutableListOf<TextLayoutResult>()
        composeTestRule
            .onNodeWithText(text)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(results) }
        return results.first()
    }
}
