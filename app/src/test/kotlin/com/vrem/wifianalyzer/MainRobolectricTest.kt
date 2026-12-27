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

import android.Manifest
import android.app.Application
import android.os.Build
import android.os.Looper
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.isHeading
import androidx.compose.ui.test.junit4.v2.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.navigation.NavigationMenu
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Robolectric
import org.robolectric.Shadows
import org.robolectric.android.controller.ActivityController
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class MainRobolectricTest {
    @get:Rule
    val composeTestRule = createEmptyComposeRule()

    private val pause = "Pause"
    private val play = "Play"
    private val filter = "Filter"

    private lateinit var activityController: ActivityController<MainActivity>
    private lateinit var activity: MainActivity

    @Before
    fun setUp() {
        val application = ApplicationProvider.getApplicationContext<Application>()
        val shadowApplication = Shadows.shadowOf(application)
        shadowApplication.grantPermissions(
            Manifest.permission.ACCESS_COARSE_LOCATION,
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_WIFI_STATE,
            Manifest.permission.CHANGE_WIFI_STATE,
        )
        activityController =
            Robolectric
                .buildActivity(MainActivity::class.java)
                .create()
                .start()
                .resume()
                .visible()
        activity = activityController.get()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
    }

    @After
    fun tearDown() {
        activityController.destroy()
    }

    @Test
    fun navigation() {
        fun selectMenuItem(navigationMenu: NavigationMenu) {
            val expectedTitle = activity.getString(navigationMenu.title)
            activity.onNavigationMenuSelected(navigationMenu)
            Shadows.shadowOf(Looper.getMainLooper()).idle()
            composeTestRule.onNode(hasText(expectedTitle) and isHeading()).assertIsDisplayed()
        }

        fun selectMenuItemAndGoBack(navigationMenu: NavigationMenu) {
            selectMenuItem(navigationMenu)
            activity.onBackPressedDispatcher.onBackPressed()
            Shadows.shadowOf(Looper.getMainLooper()).idle()
        }

        listOf(
            NavigationMenu.CHANNEL_RATING,
            NavigationMenu.CHANNEL_GRAPH,
            NavigationMenu.TIME_GRAPH,
            NavigationMenu.ACCESS_POINTS,
            NavigationMenu.CHANNEL_AVAILABLE,
            NavigationMenu.VENDORS,
        ).forEach { selectMenuItem(it) }

        listOf(
            NavigationMenu.SETTINGS,
            NavigationMenu.ABOUT,
        ).forEach { selectMenuItemAndGoBack(it) }
    }

    @Test
    fun scanner() {
        // Arrange
        composeTestRule.onNodeWithContentDescription(pause).performClick()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        // Act
        composeTestRule.onNodeWithContentDescription(play).performClick()
        Shadows.shadowOf(Looper.getMainLooper()).idle()
        // Assert
        composeTestRule.onNodeWithContentDescription(pause).assertIsDisplayed()
    }

    @Test
    fun filter() {
        // Arrange
        composeTestRule.onNodeWithContentDescription(filter).performClick()
        composeTestRule.onNode(isDialog()).assertIsDisplayed()
        // Act
        composeTestRule.onNodeWithText("Close").performClick()
        // Assert
        composeTestRule.onNode(isDialog()).assertDoesNotExist()
    }
}
