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
package com.vrem.wifianalyzer.ui

import android.content.Context
import android.os.Build
import android.view.ContextThemeWrapper
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.ResolvedTextDirection
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class ThemeTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun colorSchemeDark() {
        // Act
        val actual = colorScheme(true)
        // Assert
        assertThat(actual.background).isEqualTo(Color(0xFF303030))
        assertThat(actual.surface).isEqualTo(Color(0xFF303030))
        assertThat(actual.primary).isEqualTo(Color(0xFF80CBC4))
        assertThat(actual.secondary).isEqualTo(Color(0xFF80CBC4))
        assertThat(actual.secondaryContainer).isEqualTo(Color(0xFF5A595B))
        assertThat(actual.onSecondaryContainer).isEqualTo(Color.White)
        assertThat(actual.surfaceContainerHigh).isEqualTo(Color(0xFF424242))
        assertThat(actual.surfaceContainerHighest).isEqualTo(Color(0x4DFFFFFF))
        assertThat(actual.onSurface).isEqualTo(Color.White)
        assertThat(actual.onSurfaceVariant).isEqualTo(Color(0xB3FFFFFF))
        assertThat(actual.outline).isEqualTo(Color(0xFFBDBDBD))
        assertThat(actual.outlineVariant).isEqualTo(Color(0x29FFFFFF))
    }

    @Test
    fun colorSchemeLight() {
        // Act
        val actual = colorScheme(false)
        // Assert
        assertThat(actual.background).isEqualTo(Color(0xFFFAFAFA))
        assertThat(actual.surface).isEqualTo(Color(0xFFFAFAFA))
        assertThat(actual.primary).isEqualTo(Color(0xFF008577))
        assertThat(actual.secondary).isEqualTo(Color(0xFF008577))
        assertThat(actual.secondaryContainer).isEqualTo(Color(0xFFD6D7D7))
        assertThat(actual.onSecondaryContainer).isEqualTo(Color(0xDE000000))
        assertThat(actual.surfaceContainerHigh).isEqualTo(Color.White)
        assertThat(actual.surfaceContainerHighest).isEqualTo(Color(0x4D000000))
        assertThat(actual.onSurface).isEqualTo(Color(0xDE000000))
        assertThat(actual.onSurfaceVariant).isEqualTo(Color(0x8A000000))
        assertThat(actual.outline).isEqualTo(Color(0xFFF1F1F1))
        assertThat(actual.outlineVariant).isEqualTo(Color(0x29000000))
    }

    @Test
    fun colorSchemeBlackPaintsSurfacesBlackAndKeepsDarkColors() {
        // Act
        val actual = colorScheme(darkTheme = true, black = true)
        // Assert
        assertThat(actual.background).isEqualTo(Color.Black)
        assertThat(actual.surface).isEqualTo(Color.Black)
        assertThat(actual.primary).isEqualTo(Color(0xFF80CBC4))
        assertThat(actual.onSurface).isEqualTo(Color.White)
    }

    @Test
    fun latinTextStaysLeftToRightInRtlLayout() {
        // Arrange
        var actual: TextLayoutResult? = null
        // Act
        composeTestRule.setContent {
            CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
                WiFiAnalyzerTheme { Text("20 MHz", onTextLayout = { actual = it }) }
            }
        }
        // Assert
        assertThat(actual?.getParagraphDirection(0)).isEqualTo(ResolvedTextDirection.Ltr)
    }

    @Test
    fun bodyLarge() {
        // Arrange
        var actual: TextStyle? = null
        // Act
        composeTestRule.setContent { WiFiAnalyzerTheme { actual = MaterialTheme.typography.bodyLarge } }
        // Assert
        assertThat(actual).isEqualTo(TextStyle(fontSize = 14.sp, textDirection = TextDirection.Content))
    }

    @Test
    fun headlineSmall() {
        // Arrange
        var actual: TextStyle? = null
        // Act
        composeTestRule.setContent { WiFiAnalyzerTheme { actual = MaterialTheme.typography.headlineSmall } }
        // Assert
        val expected =
            TextStyle(
                fontSize = 20.sp,
                fontWeight = FontWeight.Medium,
                textDirection = TextDirection.Content,
            )
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun labelMedium() {
        // Arrange
        var actual: TextStyle? = null
        // Act
        composeTestRule.setContent { WiFiAnalyzerTheme { actual = MaterialTheme.typography.labelMedium } }
        // Assert
        assertThat(actual).isEqualTo(TextStyle(fontSize = 12.sp, textDirection = TextDirection.Content))
    }

    @Test
    fun labelSmall() {
        // Arrange
        var actual: TextStyle? = null
        // Act
        composeTestRule.setContent { WiFiAnalyzerTheme { actual = MaterialTheme.typography.labelSmall } }
        // Assert
        assertThat(actual).isEqualTo(TextStyle(fontSize = 10.sp, textDirection = TextDirection.Content))
    }

    @Test
    fun appColors() {
        // Arrange
        var actual: List<Color> = listOf()
        // Act
        composeTestRule.setContent {
            actual =
                listOf(
                    AppColors.channel,
                    AppColors.channelNumber,
                    AppColors.frequency,
                    AppColors.security,
                    AppColors.distance,
                    AppColors.selected,
                    AppColors.error,
                    AppColors.success,
                    AppColors.warning,
                    AppColors.background,
                    AppColors.regular,
                    AppColors.bottomNavigationBackground,
                )
        }
        // Assert
        assertThat(actual).containsExactly(
            Color(0xFF9E9E9E),
            Color(0xFF00BCD4),
            Color(0xFF0097A7),
            Color(0xFF607D8B),
            Color(0xFF009688),
            Color(0xFF2196F3),
            Color(0xFFF44336),
            Color(0xFF4CAF50),
            Color(0xFFFFC107),
            Color(0xFF757575),
            Color(0xFF9E9E9E),
            Color(0xFF212121),
        )
    }

    @Test
    fun semanticColor() {
        // Arrange
        var actual: List<Color> = listOf()
        // Act
        composeTestRule.setContent { actual = SemanticColor.entries.map { it.color() } }
        // Assert
        assertThat(actual).containsExactly(
            Color(0xFFF44336),
            Color(0xFFFFC107),
            Color(0xFF4CAF50),
            Color(0xFF2196F3),
            Color(0xFF9E9E9E),
        )
    }

    @Test
    fun toolbarBackgroundReadsThemePrimary() {
        // Arrange
        val context = ApplicationProvider.getApplicationContext<Context>()
        val blackContext = ContextThemeWrapper(context, R.style.ThemeBlackNoActionBar)
        val systemContext = ContextThemeWrapper(context, R.style.ThemeSystemNoActionBar)
        var black = Color.Unspecified
        var system = Color.Unspecified
        // Act
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContext provides blackContext) { black = AppColors.toolbarBackground }
            CompositionLocalProvider(LocalContext provides systemContext) { system = AppColors.toolbarBackground }
        }
        // Assert
        assertThat(black).isEqualTo(Color.Black)
        assertThat(system).isEqualTo(Color(0xFF212121))
    }

    @Test
    fun statusBarBackgroundReadsThemePrimaryDark() {
        // Arrange
        val context = ApplicationProvider.getApplicationContext<Context>()
        val blackContext = ContextThemeWrapper(context, R.style.ThemeBlackNoActionBar)
        var actual = Color.Unspecified
        // Act
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContext provides blackContext) { actual = AppColors.statusBarBackground }
        }
        // Assert
        assertThat(actual).isEqualTo(Color.Black)
    }

    @Test
    fun drawerSelectedBackgroundReadsThemeHighlight() {
        // Arrange
        val context = ApplicationProvider.getApplicationContext<Context>()
        val blackContext = ContextThemeWrapper(context, R.style.ThemeBlackNoActionBar)
        var actual = Color.Unspecified
        // Act
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContext provides blackContext) { actual = AppColors.drawerSelectedBackground }
        }
        // Assert
        assertThat(actual).isEqualTo(Color(0x33FFFFFF))
    }

    @Test
    fun spacing() {
        // Arrange
        var actual: List<Dp> = listOf()
        // Act
        composeTestRule.setContent { actual = listOf(Spacing.small, Spacing.medium, Spacing.large, Spacing.extraLarge) }
        // Assert
        assertThat(actual).containsExactly(4.dp, 8.dp, 16.dp, 24.dp)
    }

    @Test
    fun iconSize() {
        // Arrange
        var actual: List<Dp> = listOf()
        // Act
        composeTestRule.setContent { actual = listOf(IconSize.small, IconSize.large) }
        // Assert
        assertThat(actual).containsExactly(12.dp, 36.dp)
    }
}
