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
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.FastRoaming
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import com.vrem.wifianalyzer.wifi.model.WiFiSignalExtra
import com.vrem.wifianalyzer.wifi.model.WiFiStandard
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ExportTest {
    private val name = "name"
    private val date = Date()

    private val context: Context = mock()
    private val applicationContext: Context = mock()
    private val exportIntent: ExportIntent = mock()
    private val intent: Intent = mock()
    private val fixture = Export(exportIntent)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context, exportIntent, intent, applicationContext)
    }

    @Test
    fun export() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        val title = title(timestamp)
        val data = data(timestamp)
        doReturn(applicationContext).whenever(context).applicationContext
        doReturn(name).whenever(applicationContext).getString(R.string.action_access_points)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        doReturn(intent).whenever(exportIntent).intent(title, data)
        // Act
        val actual = fixture.export(context, wiFiDetails, date)
        // Assert
        assertThat(actual).isEqualTo(intent)
        verify(context).applicationContext
        verify(applicationContext).getString(R.string.action_access_points)
        verify(applicationContext, times(count)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count)).getString(FastRoaming.FR_802_11R.textResource)
        verify(exportIntent).intent(title, data)
    }

    @Test
    fun timestamp() {
        // Arrange
        val expected = timestamp(date)
        // Act
        val actual = fixture.timestamp(date)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun data() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val count = wiFiDetails.size
        val timestamp = timestamp(date)
        val expected = data(timestamp)
        doReturn("802.11AC").whenever(applicationContext).getString(WiFiStandard.AC.fullResource)
        doReturn("802.11R").whenever(applicationContext).getString(FastRoaming.FR_802_11R.textResource)
        // Act
        val actual = fixture.data(applicationContext, wiFiDetails, timestamp)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(applicationContext, times(count)).getString(WiFiStandard.AC.fullResource)
        verify(applicationContext, times(count)).getString(FastRoaming.FR_802_11R.textResource)
    }

    @Test
    fun title() {
        // Arrange
        val timestamp = timestamp(date)
        val expected = "$name-$timestamp"
        doReturn(name).whenever(applicationContext).getString(R.string.action_access_points)
        // Act
        val actual = fixture.title(applicationContext, timestamp)
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(applicationContext).getString(R.string.action_access_points)
    }

    private fun title(timestamp: String): String = "$name-$timestamp"

    private fun data(timestamp: String): String =
        "Time Stamp|SSID|BSSID|Strength|Primary Channel|Primary Frequency|Center Channel|Center Frequency|" +
            "Width (Range)|Distance|802.11mc|Security|Standard|FastRoaming\n" +
            timestamp +
            "|SSID10|BSSID10|-10dBm|3|2422MHz|5|2432MHz|40MHz (2412 - 2452)|~0.0m|true|capabilities10|802.11AC|" +
            "802.11R\n" +
            timestamp +
            "|SSID20|BSSID20|-20dBm|5|2432MHz|7|2442MHz|40MHz (2422 - 2462)|~0.1m|true|capabilities20|802.11AC|" +
            "802.11R\n" +
            timestamp +
            "|SSID30|BSSID30|-30dBm|7|2442MHz|9|2452MHz|40MHz (2432 - 2472)|~0.3m|true|capabilities30|802.11AC|" +
            "802.11R\n"

    private fun timestamp(date: Date): String = SimpleDateFormat("yyyy/MM/dd-HH:mm:ss", Locale.US).format(date)

    private fun withWiFiDetails(): List<WiFiDetail> = listOf(withWiFiDetail(10), withWiFiDetail(20), withWiFiDetail(30))

    private fun withWiFiDetail(offset: Int): WiFiDetail {
        val wiFiSignalExtra = WiFiSignalExtra(true, WiFiStandard.AC, listOf(FastRoaming.FR_802_11R))
        val wiFiSignal = WiFiSignal(2412 + offset, 2422 + offset, WiFiWidth.MHZ_40, -offset, wiFiSignalExtra)
        val wiFiIdentifier = WiFiIdentifier("SSID$offset", "BSSID$offset")
        val wiFiSecurity = WiFiSecurity("capabilities$offset")
        return WiFiDetail(wiFiIdentifier, wiFiSecurity, wiFiSignal)
    }
}
