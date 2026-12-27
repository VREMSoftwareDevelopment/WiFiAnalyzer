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
package com.vrem.wifianalyzer.wifi.filter

import android.os.Build
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.style.TextDirection
import androidx.test.espresso.Espresso
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val APPLY = "Apply"
private const val CLOSE = "Close"
private const val DISMISS = "Dismiss"
private const val RESET = "Reset"
private const val SECURITY = "Security"
private const val SSID = "SSID (case sensitive)"
private const val WI_FI_BAND = "Wi-Fi Band"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class FilterTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val filtersAdapter: FiltersAdapter = mock()
    private val fixture = Filter(filtersAdapter)
    private val selected = mutableListOf<String>()

    @After
    fun tearDown() {
        verifyNoMoreInteractions(filtersAdapter)
    }

    @Test
    fun filtersAdapter() {
        // Act
        val actual = fixture.filtersAdapter()
        // Assert
        assertThat(actual).isSameAs(filtersAdapter)
    }

    @Test
    fun visible() {
        // Act
        val actual = fixture.visible().value
        // Assert
        assertThat(actual).isFalse
    }

    @Test
    fun show() {
        // Act
        fixture.show()
        // Assert
        assertThat(fixture.visible().value).isTrue
    }

    @Test
    fun dismiss() {
        // Arrange
        fixture.show()
        // Act
        fixture.dismiss()
        // Assert
        assertThat(fixture.visible().value).isFalse
    }

    @Test
    fun close() {
        // Arrange
        fixture.show()
        // Act
        fixture.close()
        // Assert
        assertThat(fixture.visible().value).isFalse
        verify(filtersAdapter).reload()
    }

    @Test
    fun apply() {
        // Arrange
        fixture.show()
        // Act
        fixture.apply()
        // Assert
        assertThat(fixture.visible().value).isFalse
        verify(filtersAdapter).save()
    }

    @Test
    fun reset() {
        // Arrange
        fixture.show()
        // Act
        fixture.reset()
        // Assert
        assertThat(fixture.visible().value).isFalse
        verify(filtersAdapter).reset()
    }

    @Test
    fun filterDialog() {
        // Act
        setFilterDialog(WiFiBandAdapter(WiFiBand.entries.toSet()))
        // Assert
        listOf("Filter", SSID, WI_FI_BAND, "Signal Strength", SECURITY, APPLY, CLOSE, RESET)
            .forEach { composeTestRule.onNodeWithText(it).assertExists() }
    }

    @Test
    fun filterDialogWithoutWiFiBand() {
        // Act
        setFilterDialog(null)
        // Assert
        composeTestRule.onNodeWithText(SECURITY).assertExists()
        composeTestRule.onNodeWithText(WI_FI_BAND).assertDoesNotExist()
    }

    @Test
    fun filterDialogButtons() {
        // Arrange
        setFilterDialog(null)
        // Act
        listOf(RESET, CLOSE, APPLY).forEach { composeTestRule.onNodeWithText(it).performClick() }
        // Assert
        assertThat(selected).containsExactly(RESET, CLOSE, APPLY)
    }

    @Test
    fun filterDialogBackDismisses() {
        // Arrange
        setFilterDialog(null)
        // Act
        Espresso.pressBack()
        // Assert
        assertThat(selected).containsExactly(DISMISS)
    }

    @Test
    fun filterDialogTextDirectionIsContent() {
        // Arrange
        setFilterDialog(null)
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText(SSID)
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.textDirection).isEqualTo(TextDirection.Content)
    }

    private fun setFilterDialog(wiFiBandAdapter: WiFiBandAdapter?) {
        val dialogFiltersAdapter: FiltersAdapter = mock()
        doReturn(SSIDAdapter(setOf("HOME"))).whenever(dialogFiltersAdapter).ssidAdapter()
        doReturn(wiFiBandAdapter).whenever(dialogFiltersAdapter).wiFiBandAdapter()
        doReturn(StrengthAdapter(Strength.entries.toSet())).whenever(dialogFiltersAdapter).strengthAdapter()
        doReturn(SecurityAdapter(Security.entries.toSet())).whenever(dialogFiltersAdapter).securityAdapter()
        composeTestRule.setContent {
            WiFiAnalyzerTheme {
                FilterDialog(
                    dialogFiltersAdapter,
                    onReset = { selected.add(RESET) },
                    onClose = { selected.add(CLOSE) },
                    onApply = { selected.add(APPLY) },
                    onDismiss = { selected.add(DISMISS) },
                )
            }
        }
    }
}
