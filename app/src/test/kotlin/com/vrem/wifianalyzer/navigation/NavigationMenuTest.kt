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
package com.vrem.wifianalyzer.navigation

import android.app.Activity
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.about.AboutRoute
import com.vrem.wifianalyzer.settings.SettingsRoute
import com.vrem.wifianalyzer.vendor.VendorRoute
import com.vrem.wifianalyzer.wifi.accesspoint.AccessPointsRoute
import com.vrem.wifianalyzer.wifi.channelavailable.ChannelAvailableRoute
import com.vrem.wifianalyzer.wifi.channelgraph.ChannelGraphRoute
import com.vrem.wifianalyzer.wifi.channelrating.ChannelRatingRoute
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.timegraph.TimeGraphRoute
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

private const val NO_DATA = "No Data"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class NavigationMenuTest {
    private val activity: Activity = mock()
    private val navigationMenuController = MainContextHelper.INSTANCE.navigationMenuController
    private val scannerService = MainContextHelper.INSTANCE.scannerService
    private val messageRequest = MainContextHelper.INSTANCE.messageRequest

    @After
    fun tearDown() {
        verifyNoMoreInteractions(navigationMenuController, scannerService, messageRequest)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun groupFeature() {
        assertThat(MAIN_NAVIGATION).containsExactly(
            NavigationMenu.ACCESS_POINTS,
            NavigationMenu.CHANNEL_RATING,
            NavigationMenu.CHANNEL_GRAPH,
            NavigationMenu.TIME_GRAPH,
        )
    }

    @Test
    fun navigationMenu() {
        assertThat(NavigationMenu.entries).hasSize(9)
    }

    @Test
    fun route() {
        // Act & Assert
        assertRoute(NavigationMenu.ACCESS_POINTS, ::AccessPointsRoute)
        assertRoute(NavigationMenu.CHANNEL_RATING, ::ChannelRatingRoute)
        assertRoute(NavigationMenu.CHANNEL_GRAPH, ::ChannelGraphRoute)
        assertRoute(NavigationMenu.TIME_GRAPH, ::TimeGraphRoute)
        assertRoute(NavigationMenu.CHANNEL_AVAILABLE, ::ChannelAvailableRoute)
        assertRoute(NavigationMenu.VENDORS, ::VendorRoute)
        assertRoute(NavigationMenu.SETTINGS, ::SettingsRoute)
        assertRoute(NavigationMenu.ABOUT, ::AboutRoute)
    }

    @Test
    fun activateNavigationMenuExportRunsExportAndSelectsNothing() {
        // Arrange
        doReturn(MutableStateFlow(WiFiData.EMPTY)).whenever(scannerService).wiFiData()
        doReturn(NO_DATA).whenever(activity).getString(R.string.no_data)
        // Act
        NavigationMenu.EXPORT.activateNavigationMenu(activity)
        // Assert
        verify(scannerService).wiFiData()
        verify(messageRequest).show(NO_DATA)
    }

    @Test
    fun activateNavigationMenuSelectsNavigationMenuInMainContextController() {
        // Act
        NavigationMenu.VENDORS.activateNavigationMenu(activity)
        // Assert
        verify(navigationMenuController).selectNavigationMenu(activity, NavigationMenu.VENDORS)
    }

    @Test
    fun title() {
        // Act & Assert
        assertThat(NavigationMenu.ACCESS_POINTS.title).isEqualTo(R.string.action_access_points)
        assertThat(NavigationMenu.CHANNEL_RATING.title).isEqualTo(R.string.action_channel_rating)
        assertThat(NavigationMenu.CHANNEL_GRAPH.title).isEqualTo(R.string.action_channel_graph)
        assertThat(NavigationMenu.TIME_GRAPH.title).isEqualTo(R.string.action_time_graph)
        assertThat(NavigationMenu.EXPORT.title).isEqualTo(R.string.action_export)
        assertThat(NavigationMenu.CHANNEL_AVAILABLE.title).isEqualTo(R.string.action_channel_available)
        assertThat(NavigationMenu.VENDORS.title).isEqualTo(R.string.action_vendors)
        assertThat(NavigationMenu.SETTINGS.title).isEqualTo(R.string.action_settings)
        assertThat(NavigationMenu.ABOUT.title).isEqualTo(R.string.action_about)
    }

    @Test
    fun wiFiBandVisible() {
        // Act & Assert
        assertThat(NavigationMenu.ACCESS_POINTS.wiFiBandVisible).isFalse
        assertThat(NavigationMenu.CHANNEL_RATING.wiFiBandVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_GRAPH.wiFiBandVisible).isTrue
        assertThat(NavigationMenu.TIME_GRAPH.wiFiBandVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_AVAILABLE.wiFiBandVisible).isFalse
        assertThat(NavigationMenu.VENDORS.wiFiBandVisible).isFalse
        assertThat(NavigationMenu.EXPORT.wiFiBandVisible).isFalse
        assertThat(NavigationMenu.SETTINGS.wiFiBandVisible).isFalse
        assertThat(NavigationMenu.ABOUT.wiFiBandVisible).isFalse
    }

    @Test
    fun icon() {
        // Assert
        assertThat(NavigationMenu.ACCESS_POINTS.icon).isEqualTo(R.drawable.ic_network_wifi)
        assertThat(NavigationMenu.CHANNEL_RATING.icon).isEqualTo(R.drawable.ic_wifi_tethering)
        assertThat(NavigationMenu.CHANNEL_GRAPH.icon).isEqualTo(R.drawable.ic_insert_chart)
        assertThat(NavigationMenu.TIME_GRAPH.icon).isEqualTo(R.drawable.ic_show_chart)
        assertThat(NavigationMenu.EXPORT.icon).isEqualTo(R.drawable.ic_import_export)
        assertThat(NavigationMenu.CHANNEL_AVAILABLE.icon).isEqualTo(R.drawable.ic_location_on)
        assertThat(NavigationMenu.VENDORS.icon).isEqualTo(R.drawable.ic_list)
        assertThat(NavigationMenu.SETTINGS.icon).isEqualTo(R.drawable.ic_settings)
        assertThat(NavigationMenu.ABOUT.icon).isEqualTo(R.drawable.ic_info_outline)
    }

    @Test
    fun mainNavigation() {
        // Act
        val actual = NavigationMenu.entries.filter { it.mainNavigation() }
        // Assert
        assertThat(actual).containsExactly(
            NavigationMenu.ACCESS_POINTS,
            NavigationMenu.CHANNEL_RATING,
            NavigationMenu.CHANNEL_GRAPH,
            NavigationMenu.TIME_GRAPH,
        )
    }

    @Test
    fun filterVisible() {
        // Act & Assert
        assertThat(NavigationMenu.ACCESS_POINTS.filterVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_RATING.filterVisible).isFalse
        assertThat(NavigationMenu.CHANNEL_GRAPH.filterVisible).isTrue
        assertThat(NavigationMenu.TIME_GRAPH.filterVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_AVAILABLE.filterVisible).isFalse
        assertThat(NavigationMenu.VENDORS.filterVisible).isFalse
        assertThat(NavigationMenu.EXPORT.filterVisible).isFalse
        assertThat(NavigationMenu.SETTINGS.filterVisible).isFalse
        assertThat(NavigationMenu.ABOUT.filterVisible).isFalse
    }

    @Test
    fun navigationGroups() {
        // Act & Assert
        assertThat(NAVIGATION_GROUPS).containsExactly(
            MAIN_NAVIGATION,
            listOf(NavigationMenu.EXPORT, NavigationMenu.CHANNEL_AVAILABLE, NavigationMenu.VENDORS),
            listOf(NavigationMenu.SETTINGS, NavigationMenu.ABOUT),
        )
    }

    @Test
    fun navigationGroupsHoldEveryMenuOnce() {
        // Act & Assert
        assertThat(NAVIGATION_GROUPS.flatten()).containsExactlyInAnyOrder(*NavigationMenu.entries.toTypedArray())
    }

    @Test
    fun wiFiStatusVisible() {
        // Act & Assert
        assertThat(NavigationMenu.ACCESS_POINTS.wiFiStatusVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_RATING.wiFiStatusVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_GRAPH.wiFiStatusVisible).isTrue
        assertThat(NavigationMenu.TIME_GRAPH.wiFiStatusVisible).isTrue
        assertThat(NavigationMenu.CHANNEL_AVAILABLE.wiFiStatusVisible).isTrue
        assertThat(NavigationMenu.VENDORS.wiFiStatusVisible).isFalse
        assertThat(NavigationMenu.EXPORT.wiFiStatusVisible).isFalse
        assertThat(NavigationMenu.SETTINGS.wiFiStatusVisible).isFalse
        assertThat(NavigationMenu.ABOUT.wiFiStatusVisible).isFalse
    }

    private fun assertRoute(
        navigationMenu: NavigationMenu,
        expected: @Composable () -> Unit,
    ) {
        assertThat(navigationMenu.route).isEqualTo(expected)
    }
}
