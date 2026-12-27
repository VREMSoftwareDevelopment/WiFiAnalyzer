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
package com.vrem.wifianalyzer.wifi.detail

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import com.vrem.wifianalyzer.wifi.model.WiFiDetail

typealias AccessPointContent = @Composable (WiFiDetail, Modifier, @Composable () -> Unit) -> Unit

val completeContent: AccessPointContent =
    { wiFiDetail, modifier, indicator -> AccessPointComplete(wiFiDetail, modifier, indicator) }

val compactContent: AccessPointContent =
    { wiFiDetail, modifier, indicator -> AccessPointCompact(wiFiDetail, modifier, indicator) }

enum class AccessPointViewType(
    val accessPoint: AccessPointContent,
) {
    COMPLETE(completeContent),
    COMPACT(compactContent),
}
