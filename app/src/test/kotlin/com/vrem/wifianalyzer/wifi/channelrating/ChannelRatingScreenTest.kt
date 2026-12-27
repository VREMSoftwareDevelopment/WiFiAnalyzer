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
package com.vrem.wifianalyzer.wifi.channelrating

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val BEST_CHANNELS = "Best Channels:"
private const val NONE = "None"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChannelRatingScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val uiState =
        ChannelRatingUiState(
            WiFiBand.GHZ5,
            listOf(
                ChannelRatingItem(WiFiChannel(36, 5180), WiFiWidth.MHZ_20, 3, Strength.ONE),
                ChannelRatingItem(WiFiChannel(52, 5260), WiFiWidth.MHZ_40, 7, Strength.FOUR),
            ),
            listOf(
                ChannelAPCount(WiFiChannel(100, 5500), WiFiWidth.MHZ_160, 0),
                ChannelAPCount(WiFiChannel(104, 5520), WiFiWidth.MHZ_160, 0),
            ),
        )
    private var refreshCount = 0

    @Test
    fun channelRatingScreen() {
        // Act
        composeTestRule.setContent { ChannelRatingScreen(uiState, onRefresh = { refreshCount++ }) }
        // Assert
        listOf(
            BEST_CHANNELS,
            "160 MHz",
            "100,104",
            "Rating",
            "Channel",
            "36",
            "20 MHz",
            "3",
            "52",
            "40 MHz",
            "7",
        ).forEach { text ->
            composeTestRule.onNodeWithText(text).assertIsDisplayed()
        }
        composeTestRule.onNodeWithContentDescription("Access Point Count").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText(NONE, substring = true).fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun channelRatingScreenStars() {
        // Act
        composeTestRule.setContent { ChannelRatingScreen(uiState, onRefresh = { refreshCount++ }) }
        // Assert
        listOf(Strength.ONE, Strength.FOUR).forEach { strength ->
            composeTestRule
                .onNode(SemanticsMatcher.expectValue(SemanticsProperties.ProgressBarRangeInfo, starRange(strength)))
                .assertIsDisplayed()
                .assert(SemanticsMatcher.keyNotDefined(SemanticsProperties.Text))
        }
    }

    @Test
    fun channelRatingScreenUpdatesOnUiState() {
        // Arrange
        var state by mutableStateOf(uiState)
        composeTestRule.setContent { ChannelRatingScreen(state, onRefresh = { refreshCount++ }) }
        // Act
        state =
            ChannelRatingUiState(
                WiFiBand.GHZ5,
                listOf(ChannelRatingItem(WiFiChannel(149, 5745), WiFiWidth.MHZ_80, 9, Strength.TWO)),
            )
        // Assert
        composeTestRule.onNodeWithText("149").assertIsDisplayed()
        composeTestRule.onNodeWithText("80 MHz").assertIsDisplayed()
        composeTestRule.onNodeWithText(NONE).assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("36").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun channelRatingScreenStartsAtTopWhenWiFiBandChanges() {
        // Arrange
        val channelsGHZ5 =
            (1..50).map { ChannelRatingItem(WiFiChannel(it, 5000 + it), WiFiWidth.MHZ_20, 0, Strength.ONE) }
        val channelsGHZ6 =
            (101..200).map { ChannelRatingItem(WiFiChannel(it, 6000 + it), WiFiWidth.MHZ_20, 0, Strength.ONE) }
        var state by mutableStateOf(ChannelRatingUiState(WiFiBand.GHZ5, channelsGHZ5))
        composeTestRule.setContent { ChannelRatingScreen(state, onRefresh = { refreshCount++ }) }
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).performScrollToIndex(49)
        composeTestRule.onNodeWithText("50").assertIsDisplayed()
        // Act
        state = ChannelRatingUiState(WiFiBand.GHZ6, channelsGHZ6)
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onNodeWithText("101").assertIsDisplayed()
    }

    @Test
    fun channelRatingScreenWithNoBestChannels() {
        // Arrange
        val noBestChannels = ChannelRatingUiState(WiFiBand.GHZ2)
        // Act
        composeTestRule.setContent { ChannelRatingScreen(noBestChannels, onRefresh = { refreshCount++ }) }
        // Assert
        composeTestRule.onNodeWithText("None, try alternative Wi-Fi Band 5 GHz").assertIsDisplayed()
    }

    @Test
    fun channelRatingScreenRefresh() {
        // Arrange
        composeTestRule.setContent { ChannelRatingScreen(uiState, onRefresh = { refreshCount++ }) }
        // Act
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isEqualTo(1)
    }

    @Test
    fun channelRatingScreenPreview() {
        // Arrange
        composeTestRule.setContent { ChannelRatingScreenPreview() }
        // Act
        composeTestRule.onNodeWithTag(CHANNEL_RATING_LIST).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.onNodeWithText(BEST_CHANNELS).assertIsDisplayed()
    }
}
