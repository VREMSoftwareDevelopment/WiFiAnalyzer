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
import androidx.activity.ComponentActivity
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.get
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.timegraph.TimeGraphAdapter
import kotlinx.coroutines.flow.MutableStateFlow
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.never
import org.mockito.kotlin.spy
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class GraphRouteTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val scannerService = MainContextHelper.INSTANCE.scannerService
    private val wiFiData = MutableStateFlow(WiFiData.EMPTY)
    private val graphAdapter = spy(TimeGraphAdapter())
    private val shown = mutableStateOf(true)

    @Before
    fun setUp() {
        doReturn(wiFiData).whenever(scannerService).wiFiData()
    }

    @After
    fun tearDown() {
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun graphRouteUpdatesGraphs() {
        // Act
        showRoute()
        // Assert
        verify(graphAdapter).update(graphViewModel().uiState.value)
        verify(graphAdapter, never()).destroy()
    }

    @Test
    fun leaveDestroysGraphs() {
        // Arrange
        showRoute()
        // Act
        shown.value = false
        composeTestRule.waitForIdle()
        // Assert
        verify(graphAdapter).destroy()
    }

    private fun graphViewModel(): GraphViewModel = ViewModelProvider.create(composeTestRule.activity).get()

    private fun showRoute() {
        composeTestRule.setContent {
            if (shown.value) {
                GraphRoute(graphAdapterFactory = { graphAdapter })
            }
        }
        composeTestRule.waitForIdle()
    }
}
