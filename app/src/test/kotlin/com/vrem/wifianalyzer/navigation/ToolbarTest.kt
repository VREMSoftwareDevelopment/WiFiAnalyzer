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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertHeightIsEqualTo
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertLeftPositionInRootIsEqualTo
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.graphics.Insets
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.drawToBitmap
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val BAND_2_4_GHZ = "2.4 GHz"
private const val BAND_6_GHZ = "6 GHz"
private const val BAND_BUTTON_5_GHZ = "5\nGHz"
private const val CHANNEL_RATING = "Channel Rating"
private const val FILTER = "Filter"
private const val OPEN_NAVIGATION_DRAWER = "Open navigation drawer"
private const val PAUSE = "Pause"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ToolbarTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val selected = mutableListOf<OptionAction>()
    private val selectedWiFiBands = mutableListOf<WiFiBand>()
    private var drawerOpened = 0
    private val allOptions =
        OptionMenuState(
            WiFiBand.GHZ5,
            ScannerOption(R.drawable.ic_pause, R.string.scanner_pause),
            FilterOption(false),
        )

    @Test
    fun toolbarTitleIsHeading() {
        // Act
        setToolbar(OptionMenuState())
        // Assert
        composeTestRule.onNode(hasText(CHANNEL_RATING) and isHeading()).assertIsDisplayed()
    }

    @Test
    fun toolbarHeight() {
        // Act
        setToolbar(OptionMenuState())
        // Assert
        composeTestRule.onRoot().assertHeightIsEqualTo(56.dp)
    }

    @Test
    fun toolbarTitleStyle() {
        // Arrange
        setToolbar(OptionMenuState())
        // Act
        val actual = textLayoutResult(CHANNEL_RATING).layoutInput.style
        // Assert
        assertThat(actual.fontSize).isEqualTo(20.sp)
        assertThat(actual.fontWeight).isEqualTo(FontWeight.Medium)
    }

    @Test
    fun toolbarTitleEllipsized() {
        // Arrange
        composeTestRule.setContent {
            Box(Modifier.width(160.dp)) {
                Toolbar(
                    R.string.action_channel_rating,
                    OptionMenuState(),
                    onOpenDrawer = {},
                    onSelect = selected::add,
                    onSelectWiFiBand = selectedWiFiBands::add,
                )
            }
        }
        // Act
        val actual = textLayoutResult(CHANNEL_RATING)
        // Assert
        assertThat(actual.lineCount).isEqualTo(1)
        assertThat(actual.isLineEllipsized(0)).isTrue
    }

    @Test
    fun toolbarNavigationIconOpensDrawer() {
        // Arrange
        setToolbar(OptionMenuState())
        // Act
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).performClick()
        // Assert
        assertThat(drawerOpened).isEqualTo(1)
    }

    @Test
    fun toolbarHidesOptionsMissingFromState() {
        // Act
        setToolbar(OptionMenuState())
        // Assert
        composeTestRule.onNodeWithContentDescription(FILTER).assertDoesNotExist()
        composeTestRule.onNodeWithContentDescription(PAUSE).assertDoesNotExist()
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).assertDoesNotExist()
    }

    @Test
    fun toolbarFilterSelects() {
        // Arrange
        setToolbar(allOptions)
        // Act
        composeTestRule.onNodeWithContentDescription(FILTER).performClick()
        // Assert
        assertThat(selected).containsExactly(OptionAction.FILTER)
    }

    @Test
    fun toolbarFilterActiveIsBlue() {
        // Act
        val actual = filterOnlyToolbarPixels(FilterOption(true))
        // Assert
        assertThat(actual).contains(0xFF2196F3.toInt()).doesNotContain(0xFF9E9E9E.toInt())
    }

    @Test
    fun toolbarFilterInactiveIsGrey() {
        // Act
        val actual = filterOnlyToolbarPixels(FilterOption(false))
        // Assert
        assertThat(actual).contains(0xFF9E9E9E.toInt()).doesNotContain(0xFF2196F3.toInt())
    }

    @Test
    fun toolbarScannerSelects() {
        // Arrange
        setToolbar(allOptions)
        // Act
        composeTestRule.onNodeWithContentDescription(PAUSE).performClick()
        // Assert
        assertThat(selected).containsExactly(OptionAction.SCANNER)
    }

    @Test
    fun toolbarWiFiBandShowsTwoLines() {
        // Act
        setToolbar(allOptions)
        // Assert
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).assertIsDisplayed()
    }

    @Test
    fun toolbarWiFiBandButtonFitsText() {
        // Arrange
        setToolbar(allOptions)
        val textWidth = textLayoutResult(BAND_BUTTON_5_GHZ).size.width
        // Act
        val actual =
            composeTestRule
                .onNodeWithText(BAND_BUTTON_5_GHZ)
                .fetchSemanticsNode()
                .size.width
        // Assert
        assertThat(actual).isEqualTo(textWidth + with(composeTestRule.density) { 24.dp.roundToPx() })
    }

    @Test
    fun toolbarWiFiBandMenuHiddenUntilOpened() {
        // Act
        setToolbar(allOptions)
        // Assert
        composeTestRule.onNodeWithText(BAND_2_4_GHZ).assertDoesNotExist()
    }

    @Test
    fun toolbarWiFiBandMenuSelectsAndCloses() {
        // Arrange
        setToolbar(allOptions)
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).performClick()
        // Act
        composeTestRule.onNodeWithText(BAND_6_GHZ).performClick()
        // Assert
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertDoesNotExist()
        assertThat(selectedWiFiBands).containsExactly(WiFiBand.GHZ6)
    }

    @Test
    fun toolbarWiFiBandMenuItems() {
        // Arrange
        setToolbar(allOptions)
        // Act
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).performClick()
        // Assert
        listOf(BAND_2_4_GHZ, "5 GHz", BAND_6_GHZ).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun toolbarWiFiBandMenuTextStyle() {
        // Arrange
        setToolbar(allOptions)
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).performClick()
        // Act
        val actual = textLayoutResult(BAND_6_GHZ).layoutInput.style
        // Assert
        assertThat(actual.fontSize).isEqualTo(16.sp)
        assertThat(actual.fontWeight).isEqualTo(FontWeight.Normal)
    }

    @Test
    fun toolbarWiFiBandMenuDismissedByBack() {
        // Arrange
        setToolbar(allOptions)
        composeTestRule.onNodeWithText(BAND_BUTTON_5_GHZ).performClick()
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertIsDisplayed()
        // Act
        Espresso.pressBack()
        // Assert
        composeTestRule.onNodeWithText(BAND_6_GHZ).assertDoesNotExist()
        assertThat(selectedWiFiBands).isEmpty()
    }

    @Test
    fun toolbarNavigationIconClearsDisplayCutout() {
        // Arrange
        lateinit var view: View
        composeTestRule.setContent {
            view = LocalView.current
            Toolbar(
                R.string.action_channel_rating,
                OptionMenuState(),
                onOpenDrawer = {},
                onSelect = {},
                onSelectWiFiBand = {},
            )
        }
        val insets =
            WindowInsetsCompat
                .Builder()
                .setInsets(WindowInsetsCompat.Type.displayCutout(), Insets.of(100, 0, 0, 0))
                .build()
        // Act
        composeTestRule.runOnUiThread { ViewCompat.dispatchApplyWindowInsets(view, insets) }
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).assertLeftPositionInRootIsEqualTo(108.dp)
    }

    @Test
    fun toolbarPreview() {
        // Arrange
        composeTestRule.setContent { ToolbarPreview() }
        // Act
        composeTestRule.onNodeWithContentDescription(OPEN_NAVIGATION_DRAWER).performClick()
        composeTestRule.onNodeWithContentDescription(PAUSE).performClick()
        // Assert
        composeTestRule.onNodeWithText("2.4\nGHz").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(FILTER).assertIsDisplayed()
    }

    private fun setToolbar(optionMenuState: OptionMenuState) {
        composeTestRule.setContent {
            Toolbar(
                R.string.action_channel_rating,
                optionMenuState,
                onOpenDrawer = { drawerOpened++ },
                onSelect = selected::add,
                onSelectWiFiBand = selectedWiFiBands::add,
            )
        }
    }

    private fun filterOnlyToolbarPixels(filter: FilterOption): Set<Int> {
        lateinit var view: View
        composeTestRule.setContent {
            view = LocalView.current
            Toolbar(
                R.string.action_channel_rating,
                OptionMenuState(filter = filter),
                onOpenDrawer = {},
                onSelect = {},
                onSelectWiFiBand = {},
            )
        }
        return composeTestRule.runOnIdle {
            view
                .drawToBitmap()
                .asImageBitmap()
                .toPixelMap()
                .buffer
                .toSet()
        }
    }

    private fun textLayoutResult(text: String): TextLayoutResult {
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        composeTestRule
            .onNodeWithText(text, useUnmergedTree = true)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        return textLayoutResults.single()
    }
}
