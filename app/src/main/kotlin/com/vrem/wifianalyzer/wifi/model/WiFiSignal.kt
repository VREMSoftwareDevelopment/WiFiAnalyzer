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
package com.vrem.wifianalyzer.wifi.model

import android.content.Context
import android.net.wifi.WifiInfo
import com.vrem.util.SPACE_SEPARATOR
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import java.util.Locale

private const val HASH_MULTIPLIER = 31
private const val DISTANCE_FORMAT = "~%.1fm"
private const val LEVEL_UNITS = "dBm"

data class WiFiSignalExtra(
    val is80211mc: Boolean = false,
    val wiFiStandard: WiFiStandard = WiFiStandard.UNKNOWN,
    val fastRoaming: List<FastRoaming> = listOf(),
) {
    fun wiFiStandardDisplay(context: Context): String = context.getString(wiFiStandard.fullResource)

    fun fastRoamingDisplay(context: Context): String =
        fastRoaming
            .map { fastRoaming -> context.getString(fastRoaming.textResource) }
            .filter { text -> text.isNotBlank() }
            .toList()
            .joinToString(String.SPACE_SEPARATOR)

    companion object {
        val EMPTY = WiFiSignalExtra()
    }
}

data class WiFiSignal(
    val primaryFrequency: Int = 0,
    val centerFrequency: Int = 0,
    val wiFiWidth: WiFiWidth = WiFiWidth.MHZ_20,
    val level: Int = 0,
    val extra: WiFiSignalExtra = WiFiSignalExtra.EMPTY,
) {
    val wiFiBand = WiFiBand.find(primaryFrequency)

    val wiFiChannelStart: WiFiChannel get() =
        wiFiBand.wiFiChannels.wiFiChannelByFrequency(
            centerFrequency - wiFiWidth.frequencyWidthHalf,
        )

    val wiFiChannelEnd: WiFiChannel get() =
        wiFiBand.wiFiChannels.wiFiChannelByFrequency(
            centerFrequency + wiFiWidth.frequencyWidthHalf,
        )

    val primaryWiFiChannel: WiFiChannel get() = wiFiBand.wiFiChannels.wiFiChannelByFrequency(primaryFrequency)

    val centerWiFiChannel: WiFiChannel get() = wiFiBand.wiFiChannels.wiFiChannelByFrequency(centerFrequency)

    val strength: Strength get() = Strength.fromRssi(level)

    val strengthColor: SemanticColor get() = Strength.colorForRssi(level)

    val distance: String get() =
        String.format(Locale.getDefault(), DISTANCE_FORMAT, calculateDistance(primaryFrequency, level))

    fun inRange(frequency: Int): Boolean = frequency in wiFiChannelStart.frequency..wiFiChannelEnd.frequency

    fun levelDisplay(): String = "$level$LEVEL_UNITS"

    fun primaryFrequencyDisplay(): String = "$primaryFrequency${WifiInfo.FREQUENCY_UNITS}"

    fun frequencyRangeDisplay(): String = "${wiFiChannelStart.frequency} - ${wiFiChannelEnd.frequency}"

    fun channelDisplay(): String {
        val primaryChannel = primaryWiFiChannel.channel
        val centerChannel = centerWiFiChannel.channel
        val channel = primaryChannel.toString()
        return if (primaryChannel != centerChannel) "$channel($centerChannel)" else channel
    }

    override fun equals(other: Any?): Boolean {
        if (this === other) return true
        if (javaClass != other?.javaClass) return false
        other as WiFiSignal
        if (primaryFrequency != other.primaryFrequency) return false
        return wiFiWidth == other.wiFiWidth
    }

    override fun hashCode(): Int = HASH_MULTIPLIER * primaryFrequency + wiFiWidth.hashCode()

    companion object {
        val EMPTY = WiFiSignal()
    }
}
