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
package com.vrem.wifianalyzer.export

import android.content.Context
import android.content.Intent
import android.net.wifi.WifiInfo
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val TIME_STAMP_FORMAT = "yyyy/MM/dd-HH:mm:ss"
private const val FIELD_SEPARATOR = "|"
private const val LINE_END = "\n"

class Export(
    private val exportIntent: ExportIntent = ExportIntent(),
) {
    private val header =
        listOf(
            "Time Stamp",
            "SSID",
            "BSSID",
            "Strength",
            "Primary Channel",
            "Primary Frequency",
            "Center Channel",
            "Center Frequency",
            "Width (Range)",
            "Distance",
            "802.11mc",
            "Security",
            "Standard",
            "FastRoaming",
        ).joinToString(FIELD_SEPARATOR, postfix = LINE_END)

    fun export(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
    ): Intent = export(context, wiFiDetails, Date())

    fun export(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        date: Date,
    ): Intent {
        val applicationContext: Context = context.applicationContext
        val timestamp = timestamp(date)
        val title = title(applicationContext, timestamp)
        val data = data(applicationContext, wiFiDetails, timestamp)
        return exportIntent.intent(title, data)
    }

    fun data(
        context: Context,
        wiFiDetails: List<WiFiDetail>,
        timestamp: String,
    ): String =
        header + wiFiDetails.joinToString(separator = String.EMPTY, transform = toExportString(context, timestamp))

    fun title(
        context: Context,
        timestamp: String,
    ): String {
        val title: String = context.getString(R.string.action_access_points)
        return "$title-$timestamp"
    }

    fun timestamp(date: Date): String = SimpleDateFormat(TIME_STAMP_FORMAT, Locale.US).format(date)

    private fun toExportString(
        context: Context,
        timestamp: String,
    ): (WiFiDetail) -> String =
        {
            with(it) {
                listOf(
                    timestamp,
                    wiFiIdentifier.ssid,
                    wiFiIdentifier.bssid,
                    wiFiSignal.levelDisplay(),
                    wiFiSignal.primaryWiFiChannel.channel,
                    wiFiSignal.primaryFrequencyDisplay(),
                    wiFiSignal.centerWiFiChannel.channel,
                    "${wiFiSignal.centerFrequency}${WifiInfo.FREQUENCY_UNITS}",
                    "${wiFiSignal.wiFiWidth.frequencyWidth}${WifiInfo.FREQUENCY_UNITS} " +
                        "(${wiFiSignal.frequencyRangeDisplay()})",
                    wiFiSignal.distance,
                    wiFiSignal.extra.is80211mc,
                    wiFiSecurity.capabilities,
                    wiFiSignal.extra.wiFiStandardDisplay(context),
                    wiFiSignal.extra.fastRoamingDisplay(context),
                ).joinToString(FIELD_SEPARATOR, postfix = LINE_END)
            }
        }
}
