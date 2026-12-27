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
package com.vrem.wifianalyzer

import android.view.InputDevice
import android.view.MotionEvent
import android.view.View
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.test.espresso.Espresso.onView
import androidx.test.espresso.UiController
import androidx.test.espresso.ViewAction
import androidx.test.espresso.action.GeneralClickAction
import androidx.test.espresso.action.Press
import androidx.test.espresso.action.Tap
import androidx.test.espresso.matcher.ViewMatchers.isRoot
import com.vrem.wifianalyzer.wifi.graphutils.MIN_Y

private const val PAUSE_1_SECOND = 1000L
private const val PAUSE_20_SECONDS = 20000L
private const val PLOT_TOP_PERCENT = 0.015f
private const val PLOT_HEIGHT_PERCENT = 0.92f

/**
 * Custom Espresso ViewAction to wait for a given duration.
 */
fun waitFor(delay: Long): ViewAction =
    object : ViewAction {
        override fun getConstraints() = isRoot()

        override fun getDescription() = "Wait for $delay milliseconds."

        override fun perform(
            uiController: UiController,
            view: View?,
        ) {
            uiController.loopMainThreadForAtLeast(delay)
        }
    }

/**
 * Pauses the test execution for a short duration (1 second) using Espresso ViewAction.
 */
fun pauseShort() {
    onView(isRoot()).perform(waitFor(PAUSE_1_SECOND))
}

/**
 * Pauses the test execution for a long duration (20 seconds) using Espresso ViewAction.
 */
fun pauseLong() {
    onView(isRoot()).perform(waitFor(PAUSE_20_SECONDS))
}

const val CURRENT_CONNECTION = "Current connection"
const val PAUSE = "Pause"
const val PLAY = "Play"
const val FILTER = "Filter"
const val RESET = "Reset"
const val APPLY = "Apply"
const val UNMATCHED_SSID = "zzzqqq"

val inDrawer = hasAnyAncestor(SemanticsMatcher.expectValue(SemanticsProperties.PaneTitle, "Navigation menu"))

/**
 * Verifies that the current connection header is displayed.
 */
fun ComposeTestRule.verifyCurrentConnectionDisplayed() {
    onNodeWithText(CURRENT_CONNECTION).assertIsDisplayed()
}

/**
 * Navigates to a bottom navigation item by its label and pauses briefly.
 * @param title The label of the navigation item.
 */
fun ComposeTestRule.navigateToBottomNav(title: String) {
    onNode(hasText(title) and !isHeading() and !inDrawer).performClick()
    pauseShort()
}

/**
 * Verifies that the toolbar displays the expected title.
 * @param expectedTitle The expected toolbar title.
 */
fun ComposeTestRule.verifyToolbarTitle(expectedTitle: String) {
    onNode(hasText(expectedTitle) and isHeading()).assertIsDisplayed()
}

/**
 * Dismisses a Compose dialog with an "OK" button and verifies it is no longer displayed.
 */
fun ComposeTestRule.dismissPopup() {
    onNodeWithText("OK").assertIsDisplayed().performClick()
    waitForIdle()
    onNodeWithText("OK").assertDoesNotExist()
}

/**
 * Returns a ViewAction that clicks at a specific percentage position within window bounds.
 * @param bounds The bounds, in window coordinates, the percentages apply to.
 * @param xPercent The X position as a percentage (0.0 to 1.0).
 * @param yPercent The Y position as a percentage (0.0 to 1.0).
 * @return ViewAction that performs the click.
 */
private fun clickAtPosition(
    bounds: Rect,
    xPercent: Float,
    yPercent: Float,
): ViewAction =
    GeneralClickAction(
        Tap.SINGLE,
        { view ->
            val screenPos = IntArray(2)
            view.getLocationOnScreen(screenPos)
            val x = screenPos[0] + bounds.left + bounds.width * xPercent
            val y = screenPos[1] + bounds.top + bounds.height * yPercent
            floatArrayOf(x, y)
        },
        Press.FINGER,
        InputDevice.SOURCE_UNKNOWN,
        MotionEvent.BUTTON_PRIMARY,
    )

/**
 * Verifies that the graph is displayed.
 */
fun ComposeTestRule.verifyGraphDisplayed() {
    graphNode().assertIsDisplayed()
}

/**
 * Finds the graph's pull-to-refresh container, the outermost scrollable node outside the drawer.
 * @return The graph node.
 */
private fun ComposeTestRule.graphNode() = onAllNodes(hasScrollAction() and !inDrawer).onFirst()

/**
 * Returns the height of the connected access point's series line within the graph node.
 * @return The Y position as a percentage (0.0 to 1.0).
 */
private fun seriesLineHeightPercent(): Float {
    val mainContext = MainContext.INSTANCE
    val maximumY = mainContext.settings.graphMaximumY()
    val level =
        mainContext.scannerService
            .wiFiData()
            .value
            .connection()
            .wiFiSignal.level
            .coerceAtMost(maximumY)
    return PLOT_TOP_PERCENT + PLOT_HEIGHT_PERCENT * (maximumY - level) / (maximumY - MIN_Y)
}

/**
 * Presses the connected access point's series line, with a real press because only that opens the marker.
 * @param xPercent The X position as a percentage (0.0 to 1.0).
 */
fun ComposeTestRule.clickGraphAt(xPercent: Float) {
    val bounds = graphNode().fetchSemanticsNode().boundsInWindow
    onView(isRoot()).perform(clickAtPosition(bounds, xPercent, seriesLineHeightPercent()))
}

/**
 * Presses the bottom edge of the graph's plot.
 * @param xPercent The X position as a percentage (0.0 to 1.0).
 */
fun ComposeTestRule.clickGraphBottomEdgeAt(xPercent: Float) {
    val bounds = graphNode().fetchSemanticsNode().boundsInWindow
    onView(isRoot()).perform(clickAtPosition(bounds, xPercent, PLOT_TOP_PERCENT + PLOT_HEIGHT_PERCENT))
}

/**
 * Opens the navigation drawer, selects an item by its title and verifies the toolbar title.
 * @param title The title of the menu item, also the expected toolbar title.
 */
fun ComposeTestRule.selectMenuItem(title: String) {
    onNodeWithContentDescription("Open navigation drawer").performClick()
    waitForIdle()
    onNode(hasText(title) and inDrawer).performClick()
    waitForIdle()
    verifyToolbarTitle(title)
}

/**
 * Scrolls to a node with the given text and verifies it is displayed.
 * @param text The text of the node to scroll to.
 */
fun ComposeTestRule.scrollToAndVerify(text: String) {
    onNodeWithText(text).performScrollTo().assertIsDisplayed()
}

/**
 * Navigates to the Access Points (home) screen.
 */
fun ComposeTestRule.returnToHome() {
    navigateToBottomNav("Access Points")
}
