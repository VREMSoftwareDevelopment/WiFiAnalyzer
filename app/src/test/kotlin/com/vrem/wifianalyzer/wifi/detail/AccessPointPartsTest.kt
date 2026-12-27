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
package com.vrem.wifianalyzer.wifi.detail

import android.os.Build
import android.view.View
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.width
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.toPixelMap
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.dp
import androidx.core.view.drawToBitmap
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AccessPointPartsTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val wiFiDetail =
        WiFiDetail(
            WiFiIdentifier("SSID", "BSSID"),
            wiFiSignal = WiFiSignal(2432, 2437, WiFiWidth.MHZ_40, -65),
        )

    @Test
    fun title() {
        // Act
        composeTestRule.setContent { Title(wiFiDetail, Modifier) }
        // Assert
        composeTestRule.onNodeWithText("SSID (BSSID)").assertIsDisplayed()
    }

    @Test
    fun titleColor() {
        // Arrange
        composeTestRule.setContent { Title(wiFiDetail, Modifier, Color.Red) }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText("SSID (BSSID)")
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Red)
    }

    @Test
    fun titleEllipsizesOnOneLine() {
        // Arrange
        val longWiFiDetail = wiFiDetail.copy(wiFiIdentifier = WiFiIdentifier("S".repeat(32), "BSSID"))
        composeTestRule.setContent { Box(Modifier.width(100.dp)) { Title(longWiFiDetail, Modifier) } }
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(longWiFiDetail.wiFiIdentifier.title)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.lineCount).isEqualTo(1)
        assertThat(textLayoutResult.isLineEllipsized(0)).isTrue
    }

    @Test
    fun channelLabel() {
        // Act
        composeTestRule.setContent { ChannelLabel(Modifier) }
        // Assert
        composeTestRule.onNodeWithText("CH").assertIsDisplayed()
    }

    @Test
    fun channelNumber() {
        // Act
        composeTestRule.setContent { ChannelNumber(wiFiDetail, Modifier) }
        // Assert
        composeTestRule.onNodeWithText("5(6)").assertIsDisplayed()
    }

    @Test
    fun primaryFrequency() {
        // Act
        composeTestRule.setContent { PrimaryFrequency(wiFiDetail, Modifier) }
        // Assert
        composeTestRule.onNodeWithText("2432MHz").assertIsDisplayed()
    }

    @Test
    fun distance() {
        // Act
        composeTestRule.setContent { Distance(wiFiDetail, Modifier) }
        // Assert
        composeTestRule.onNodeWithText(wiFiDetail.wiFiSignal.distance).assertIsDisplayed()
    }

    @Test
    fun securityImage() {
        // Arrange
        lateinit var view: View
        val wiFiDetails =
            listOf("", "[WPS]", "[WPA2]").map { WiFiDetail(wiFiSecurity = WiFiSecurity(it)) }
        composeTestRule.setContent {
            view = LocalView.current
            Column { wiFiDetails.forEach { SecurityImage(it, Modifier) } }
        }
        // Act
        val actual =
            composeTestRule.runOnIdle {
                val image = view.drawToBitmap().asImageBitmap()
                listOf(0, 12, 24).map {
                    image
                        .toPixelMap(startY = it, width = 12, height = 12)
                        .buffer
                        .toList()
                }
            }
        // Assert
        assertThat(actual).doesNotHaveDuplicates()
    }
}
