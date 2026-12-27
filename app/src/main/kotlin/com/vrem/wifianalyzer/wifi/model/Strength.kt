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

import androidx.annotation.DrawableRes
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.SemanticColor

private const val RSSI_EXCELLENT = -67
private const val RSSI_GOOD = -70

enum class Strength(
    @get:DrawableRes @param:DrawableRes val imageResource: Int,
    val color: SemanticColor,
) {
    ZERO(R.drawable.ic_signal_wifi_0_bar, SemanticColor.ERROR),
    ONE(R.drawable.ic_signal_wifi_1_bar, SemanticColor.WARNING),
    TWO(R.drawable.ic_signal_wifi_2_bar, SemanticColor.WARNING),
    THREE(R.drawable.ic_signal_wifi_3_bar, SemanticColor.SUCCESS),
    FOUR(R.drawable.ic_signal_wifi_4_bar, SemanticColor.SUCCESS),
    ;

    fun weak(): Boolean = ZERO == this

    fun reverse(): Strength = entries[entries.lastIndex - ordinal]

    companion object {
        fun fromRssi(rssi: Int): Strength = entries[calculateSignalLevel(rssi, entries.size)]

        /**
         * RSSI thresholds are based on common Wi-Fi signal quality guidelines:
         * - -67 dBm or higher: Excellent signal (mapped to [SemanticColor.SUCCESS])
         * - -70 dBm to -68 dBm: Good signal (mapped to [SemanticColor.WARNING])
         * - Below -70 dBm: Weak or poor signal (mapped to [SemanticColor.ERROR])
         */
        fun colorForRssi(rssi: Int): SemanticColor =
            when {
                rssi >= RSSI_EXCELLENT -> SemanticColor.SUCCESS
                rssi >= RSSI_GOOD -> SemanticColor.WARNING
                else -> SemanticColor.ERROR
            }
    }
}
