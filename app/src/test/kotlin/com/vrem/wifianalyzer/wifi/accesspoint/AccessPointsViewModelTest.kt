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

import com.vrem.wifianalyzer.MainDispatcherRule
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.model.GroupBy
import com.vrem.wifianalyzer.wifi.model.Predicate
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.SortBy
import com.vrem.wifianalyzer.wifi.model.Strength
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.MutableStateFlow
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class AccessPointsViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings: Settings = mock()
    private val scannerService: ScannerService = mock()
    private val wiFiData: WiFiData = mock()
    private val otherWiFiData: WiFiData = mock()
    private val wiFiDataState = MutableStateFlow(wiFiData)
    private val wiFiDetailWithChildren =
        WiFiDetail(
            WiFiIdentifier("SSID1", "BSSID1"),
            children = listOf(WiFiDetail(WiFiIdentifier("SSID1", "BSSID1-1"))),
        )
    private val wiFiDetail = WiFiDetail(WiFiIdentifier("SSID2", "BSSID2"))
    private val wiFiDetails = listOf(wiFiDetailWithChildren, wiFiDetail)
    private lateinit var fixture: AccessPointsViewModel

    @Before
    fun setUp() {
        doReturn(wiFiDataState).whenever(scannerService).wiFiData()
        withSettings(GroupBy.SSID)
        withWiFiDetails(wiFiData, GroupBy.SSID)
        fixture = AccessPointsViewModel(settings, scannerService)
    }

    @After
    fun tearDown() {
        verify(scannerService).wiFiData()
        verifyNoMoreInteractions(settings, scannerService, wiFiData, otherWiFiData)
    }

    @Test
    fun uiState() {
        // Act
        val actual = fixture.uiState.value
        // Assert
        assertThat(actual.accessPoints).isEqualTo(withAccessPoints(expanded = false))
        assertThat(actual.accessPointViewType).isEqualTo(AccessPointViewType.COMPLETE)
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifySettings(1)
    }

    @Test
    fun uiStateUpdatesOnWiFiData() {
        // Arrange
        val otherWiFiDetail = WiFiDetail(WiFiIdentifier("SSID3", "BSSID3"))
        doReturn(listOf(otherWiFiDetail))
            .whenever(otherWiFiData)
            .wiFiDetails(any<Predicate>(), eq(SortBy.SSID), eq(GroupBy.SSID))
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value.accessPoints).containsExactly(AccessPointItem(otherWiFiDetail, false, "SSID3"))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifyWiFiDetails(otherWiFiData, GroupBy.SSID, 1)
        verifySettings(2)
    }

    @Test
    fun uiStateUpdatesOnSignalChange() {
        // Arrange
        val strongerWiFiDetail = WiFiDetail(wiFiDetail.wiFiIdentifier, wiFiSignal = WiFiSignal(level = -40))
        doReturn(listOf(wiFiDetailWithChildren, strongerWiFiDetail))
            .whenever(otherWiFiData)
            .wiFiDetails(any<Predicate>(), eq(SortBy.SSID), eq(GroupBy.SSID))
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        val actual = fixture.uiState.value.accessPoints[1]
        assertThat(actual.wiFiDetail).isSameAs(strongerWiFiDetail)
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifyWiFiDetails(otherWiFiData, GroupBy.SSID, 1)
        verifySettings(2)
    }

    @Test
    fun uiStateAccessPointViewType() {
        // Arrange
        doReturn(AccessPointViewType.COMPACT).whenever(settings).accessPointView()
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value.accessPointViewType).isEqualTo(AccessPointViewType.COMPACT)
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifyWiFiDetails(otherWiFiData, GroupBy.SSID, 1)
        verifySettings(2)
    }

    @Test
    fun refresh() {
        // Act
        fixture.refresh()
        // Assert
        verify(scannerService).update()
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifySettings(1)
    }

    @Test
    fun onGroupExpanded() {
        // Act
        fixture.onGroupExpanded(wiFiDetailWithChildren)
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(withAccessPoints(expanded = true))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 2)
        verifySettings(2)
    }

    @Test
    fun onGroupCollapsed() {
        // Arrange
        fixture.onGroupExpanded(wiFiDetailWithChildren)
        // Act
        fixture.onGroupCollapsed(wiFiDetailWithChildren)
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(withAccessPoints(expanded = false))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 3)
        verifySettings(3)
    }

    @Test
    fun onGroupExpandedWithNoChildrenDoesNothing() {
        // Act
        fixture.onGroupExpanded(wiFiDetail)
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(withAccessPoints(expanded = false))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifySettings(1)
    }

    @Test
    fun onGroupCollapsedWithNoChildrenDoesNothing() {
        // Arrange
        fixture.onGroupExpanded(wiFiDetailWithChildren)
        // Act
        fixture.onGroupCollapsed(wiFiDetail)
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(withAccessPoints(expanded = true))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 2)
        verifySettings(2)
    }

    @Test
    fun uiStateWithGroupByNone() {
        // Arrange
        withSettings(GroupBy.NONE)
        withWiFiDetails(otherWiFiData, GroupBy.NONE)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value.accessPoints)
            .isEqualTo(withAccessPoints(expanded = false, "SSID1 (BSSID1)", "SSID2 (BSSID2)"))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 1)
        verifyWiFiDetails(otherWiFiData, GroupBy.NONE, 1)
        verifySettings(2)
    }

    @Test
    fun uiStateClearsExpandedWhenGroupByChanges() {
        // Arrange
        fixture.onGroupExpanded(wiFiDetailWithChildren)
        withSettings(GroupBy.CHANNEL)
        withWiFiDetails(otherWiFiData, GroupBy.CHANNEL)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(withAccessPoints(expanded = false, "0", "0"))
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 2)
        verifyWiFiDetails(otherWiFiData, GroupBy.CHANNEL, 2)
        verifySettings(4)
    }

    @Test
    fun uiStateKeepsExpandedWhenGroupByIsSame() {
        // Arrange
        fixture.onGroupExpanded(wiFiDetailWithChildren)
        val expected = withAccessPoints(expanded = true)
        withWiFiDetails(otherWiFiData, GroupBy.SSID)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value.accessPoints).isEqualTo(expected)
        verifyWiFiDetails(wiFiData, GroupBy.SSID, 2)
        verifyWiFiDetails(otherWiFiData, GroupBy.SSID, 1)
        verifySettings(3)
    }

    private fun withAccessPoints(
        expanded: Boolean,
        groupKey: String = "SSID1",
        key: String = "SSID2",
    ): List<AccessPointItem> =
        listOf(AccessPointItem(wiFiDetailWithChildren, expanded, groupKey), AccessPointItem(wiFiDetail, false, key))

    private fun withSettings(groupBy: GroupBy) {
        doReturn(SortBy.SSID).whenever(settings).sortBy()
        doReturn(groupBy).whenever(settings).groupBy()
        doReturn(WiFiBand.entries.toSet()).whenever(settings).findWiFiBands()
        doReturn(Strength.entries.toSet()).whenever(settings).findStrengths()
        doReturn(Security.entries.toSet()).whenever(settings).findSecurities()
        doReturn(AccessPointViewType.COMPLETE).whenever(settings).accessPointView()
    }

    private fun withWiFiDetails(
        wiFiData: WiFiData,
        groupBy: GroupBy,
    ) {
        doReturn(wiFiDetails).whenever(wiFiData).wiFiDetails(any<Predicate>(), eq(SortBy.SSID), eq(groupBy))
    }

    private fun verifyWiFiDetails(
        wiFiData: WiFiData,
        groupBy: GroupBy,
        count: Int,
    ) {
        verify(wiFiData, times(count)).wiFiDetails(any<Predicate>(), eq(SortBy.SSID), eq(groupBy))
    }

    private fun verifySettings(count: Int) {
        verify(settings, times(count)).sortBy()
        verify(settings, times(count)).groupBy()
        verify(settings, times(count)).findSSIDs()
        verify(settings, times(count)).findWiFiBands()
        verify(settings, times(count)).findStrengths()
        verify(settings, times(count)).findSecurities()
        verify(settings, times(count)).accessPointView()
    }
}
