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

import androidx.annotation.DrawableRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.LazyListState
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.HorizontalDivider
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.collapse
import androidx.compose.ui.semantics.expand
import androidx.compose.ui.semantics.semantics
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.RefreshContainer
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.detail.WiFiDetailDialog
import com.vrem.wifianalyzer.wifi.detail.closePopup
import com.vrem.wifianalyzer.wifi.detail.showPopup
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSignal

@Composable
fun AccessPointsScreen(
    uiState: AccessPointsUiState,
    onRefresh: () -> Unit,
    onGroupExpanded: (WiFiDetail) -> Unit,
    onGroupCollapsed: (WiFiDetail) -> Unit,
) {
    val popup = remember { mutableStateOf<WiFiDetail?>(null) }
    val listState = rememberLazyListState()
    SideEffect(keepAtTop(listState))
    RefreshContainer(onRefresh, Modifier.fillMaxSize()) {
        LazyColumn(
            Modifier.fillMaxSize(),
            listState,
            content = accessPointRows(uiState, popup, onGroupExpanded, onGroupCollapsed),
        )
    }
    popup.value?.let { WiFiDetailDialog(it, closePopup(popup)) }
}

private fun keepAtTop(listState: LazyListState): () -> Unit =
    {
        if (!listState.canScrollBackward) listState.requestScrollToItem(0)
    }

private fun accessPointRows(
    uiState: AccessPointsUiState,
    popup: MutableState<WiFiDetail?>,
    onGroupExpanded: (WiFiDetail) -> Unit,
    onGroupCollapsed: (WiFiDetail) -> Unit,
): LazyListScope.() -> Unit =
    {
        val accessPoints = uiState.accessPoints
        items(accessPoints.size, { accessPoints[it].key }) {
            AccessPointGroup(
                accessPoints[it],
                uiState.accessPointViewType,
                popup,
                groupIndicator(accessPoints[it], onGroupExpanded, onGroupCollapsed),
            )
        }
    }

@Composable
private fun AccessPointGroup(
    accessPointItem: AccessPointItem,
    accessPointViewType: AccessPointViewType,
    popup: MutableState<WiFiDetail?>,
    indicator: @Composable () -> Unit,
) {
    Column {
        accessPointViewType.accessPoint(
            accessPointItem.wiFiDetail,
            Modifier.clickable(onClick = showPopup(popup, accessPointItem.wiFiDetail)),
            indicator,
        )
        HorizontalDivider()
        children(accessPointItem).forEach {
            key(it.wiFiIdentifier.title) {
                accessPointViewType.accessPoint(
                    it,
                    Modifier
                        .clickable(onClick = showPopup(popup, it))
                        .padding(start = Spacing.extraLarge),
                    {},
                )
                HorizontalDivider()
            }
        }
    }
}

private fun children(accessPointItem: AccessPointItem): List<WiFiDetail> =
    if (accessPointItem.expanded) accessPointItem.wiFiDetail.children else emptyList()

private fun groupIndicator(
    accessPointItem: AccessPointItem,
    onGroupExpanded: (WiFiDetail) -> Unit,
    onGroupCollapsed: (WiFiDetail) -> Unit,
): @Composable () -> Unit {
    val wiFiDetail = accessPointItem.wiFiDetail
    if (!wiFiDetail.hasChildren) return {}
    return if (accessPointItem.expanded) {
        indicator(R.drawable.ic_expand_less, Modifier.collapseGroup { onGroupCollapsed(wiFiDetail) })
    } else {
        indicator(R.drawable.ic_expand_more, Modifier.expandGroup { onGroupExpanded(wiFiDetail) })
    }
}

private fun indicator(
    @DrawableRes icon: Int,
    modifier: Modifier,
): @Composable () -> Unit = { Image(painterResource(icon), null, modifier) }

private fun Modifier.expandGroup(onExpand: () -> Unit): Modifier =
    clickable(onClick = onExpand).semantics {
        expand {
            onExpand()
            true
        }
    }

private fun Modifier.collapseGroup(onCollapse: () -> Unit): Modifier =
    clickable(onClick = onCollapse).semantics {
        collapse {
            onCollapse()
            true
        }
    }

@LightDarkPreviews
@Composable
fun AccessPointsScreenPreview() {
    val child =
        WiFiDetail(
            WiFiIdentifier("HOME", "00:11:22:33:44:56"),
            wiFiSignal = WiFiSignal(5180, 5190, WiFiWidth.MHZ_40, -62),
        )
    val group =
        WiFiDetail(
            WiFiIdentifier("HOME", "00:11:22:33:44:55"),
            wiFiSignal = WiFiSignal(2437, 2437, WiFiWidth.MHZ_20, -48),
            children = listOf(child),
        )
    val office =
        WiFiDetail(
            WiFiIdentifier("OFFICE", "66:77:88:99:AA:BB"),
            wiFiSignal = WiFiSignal(5745, 5775, WiFiWidth.MHZ_80, -81),
            children = listOf(WiFiDetail(WiFiIdentifier("OFFICE", "66:77:88:99:AA:BC"))),
        )
    val accessPoints = listOf(AccessPointItem(group, true, "HOME"), AccessPointItem(office, false, "OFFICE"))
    val uiState = AccessPointsUiState(accessPoints)
    WiFiAnalyzerTheme {
        AccessPointsScreen(uiState, onRefresh = {}, onGroupExpanded = {}, onGroupCollapsed = {})
    }
}
