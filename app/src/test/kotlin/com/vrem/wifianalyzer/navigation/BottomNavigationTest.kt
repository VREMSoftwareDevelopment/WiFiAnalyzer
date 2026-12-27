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
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsNotSelected
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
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

private const val ACCESS_POINTS = "Access Points"
private const val CHANNEL_GRAPH = "Channel Graph"
private const val CHANNEL_RATING = "Channel Rating"
private const val TIME_GRAPH = "Time Graph"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class BottomNavigationTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<NavigationMenu>()

    @Test
    fun bottomNavigation() {
        // Act
        composeTestRule.setContent { BottomNavigation(NavigationMenu.CHANNEL_GRAPH, selected::add) }
        // Assert
        composeTestRule.onNodeWithText(CHANNEL_GRAPH).assertIsDisplayed().assertIsSelected()
        listOf(ACCESS_POINTS, CHANNEL_RATING, TIME_GRAPH).forEach {
            composeTestRule.onNodeWithText(it).assertIsDisplayed().assertIsNotSelected()
        }
    }

    @Test
    fun bottomNavigationHeight() {
        // Act
        composeTestRule.setContent { BottomNavigation(NavigationMenu.ACCESS_POINTS, selected::add) }
        // Assert
        composeTestRule.onRoot().assertHeightIsEqualTo(56.dp)
    }

    @Test
    fun bottomNavigationClearsNavigationBar() {
        // Arrange
        lateinit var view: View
        composeTestRule.setContent {
            view = LocalView.current
            BottomNavigation(NavigationMenu.ACCESS_POINTS, selected::add)
        }
        val insets =
            WindowInsetsCompat
                .Builder()
                .setInsets(WindowInsetsCompat.Type.navigationBars(), Insets.of(0, 0, 0, 48))
                .build()
        // Act
        composeTestRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onRoot().assertHeightIsEqualTo(104.dp)
    }

    @Test
    fun bottomNavigationLabelEllipsized() {
        // Arrange
        composeTestRule.setContent {
            Box(Modifier.width(240.dp)) { BottomNavigation(NavigationMenu.ACCESS_POINTS, selected::add) }
        }
        // Act
        val textLayoutResult = labelTextLayoutResult(CHANNEL_RATING)
        // Assert
        assertThat(textLayoutResult.lineCount).isEqualTo(1)
        assertThat(textLayoutResult.isLineEllipsized(0)).isTrue
    }

    @Test
    @Config(qualifiers = "w360dp")
    fun bottomNavigationLabelsNotEllipsizedOnNarrowPhone() {
        // Arrange
        composeTestRule.setContent {
            WiFiAnalyzerTheme { BottomNavigation(NavigationMenu.CHANNEL_RATING, selected::add) }
        }
        // Act
        val actual =
            listOf(ACCESS_POINTS, CHANNEL_RATING, CHANNEL_GRAPH, TIME_GRAPH).map {
                labelTextLayoutResult(it).isLineEllipsized(0)
            }
        // Assert
        assertThat(actual).containsExactly(false, false, false, false)
    }

    @Test
    fun bottomNavigationLabelBoldOnlyWhenSelected() {
        // Arrange
        composeTestRule.setContent {
            WiFiAnalyzerTheme { BottomNavigation(NavigationMenu.CHANNEL_GRAPH, selected::add) }
        }
        // Act
        val actual =
            listOf(CHANNEL_GRAPH, TIME_GRAPH).map { labelTextLayoutResult(it).layoutInput.style.fontWeight }
        // Assert
        assertThat(actual).containsExactly(FontWeight.Bold, null)
    }

    @Test
    fun bottomNavigationSelect() {
        // Arrange
        composeTestRule.setContent { BottomNavigation(NavigationMenu.ACCESS_POINTS, selected::add) }
        // Act
        composeTestRule.onNodeWithText(TIME_GRAPH).performClick()
        // Assert
        assertThat(selected).containsExactly(NavigationMenu.TIME_GRAPH)
    }

    @Test
    fun bottomNavigationHidden() {
        // Act
        composeTestRule.setContent { BottomNavigation(NavigationMenu.VENDORS, selected::add) }
        // Assert
        composeTestRule.onNodeWithText(ACCESS_POINTS).assertDoesNotExist()
    }

    @Test
    fun bottomNavigationPreview() {
        // Arrange
        composeTestRule.setContent { BottomNavigationPreview() }
        // Act
        composeTestRule.onNodeWithText(TIME_GRAPH).performClick()
        // Assert
        composeTestRule.onNodeWithText(CHANNEL_RATING).assertIsDisplayed().assertIsSelected()
    }

    private fun labelTextLayoutResult(label: String): TextLayoutResult {
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        composeTestRule
            .onNodeWithText(label, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        return textLayoutResults.single()
    }
}
