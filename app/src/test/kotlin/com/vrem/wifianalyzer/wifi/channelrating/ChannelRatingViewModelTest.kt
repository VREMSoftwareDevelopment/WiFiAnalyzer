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
package com.vrem.wifianalyzer.wifi.channelrating

import com.vrem.wifianalyzer.MainDispatcherRule
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.ChannelRating
import com.vrem.wifianalyzer.wifi.model.Predicate
import com.vrem.wifianalyzer.wifi.model.SortBy
import com.vrem.wifianalyzer.wifi.model.Strength
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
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

private const val COUNTRY_CODE = "US"

class ChannelRatingViewModelTest {
    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val settings: Settings = mock()
    private val scannerService: ScannerService = mock()
    private val channelRating: ChannelRating = mock()
    private val wiFiData: WiFiData = mock()
    private val otherWiFiData: WiFiData = mock()
    private val wiFiDataState = MutableStateFlow(wiFiData)
    private val wiFiDetails = listOf(WiFiDetail(WiFiIdentifier("SSID1", "BSSID1")))
    private val otherWiFiDetails = listOf(WiFiDetail(WiFiIdentifier("SSID2", "BSSID2")))
    private lateinit var fixture: ChannelRatingViewModel

    @Before
    fun setUp() {
        doReturn(wiFiDataState).whenever(scannerService).wiFiData()
        doReturn(COUNTRY_CODE).whenever(settings).countryCode()
        withWiFiBand(WiFiBand.GHZ2, wiFiData, wiFiDetails, 1, Strength.FOUR)
        fixture = ChannelRatingViewModel(settings, scannerService, channelRating)
    }

    @After
    fun tearDown() {
        verify(scannerService).wiFiData()
        verifyNoMoreInteractions(settings, scannerService, channelRating, wiFiData, otherWiFiData)
    }

    @Test
    fun uiState() {
        // Act
        val actual = fixture.uiState.value
        // Assert
        assertThat(actual).isEqualTo(withUiState(WiFiBand.GHZ2, 1, Strength.FOUR.reverse()))
        verifyWiFiBand(WiFiBand.GHZ2, wiFiData, wiFiDetails)
        verify(settings).wiFiBand()
        verify(settings).countryCode()
    }

    @Test
    fun uiStateUpdatesOnWiFiData() {
        // Arrange
        withWiFiBand(WiFiBand.GHZ5, otherWiFiData, otherWiFiDetails, 2, Strength.ONE)
        // Act
        wiFiDataState.value = otherWiFiData
        // Assert
        assertThat(fixture.uiState.value).isEqualTo(withUiState(WiFiBand.GHZ5, 2, Strength.ONE.reverse()))
        verifyWiFiBand(WiFiBand.GHZ2, wiFiData, wiFiDetails)
        verifyWiFiBand(WiFiBand.GHZ5, otherWiFiData, otherWiFiDetails)
        verify(settings, times(2)).wiFiBand()
        verify(settings, times(2)).countryCode()
    }

    @Test
    fun refresh() {
        // Act
        fixture.refresh()
        // Assert
        verify(scannerService).update()
        verifyWiFiBand(WiFiBand.GHZ2, wiFiData, wiFiDetails)
        verify(settings).wiFiBand()
        verify(settings).countryCode()
    }

    private fun wiFiChannels(wiFiBand: WiFiBand): List<WiFiChannel> =
        wiFiBand.wiFiChannels.availableChannels(wiFiBand, COUNTRY_CODE)

    private fun withBestChannels(wiFiBand: WiFiBand): List<ChannelAPCount> =
        listOf(ChannelAPCount(wiFiChannels(wiFiBand)[0], WiFiWidth.MHZ_20, 0))

    private fun withWiFiBand(
        wiFiBand: WiFiBand,
        wiFiData: WiFiData,
        wiFiDetails: List<WiFiDetail>,
        count: Int,
        strength: Strength,
    ) {
        val wiFiChannels = wiFiChannels(wiFiBand)
        doReturn(wiFiBand).whenever(settings).wiFiBand()
        doReturn(wiFiDetails).whenever(wiFiData).wiFiDetails(any<Predicate>(), eq(SortBy.STRENGTH))
        wiFiChannels.forEach {
            doReturn(count).whenever(channelRating).count(it)
            doReturn(strength).whenever(channelRating).strength(it)
        }
        val bestChannels = withBestChannels(wiFiBand)
        doReturn(bestChannels).whenever(channelRating).bestChannels(wiFiBand, wiFiChannels)
    }

    private fun withUiState(
        wiFiBand: WiFiBand,
        count: Int,
        strength: Strength,
    ): ChannelRatingUiState =
        ChannelRatingUiState(
            wiFiBand,
            wiFiChannels(wiFiBand).map {
                ChannelRatingItem(it, wiFiBand.wiFiChannels.wiFiWidthByChannel(it.channel), count, strength)
            },
            withBestChannels(wiFiBand),
        )

    private fun verifyWiFiBand(
        wiFiBand: WiFiBand,
        wiFiData: WiFiData,
        wiFiDetails: List<WiFiDetail>,
    ) {
        val wiFiChannels = wiFiChannels(wiFiBand)
        verify(wiFiData).wiFiDetails(any<Predicate>(), eq(SortBy.STRENGTH))
        verify(channelRating).wiFiDetails(wiFiDetails)
        wiFiChannels.forEach {
            verify(channelRating).count(it)
            verify(channelRating).strength(it)
        }
        verify(channelRating).bestChannels(wiFiBand, wiFiChannels)
    }
}
