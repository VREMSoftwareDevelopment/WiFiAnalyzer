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
package com.vrem.wifianalyzer.wifi.graphutils

import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.text.TextLayoutResult
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.patrykandpatrick.vico.compose.cartesian.data.CartesianLayerRangeProvider
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.settings.ThemeStyle
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import org.assertj.core.api.Assertions.assertThat
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

private const val CLOSE = "Close"
private const val OK = "OK"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GraphScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val graphWrapper = withGraphWrapper()
    private var refreshCount = 0
    private var dismissCount = 0
    private val wiFiDetail1 = WiFiDetail(WiFiIdentifier("SSID1", "BSSID1"))
    private val wiFiDetail2 = WiFiDetail(WiFiIdentifier("SSID2", "BSSID2"))

    @Test
    fun graphScreenShowsChart() {
        // Act
        setContent(graphWrapper)
        // Assert
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun graphScreenSwitchesGraph() {
        // Arrange
        var shown by mutableStateOf(graphWrapper)
        composeTestRule.setContent { GraphScreenOf(shown) }
        // Act
        shown = withGraphWrapper()
        composeTestRule.waitForIdle()
        // Assert
        composeTestRule.onRoot().assertIsDisplayed()
    }

    @Test
    fun graphScreenRefresh() {
        // Arrange
        setContent(graphWrapper)
        // Act
        composeTestRule.onRoot().performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isEqualTo(1)
    }

    @Test
    fun graphScreenShowsNoDialogWithoutWiFiDetails() {
        // Act
        setContent(graphWrapper)
        // Assert
        composeTestRule.onNodeWithText(OK).assertDoesNotExist()
        composeTestRule.onNodeWithText(CLOSE).assertDoesNotExist()
    }

    @Test
    fun graphScreenShowsDialogForOneWiFiDetail() {
        // Act
        setContent(graphWrapper, mapOf(wiFiDetail1 to Color.Red))
        // Assert
        listOf("SSID1 (BSSID1)", OK).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
        composeTestRule.onNodeWithText(CLOSE).assertDoesNotExist()
    }

    @Test
    fun graphScreenDialogTitleColor() {
        // Arrange
        setContent(graphWrapper, mapOf(wiFiDetail1 to Color.Red))
        val textLayoutResults = mutableListOf<TextLayoutResult>()
        // Act
        composeTestRule
            .onNodeWithText("SSID1 (BSSID1)")
            .performSemanticsAction(SemanticsActions.GetTextLayoutResult) { it(textLayoutResults) }
        // Assert
        val textLayoutResult = textLayoutResults.single()
        assertThat(textLayoutResult.layoutInput.style.color).isEqualTo(Color.Red)
    }

    @Test
    fun graphScreenDialogDismiss() {
        // Arrange
        setContent(graphWrapper, mapOf(wiFiDetail1 to Color.Red))
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun graphScreenShowsSequenceForSeveralWiFiDetails() {
        // Act
        setContent(graphWrapper, mapOf(wiFiDetail1 to Color.Red, wiFiDetail2 to Color.Green))
        // Assert
        listOf("SSID1 (BSSID1)", OK, CLOSE).forEach { composeTestRule.onNodeWithText(it).assertIsDisplayed() }
    }

    @Test
    fun graphScreenSequenceDismiss() {
        // Arrange
        setContent(graphWrapper, mapOf(wiFiDetail1 to Color.Red, wiFiDetail2 to Color.Green))
        // Act
        composeTestRule.onNodeWithText(CLOSE).performClick()
        // Assert
        assertThat(dismissCount).isEqualTo(1)
    }

    @Test
    fun graphWrapperScreenRefresh() {
        // Arrange
        composeTestRule.setContent { graphWrapper.Screen(onRefresh = { refreshCount++ }) }
        // Act
        composeTestRule.onRoot().performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isEqualTo(1)
    }

    @Test
    fun graphWrapperScreenDismissClearsWrapperDetails() {
        // Arrange
        val wrapper: GraphWrapper = mock()
        doReturn(graphWrapper.chartState()).whenever(wrapper).chartState()
        doReturn(mapOf(wiFiDetail1 to Color.Red)).whenever(wrapper).wiFiDetails()
        composeTestRule.setContent { wrapper.Screen(onRefresh = {}) }
        // Act
        composeTestRule.onNodeWithText(OK).performClick()
        // Assert
        verify(wrapper).clearWiFiDetails()
    }

    @Test
    fun graphScreenPreview() {
        // Arrange
        composeTestRule.setContent { GraphScreenPreview() }
        // Act
        composeTestRule.onRoot().performTouchInput { swipeDown() }
        // Assert
        composeTestRule.onRoot().assertIsDisplayed()
    }

    private fun setContent(
        graphWrapper: GraphWrapper,
        wiFiDetails: Map<WiFiDetail, Color> = emptyMap(),
    ) {
        composeTestRule.setContent { GraphScreenOf(graphWrapper, wiFiDetails) }
    }

    @Composable
    private fun GraphScreenOf(
        graphWrapper: GraphWrapper,
        wiFiDetails: Map<WiFiDetail, Color> = emptyMap(),
    ) {
        GraphScreen(
            graphWrapper.chartState(),
            wiFiDetails,
            onWiFiDetailsDismiss = { dismissCount++ },
            onRefresh = { refreshCount++ },
        )
    }

    private fun withGraphWrapper(): GraphWrapper =
        GraphWrapper(
            GraphViewport(CartesianLayerRangeProvider.fixed(), listOf(DataPoint(0, -100), DataPoint(10, -100))),
            GraphBuilder(ThemeStyle.DARK, R.string.graph_time_axis_x).build(),
            SeriesLabel({ _, _ -> null }),
        )
}
