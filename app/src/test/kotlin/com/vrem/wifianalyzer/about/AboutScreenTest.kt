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
package com.vrem.wifianalyzer.about

import android.os.Build
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsNodeInteraction
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.text.LinkAnnotation
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val APPLICATION_NAME = "WiFiAnalyzer (open-source)"
private const val CONTRIBUTORS = "Contributors"
private const val GNU_GENERAL_PUBLIC_LICENSE = "GNU General Public License v3.0"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AboutScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val apacheLicense = "Apache License 2.0"
    private val aboutInfo =
        AboutInfo(
            "com.vrem.test",
            "1.2.3 - 45",
            "Copyright 2026",
            "Maker - Brand - Model",
            listOf(
                WiFiCheck(R.string.wifi_band_2ghz, CheckResult.PASSED),
                WiFiCheck(R.string.wifi_band_6ghz, CheckResult.FAILED),
            ),
        )

    @Test
    fun aboutScreen() {
        // Act
        setContent {}
        // Assert
        listOf(
            APPLICATION_NAME,
            "com.vrem.test",
            "1.2.3 - 45",
            "VREM Software Development",
            "Copyright 2026",
            "Maker - Brand - Model",
            "2.4 GHz",
            "6 GHz",
        ).forEach { text ->
            composeTestRule.onNodeWithText(text).assertIsDisplayed()
        }
        composeTestRule.onNodeWithContentDescription(APPLICATION_NAME).assertIsDisplayed()
    }

    @Test
    fun aboutScreenLinksUrls() {
        // Arrange
        val expected =
            listOf(
                "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer",
                "http://www.gnu.org/licenses/gpl-3.0.html",
                "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#documentation",
                "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#how-to",
                "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#faq",
                "https://vremsoftwaredevelopment.github.io/WiFiAnalyzer/#privacy-policy",
                "https://github.com/patrykandpatrick/vico",
                "https://fonts.google.com/icons",
                "http://www.apache.org/licenses/LICENSE-2.0",
                "http://www.apache.org/licenses/LICENSE-2.0",
                "http://www.apache.org/licenses/LICENSE-2.0",
            )
        setContent {}
        // Act
        val actual =
            expected.distinct().flatMap { url ->
                composeTestRule.onAllNodesWithText(url).fetchSemanticsNodes().map { node ->
                    node.config[SemanticsProperties.Text]
                        .single()
                        .getLinkAnnotations(0, url.length)
                        .single()
                        .item as LinkAnnotation.Url
                }
            }
        // Assert
        assertThat(actual.map { it.url }).containsExactlyElementsOf(expected)
    }

    @Test
    fun aboutScreenGplNotice() {
        // Arrange
        setContent {}
        // Act
        composeTestRule.onNodeWithText(GNU_GENERAL_PUBLIC_LICENSE).performScrollTo().performClick()
        // Assert
        assertNotice(GNU_GENERAL_PUBLIC_LICENSE, R.raw.gpl)
    }

    @Test
    fun aboutScreenGraphLicenseNotice() {
        // Arrange
        setContent {}
        // Act
        composeTestRule.onAllNodesWithText(apacheLicense)[0].performScrollTo().performClick()
        // Assert
        assertNotice(apacheLicense, R.raw.al)
    }

    @Test
    fun aboutScreenMaterialDesignIconsLicenseNotice() {
        // Arrange
        setContent {}
        // Act
        composeTestRule.onAllNodesWithText(apacheLicense)[1].performScrollTo().performClick()
        // Assert
        assertNotice(apacheLicense, R.raw.al)
    }

    @Test
    fun aboutScreenToolchainNotice() {
        // Arrange
        setContent {}
        // Act
        composeTestRule.onAllNodesWithText(apacheLicense)[2].performScrollTo().performClick()
        // Assert
        composeTestRule.onNodeWithText("Kotlin, AndroidX, Jetpack Compose, Material Components").assertExists()
        assertNotice(apacheLicense, R.raw.al)
    }

    @Test
    fun aboutScreenContributorsNotice() {
        // Arrange
        setContent {}
        // Act
        composeTestRule.onNodeWithText(CONTRIBUTORS).performScrollTo().performClick()
        // Assert
        assertNotice(CONTRIBUTORS, R.raw.contributors)
    }

    @Test
    fun aboutScreenNoticeDismiss() {
        // Arrange
        setContent {}
        composeTestRule.onNodeWithText(CONTRIBUTORS).performScrollTo().performClick()
        // Act
        inDialog("OK").performClick()
        // Assert
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }

    @Test
    fun aboutScreenWriteReview() {
        // Arrange
        var actual = 0
        setContent { actual++ }
        // Act
        composeTestRule.onNodeWithText("Write a Review").performScrollTo().performClick()
        // Assert
        assertThat(actual).isEqualTo(1)
    }

    @Test
    fun aboutScreenPreview() {
        // Act
        composeTestRule.setContent { AboutScreenPreview() }
        // Assert
        composeTestRule.onNodeWithText("Google - google - Pixel 9").assertIsDisplayed()
    }

    private fun setContent(onWriteReview: () -> Unit) {
        composeTestRule.setContent { AboutScreen(aboutInfo, readText = { "text $it" }, onWriteReview) }
    }

    private fun inDialog(text: String): SemanticsNodeInteraction =
        composeTestRule.onNode(hasText(text) and hasAnyAncestor(isDialog()))

    private fun assertNotice(
        title: String,
        text: Int,
    ) {
        inDialog(title).assertIsDisplayed()
        inDialog("text $text").assertIsDisplayed()
    }
}
