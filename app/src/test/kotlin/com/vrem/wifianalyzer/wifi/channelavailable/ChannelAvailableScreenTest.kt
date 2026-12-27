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
package com.vrem.wifianalyzer.wifi.channelavailable

import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.LinkAnnotation
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CANADA = "Canada"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ChannelAvailableScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val url = "https://en.wikipedia.org/wiki/List_of_WLAN_channels"
    private val availableChannels =
        mapOf(
            WiFiBand.GHZ2 to mapOf(WiFiWidth.MHZ_20 to "1, 6, 11", WiFiWidth.MHZ_40 to "3, 11"),
            WiFiBand.GHZ5 to mapOf(WiFiWidth.MHZ_20 to "36, 40"),
        )

    @Test
    fun channelAvailableScreen() {
        // Act
        composeTestRule.setContent { ChannelAvailableScreen("CA", CANADA, availableChannels) }
        // Assert
        listOf(
            url,
            "CA",
            CANADA,
            "2.4 GHz",
            "1, 6, 11",
            "40 MHz",
            "3, 11",
            "5 GHz",
            "36, 40",
        ).forEach { text ->
            composeTestRule.onNodeWithText(text).assertIsDisplayed()
        }
        assertThat(composeTestRule.onAllNodesWithText("20 MHz").fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun channelAvailableScreenLinksUrl() {
        // Arrange
        composeTestRule.setContent { ChannelAvailableScreen("CA", CANADA, availableChannels) }
        // Act
        val actual = composeTestRule.onNodeWithText(url).fetchSemanticsNode().config[SemanticsProperties.Text]
        // Assert
        assertThat(actual.single().getLinkAnnotations(0, url.length).map { (it.item as LinkAnnotation.Url).url })
            .containsExactly(url)
    }

    @Test
    fun channelAvailableScreenPreview() {
        // Act
        composeTestRule.setContent { ChannelAvailableScreenPreview() }
        // Assert
        composeTestRule.onNodeWithText("United States").assertIsDisplayed()
    }
}
