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
package com.vrem.wifianalyzer.wifi.accesspoint

import android.os.Build
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.getUnclippedBoundsInRoot
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollToIndex
import androidx.compose.ui.test.performSemanticsAction
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeDown
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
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
class AccessPointsScreenTest {
    @get:Rule
    val composeTestRule = createComposeRule()

    private val child = WiFiDetail(WiFiIdentifier("SSID1", "BSSID1-1"))
    private val group = WiFiDetail(WiFiIdentifier("SSID1", "BSSID1"), children = listOf(child))
    private val single = WiFiDetail(WiFiIdentifier("SSID2", "BSSID2"))
    private val groupIndicator = hasClickAction() and SemanticsMatcher.keyNotDefined(SemanticsProperties.Text)
    private var refreshCount = 0
    private val expanded = mutableListOf<WiFiDetail>()
    private val collapsed = mutableListOf<WiFiDetail>()

    @Test
    fun accessPointsScreen() {
        // Act
        setContent(withUiState(false))
        // Assert
        composeTestRule.onNodeWithText("SSID1 (BSSID1)").assertIsDisplayed()
        composeTestRule.onNodeWithText("SSID2 (BSSID2)").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("SSID1 (BSSID1-1)").fetchSemanticsNodes()).isEmpty()
        assertThat(composeTestRule.onAllNodesWithText("[NONE]").fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun accessPointsScreenExpanded() {
        // Act
        setContent(withUiState(true))
        // Assert
        composeTestRule.onNodeWithText("SSID1 (BSSID1-1)").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("[NONE]").fetchSemanticsNodes()).hasSize(3)
    }

    @Test
    fun accessPointsScreenIndentsChildren() {
        // Arrange
        setContent(withUiState(true))
        val channelLabels = composeTestRule.onAllNodesWithText("CH", useUnmergedTree = true)
        // Act
        val parentBounds = channelLabels[0].getUnclippedBoundsInRoot()
        val childBounds = channelLabels[1].getUnclippedBoundsInRoot()
        // Assert
        assertThat(childBounds.left - parentBounds.left).isEqualTo(24.dp)
    }

    @Test
    fun accessPointsScreenCompact() {
        // Act
        setContent(withUiState(true, AccessPointViewType.COMPACT))
        // Assert
        composeTestRule.onNodeWithText("SSID1 (BSSID1-1)").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("[NONE]").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointsScreenUpdatesOnUiState() {
        // Arrange
        var uiState by mutableStateOf(withUiState(false))
        composeTestRule.setContent {
            AccessPointsScreen(
                uiState,
                onRefresh = { refreshCount++ },
                expanded::add,
                collapsed::add,
            )
        }
        // Act
        val stronger = WiFiDetail(single.wiFiIdentifier, wiFiSignal = WiFiSignal(level = -40))
        uiState = AccessPointsUiState(listOf(AccessPointItem(stronger, false, "SSID2")))
        // Assert
        composeTestRule.onNodeWithText("-40dBm", substring = true).assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("SSID1 (BSSID1)").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointsScreenStaysAtTopWhenOrderChanges() {
        // Arrange
        val ssids = (3..20).map { "SSID$it" }
        var uiState by mutableStateOf(withAccessPoints(listOf("SSID2", "SSID1") + ssids))
        composeTestRule.setContent {
            AccessPointsScreen(uiState, onRefresh = {}, onGroupExpanded = {}, onGroupCollapsed = {})
        }
        // Act
        uiState = withAccessPoints(listOf("SSID1", "SSID2") + ssids)
        // Assert
        composeTestRule.onNodeWithText("SSID1 (BSSID)").assertIsDisplayed()
    }

    @Test
    fun accessPointsScreenKeepsScrolledPositionWhenOrderChanges() {
        // Arrange
        val ssids = (1..20).map { "SSID$it" }
        var uiState by mutableStateOf(withAccessPoints(ssids))
        composeTestRule.setContent {
            AccessPointsScreen(uiState, onRefresh = {}, onGroupExpanded = {}, onGroupCollapsed = {})
        }
        composeTestRule.onNode(hasScrollAction()).performScrollToIndex(5)
        // Act
        uiState = withAccessPoints(listOf("SSID0") + ssids)
        // Assert
        composeTestRule.onNodeWithText("SSID6 (BSSID)").assertIsDisplayed()
        assertThat(composeTestRule.onAllNodesWithText("SSID0 (BSSID)").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointsScreenGroupExpanded() {
        // Arrange
        setContent(withUiState(false))
        // Act
        composeTestRule.onNode(groupIndicator).performClick()
        // Assert
        assertThat(expanded).containsExactly(group)
        assertThat(collapsed).isEmpty()
        assertThat(composeTestRule.onAllNodesWithText("OK").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointsScreenGroupCollapsed() {
        // Arrange
        setContent(withUiState(true))
        // Act
        composeTestRule.onNode(groupIndicator).performClick()
        // Assert
        assertThat(collapsed).containsExactly(group)
        assertThat(expanded).isEmpty()
        assertThat(composeTestRule.onAllNodesWithText("OK").fetchSemanticsNodes()).isEmpty()
    }

    @Test
    fun accessPointsScreenGroupExpandAction() {
        // Arrange
        setContent(withUiState(false))
        // Act
        composeTestRule.onNode(groupIndicator).performSemanticsAction(SemanticsActions.Expand)
        // Assert
        composeTestRule.onNode(groupIndicator).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Collapse))
        assertThat(expanded).containsExactly(group)
        assertThat(collapsed).isEmpty()
    }

    @Test
    fun accessPointsScreenGroupCollapseAction() {
        // Arrange
        setContent(withUiState(true))
        // Act
        composeTestRule.onNode(groupIndicator).performSemanticsAction(SemanticsActions.Collapse)
        // Assert
        composeTestRule.onNode(groupIndicator).assert(SemanticsMatcher.keyNotDefined(SemanticsActions.Expand))
        assertThat(collapsed).containsExactly(group)
        assertThat(expanded).isEmpty()
    }

    @Test
    fun accessPointsScreenRowIsOneNode() {
        // Act
        setContent(withUiState(false))
        // Assert
        composeTestRule.onNode(hasClickAction() and hasText("SSID2 (BSSID2)")).assert(hasText("CH"))
    }

    @Test
    fun accessPointsScreenPopup() {
        // Arrange
        setContent(withUiState(false))
        // Act
        composeTestRule.onNodeWithText("SSID2 (BSSID2)").performClick()
        // Assert
        assertThat(composeTestRule.onAllNodesWithText("SSID2 (BSSID2)").fetchSemanticsNodes()).hasSize(2)
        composeTestRule.onNodeWithText("OK").assertIsDisplayed()
    }

    @Test
    fun accessPointsScreenChildPopup() {
        // Arrange
        setContent(withUiState(true))
        // Act
        composeTestRule.onNodeWithText("SSID1 (BSSID1-1)").performClick()
        // Assert
        assertThat(composeTestRule.onAllNodesWithText("SSID1 (BSSID1-1)").fetchSemanticsNodes()).hasSize(2)
    }

    @Test
    fun accessPointsScreenPopupDismiss() {
        // Arrange
        setContent(withUiState(false))
        composeTestRule.onNodeWithText("SSID2 (BSSID2)").performClick()
        // Act
        composeTestRule.onNodeWithText("OK").performClick()
        // Assert
        assertThat(composeTestRule.onAllNodesWithText("OK").fetchSemanticsNodes()).isEmpty()
        assertThat(composeTestRule.onAllNodesWithText("SSID2 (BSSID2)").fetchSemanticsNodes()).hasSize(1)
    }

    @Test
    fun accessPointsScreenRefresh() {
        // Arrange
        setContent(withUiState(false))
        // Act
        composeTestRule.onNode(hasScrollAction()).performTouchInput { swipeDown() }
        // Assert
        composeTestRule.waitForIdle()
        assertThat(refreshCount).isEqualTo(1)
    }

    @Test
    fun accessPointsScreenPreview() {
        // Arrange
        composeTestRule.setContent { AccessPointsScreenPreview() }
        // Act
        composeTestRule.onNode(hasScrollAction()).performTouchInput { swipeDown() }
        composeTestRule.onAllNodes(groupIndicator)[0].performClick()
        composeTestRule.onAllNodes(groupIndicator)[1].performClick()
        composeTestRule.onNodeWithText("OFFICE (66:77:88:99:AA:BB)").performClick()
        // Assert
        composeTestRule.onNodeWithText("HOME (00:11:22:33:44:56)").assertIsDisplayed()
    }

    private fun setContent(uiState: AccessPointsUiState) {
        composeTestRule.setContent {
            AccessPointsScreen(
                uiState,
                onRefresh = { refreshCount++ },
                expanded::add,
                collapsed::add,
            )
        }
    }

    private fun withUiState(
        groupExpanded: Boolean,
        accessPointViewType: AccessPointViewType = AccessPointViewType.COMPLETE,
    ): AccessPointsUiState =
        AccessPointsUiState(
            listOf(AccessPointItem(group, groupExpanded, "SSID1"), AccessPointItem(single, false, "SSID2")),
            accessPointViewType,
        )

    private fun withAccessPoints(ssids: List<String>): AccessPointsUiState =
        AccessPointsUiState(ssids.map { AccessPointItem(WiFiDetail(WiFiIdentifier(it, "BSSID")), false, it) })
}
