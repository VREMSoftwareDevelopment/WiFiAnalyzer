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

import android.util.TypedValue
import androidx.annotation.AttrRes
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.LocalContentColor
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp

private val BACKGROUND_DARK = Color(0xFF303030)
private val BACKGROUND_LIGHT = Color(0xFFFAFAFA)
private val DEEP_TEAL_200 = Color(0xFF80CBC4)
private val DEEP_TEAL_500 = Color(0xFF008577)
private val FLOATING_BACKGROUND_DARK = Color(0xFF424242)
private val FLOATING_BACKGROUND_LIGHT = Color.White
private val PRIMARY_TEXT_DARK = Color.White
private val PRIMARY_TEXT_LIGHT = Color(0xDE000000)
private val SECONDARY_TEXT_DARK = Color(0xB3FFFFFF)
private val SECONDARY_TEXT_LIGHT = Color(0x8A000000)
private val SWITCH_THUMB_DARK = Color(0xFFBDBDBD)
private val SWITCH_THUMB_LIGHT = Color(0xFFF1F1F1)
private val SWITCH_TRACK_DARK = Color(0x4DFFFFFF)
private val SWITCH_TRACK_LIGHT = Color(0x4D000000)
private val DIVIDER_DARK = Color(0x29FFFFFF)
private val DIVIDER_LIGHT = Color(0x29000000)
private val BUTTON_DARK = Color(0xFF5A595B)
private val BUTTON_LIGHT = Color(0xFFD6D7D7)

private val darkColors =
    darkColorScheme(
        background = BACKGROUND_DARK,
        surface = BACKGROUND_DARK,
        primary = DEEP_TEAL_200,
        secondary = DEEP_TEAL_200,
        secondaryContainer = BUTTON_DARK,
        onSecondaryContainer = PRIMARY_TEXT_DARK,
        surfaceContainerHigh = FLOATING_BACKGROUND_DARK,
        surfaceContainerHighest = SWITCH_TRACK_DARK,
        onSurface = PRIMARY_TEXT_DARK,
        onSurfaceVariant = SECONDARY_TEXT_DARK,
        outline = SWITCH_THUMB_DARK,
        outlineVariant = DIVIDER_DARK,
    )
private val blackColors = darkColors.copy(background = Color.Black, surface = Color.Black)
private val lightColors =
    lightColorScheme(
        background = BACKGROUND_LIGHT,
        surface = BACKGROUND_LIGHT,
        primary = DEEP_TEAL_500,
        secondary = DEEP_TEAL_500,
        secondaryContainer = BUTTON_LIGHT,
        onSecondaryContainer = PRIMARY_TEXT_LIGHT,
        surfaceContainerHigh = FLOATING_BACKGROUND_LIGHT,
        surfaceContainerHighest = SWITCH_TRACK_LIGHT,
        onSurface = PRIMARY_TEXT_LIGHT,
        onSurfaceVariant = SECONDARY_TEXT_LIGHT,
        outline = SWITCH_THUMB_LIGHT,
        outlineVariant = DIVIDER_LIGHT,
    )

private val TEXT_SIZE_BODY = 14.sp
private val TEXT_SIZE_HEADLINE_SMALL = 20.sp
private val TEXT_SIZE_LABEL_MEDIUM = 12.sp
private val TEXT_SIZE_LABEL_SMALL = 10.sp

private val TYPOGRAPHY =
    Typography(
        bodyLarge = TextStyle(fontSize = TEXT_SIZE_BODY, textDirection = TextDirection.Content),
        headlineSmall =
            TextStyle(
                fontSize = TEXT_SIZE_HEADLINE_SMALL,
                fontWeight = FontWeight.Medium,
                textDirection = TextDirection.Content,
            ),
        labelMedium = TextStyle(fontSize = TEXT_SIZE_LABEL_MEDIUM, textDirection = TextDirection.Content),
        labelSmall = TextStyle(fontSize = TEXT_SIZE_LABEL_SMALL, textDirection = TextDirection.Content),
    )

fun colorScheme(
    darkTheme: Boolean,
    black: Boolean = false,
): ColorScheme =
    when {
        black -> blackColors
        darkTheme -> darkColors
        else -> lightColors
    }

@Composable
fun WiFiAnalyzerTheme(
    black: Boolean = false,
    content: @Composable () -> Unit,
) {
    val colorScheme = colorScheme(isSystemInDarkTheme(), black)
    MaterialTheme(colorScheme = colorScheme, typography = TYPOGRAPHY) {
        CompositionLocalProvider(LocalContentColor provides colorScheme.onSurfaceVariant, content = content)
    }
}

val COLOR_SELECTED = Color(0xFF2196F3)
val COLOR_SELECTED_BACKGROUND = Color(0x332196F3)

enum class SemanticColor(
    val color: @Composable () -> Color,
) {
    ERROR({ AppColors.error }),
    WARNING({ AppColors.warning }),
    SUCCESS({ AppColors.success }),
    SELECTED({ AppColors.selected }),
    REGULAR({ AppColors.regular }),
}

object AppColors {
    val channel: Color
        @Composable @ReadOnlyComposable
        get() = regular

    val channelNumber: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF00BCD4)

    val frequency: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF0097A7)

    val security: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF607D8B)

    val distance: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF009688)

    val selected: Color
        @Composable @ReadOnlyComposable
        get() = COLOR_SELECTED

    val error: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFFF44336)

    val success: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF4CAF50)

    val warning: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFFFFC107)

    val background: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF757575)

    val regular: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF9E9E9E)

    val bottomNavigationBackground: Color
        @Composable @ReadOnlyComposable
        get() = Color(0xFF212121)

    val toolbarBackground: Color
        @Composable @ReadOnlyComposable
        get() = themeColor(androidx.appcompat.R.attr.colorPrimary)

    val statusBarBackground: Color
        @Composable @ReadOnlyComposable
        get() = themeColor(androidx.appcompat.R.attr.colorPrimaryDark)

    val drawerSelectedBackground: Color
        @Composable @ReadOnlyComposable
        get() = themeColor(androidx.appcompat.R.attr.colorControlHighlight)
}

@Composable
@ReadOnlyComposable
private fun themeColor(
    @AttrRes attribute: Int,
): Color {
    val typedValue = TypedValue()
    LocalContext.current.theme.resolveAttribute(attribute, typedValue, true)
    return Color(typedValue.data)
}

object Spacing {
    val small: Dp
        @Composable @ReadOnlyComposable
        get() = 4.dp

    val medium: Dp
        @Composable @ReadOnlyComposable
        get() = 8.dp

    val large: Dp
        @Composable @ReadOnlyComposable
        get() = 16.dp

    val extraLarge: Dp
        @Composable @ReadOnlyComposable
        get() = 24.dp
}

object IconSize {
    val small: Dp
        @Composable @ReadOnlyComposable
        get() = 12.dp

    val large: Dp
        @Composable @ReadOnlyComposable
        get() = 36.dp
}
