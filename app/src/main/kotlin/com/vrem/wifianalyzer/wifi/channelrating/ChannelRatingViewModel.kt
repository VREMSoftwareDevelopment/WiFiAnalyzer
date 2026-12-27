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

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.model.ChannelRating
import com.vrem.wifianalyzer.wifi.model.SortBy
import com.vrem.wifianalyzer.wifi.model.WiFiData
import com.vrem.wifianalyzer.wifi.predicate.predicate
import com.vrem.wifianalyzer.wifi.scanner.ScannerService
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

@OpenClass
class ChannelRatingViewModel(
    private val settings: Settings = MainContext.INSTANCE.settings,
    private val scannerService: ScannerService = MainContext.INSTANCE.scannerService,
    private val channelRating: ChannelRating = ChannelRating(),
) : ViewModel() {
    val uiState: StateFlow<ChannelRatingUiState> =
        scannerService
            .wiFiData()
            .map(::uiState)
            .stateIn(viewModelScope, SharingStarted.Eagerly, ChannelRatingUiState())

    fun refresh(): Unit = scannerService.update()

    private fun uiState(wiFiData: WiFiData): ChannelRatingUiState {
        val wiFiBand = settings.wiFiBand()
        val wiFiChannels = wiFiBand.wiFiChannels.availableChannels(wiFiBand, settings.countryCode())
        channelRating.wiFiDetails(wiFiData.wiFiDetails(wiFiBand.predicate(), SortBy.STRENGTH))
        val channels = wiFiChannels.map { channelRatingItem(wiFiBand, it) }
        return ChannelRatingUiState(wiFiBand, channels, channelRating.bestChannels(wiFiBand, wiFiChannels))
    }

    private fun channelRatingItem(
        wiFiBand: WiFiBand,
        wiFiChannel: WiFiChannel,
    ): ChannelRatingItem =
        ChannelRatingItem(
            wiFiChannel,
            wiFiBand.wiFiChannels.wiFiWidthByChannel(wiFiChannel.channel),
            channelRating.count(wiFiChannel),
            channelRating.strength(wiFiChannel).reverse(),
        )
}
