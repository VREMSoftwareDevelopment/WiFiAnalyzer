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
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.about.AboutRoute
import com.vrem.wifianalyzer.export.Export
import com.vrem.wifianalyzer.settings.SettingsRoute
import com.vrem.wifianalyzer.vendor.VendorRoute
import com.vrem.wifianalyzer.wifi.accesspoint.AccessPointsRoute
import com.vrem.wifianalyzer.wifi.channelavailable.ChannelAvailableRoute
import com.vrem.wifianalyzer.wifi.channelgraph.ChannelGraphRoute
import com.vrem.wifianalyzer.wifi.channelrating.ChannelRatingRoute
import com.vrem.wifianalyzer.wifi.timegraph.TimeGraphRoute

val MAIN_NAVIGATION =
    listOf(
        NavigationMenu.ACCESS_POINTS,
        NavigationMenu.CHANNEL_RATING,
        NavigationMenu.CHANNEL_GRAPH,
        NavigationMenu.TIME_GRAPH,
    )

val NAVIGATION_GROUPS =
    listOf(
        MAIN_NAVIGATION,
        listOf(NavigationMenu.EXPORT, NavigationMenu.CHANNEL_AVAILABLE, NavigationMenu.VENDORS),
        listOf(NavigationMenu.SETTINGS, NavigationMenu.ABOUT),
    )

private val exportAction = ExportAction(Export())

enum class NavigationMenu(
    @get:DrawableRes @param:DrawableRes val icon: Int,
    @get:StringRes @param:StringRes val title: Int,
    val route: @Composable () -> Unit = {},
    val wiFiStatusVisible: Boolean = false,
    val wiFiBandVisible: Boolean = false,
    val filterVisible: Boolean = false,
    private val activate: (Activity, NavigationMenu) -> Unit = ::selectNavigationMenu,
) {
    ACCESS_POINTS(
        icon = R.drawable.ic_network_wifi,
        title = R.string.action_access_points,
        route = ::AccessPointsRoute,
        wiFiStatusVisible = true,
        filterVisible = true,
    ),
    CHANNEL_RATING(
        icon = R.drawable.ic_wifi_tethering,
        title = R.string.action_channel_rating,
        route = ::ChannelRatingRoute,
        wiFiStatusVisible = true,
        wiFiBandVisible = true,
    ),
    CHANNEL_GRAPH(
        icon = R.drawable.ic_insert_chart,
        title = R.string.action_channel_graph,
        route = ::ChannelGraphRoute,
        wiFiStatusVisible = true,
        wiFiBandVisible = true,
        filterVisible = true,
    ),
    TIME_GRAPH(
        icon = R.drawable.ic_show_chart,
        title = R.string.action_time_graph,
        route = ::TimeGraphRoute,
        wiFiStatusVisible = true,
        wiFiBandVisible = true,
        filterVisible = true,
    ),
    EXPORT(
        icon = R.drawable.ic_import_export,
        title = R.string.action_export,
        activate = { activity, _ -> exportAction.activate(activity) },
    ),
    CHANNEL_AVAILABLE(
        icon = R.drawable.ic_location_on,
        title = R.string.action_channel_available,
        route = ::ChannelAvailableRoute,
        wiFiStatusVisible = true,
    ),
    VENDORS(
        icon = R.drawable.ic_list,
        title = R.string.action_vendors,
        route = ::VendorRoute,
    ),
    SETTINGS(
        icon = R.drawable.ic_settings,
        title = R.string.action_settings,
        route = ::SettingsRoute,
    ),
    ABOUT(
        icon = R.drawable.ic_info_outline,
        title = R.string.action_about,
        route = ::AboutRoute,
    ),
    ;

    fun activateNavigationMenu(activity: Activity) = activate(activity, this)

    fun mainNavigation(): Boolean = MAIN_NAVIGATION.contains(this)
}

private fun selectNavigationMenu(
    activity: Activity,
    navigationMenu: NavigationMenu,
) {
    MainContext.INSTANCE.navigationMenuController.selectNavigationMenu(activity, navigationMenu)
}
