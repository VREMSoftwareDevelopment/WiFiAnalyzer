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
package com.vrem.wifianalyzer.wifi.timegraph

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.RobolectricUtil
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.graphutils.DataPoint
import com.vrem.wifianalyzer.wifi.graphutils.GraphWrapper
import com.vrem.wifianalyzer.wifi.graphutils.PLACEHOLDER_DETAIL
import com.vrem.wifianalyzer.wifi.model.WiFiAdditional
import com.vrem.wifianalyzer.wifi.model.WiFiConnection
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.inOrder
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config

private const val LEVEL_MAX = 0

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class DataManagerTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val bssid = "BSSID"
    private val level = -40
    private val graphWrapper: GraphWrapper = mock()
    private val timeGraphCache: TimeGraphCache = mock()
    private val fixture = DataManager(timeGraphCache)

    @Test
    fun reset() {
        // Arrange
        fixture.scanCount = 5
        fixture.xValue = 10
        // Act
        fixture.reset(graphWrapper)
        // Assert
        assertThat(fixture.scanCount).isEqualTo(0)
        assertThat(fixture.xValue).isEqualTo(0)
        inOrder(graphWrapper) {
            verify(graphWrapper).updateSeries(PLACEHOLDER_DETAIL, emptyList(), false)
            verify(graphWrapper).reset()
        }
        verify(timeGraphCache).reset()
    }

    @Test
    fun addSeriesDataIncreaseXValue() {
        // Arrange
        assertThat(fixture.xValue).isEqualTo(0)
        // Act
        fixture.addSeriesData(graphWrapper, listOf(), LEVEL_MAX)
        // Assert
        assertThat(fixture.xValue).isEqualTo(1)
    }

    @Test
    fun addSeriesDataIncreaseCounts() {
        // Arrange
        assertThat(fixture.scanCount).isEqualTo(0)
        // Act
        fixture.addSeriesData(graphWrapper, listOf(), LEVEL_MAX)
        // Assert
        assertThat(fixture.scanCount).isEqualTo(1)
    }

    @Test
    fun addSeriesDataAddsPointToPlaceholder() {
        // Arrange
        fixture.scanCount = 2
        fixture.xValue = 3
        // Act
        fixture.addSeriesData(graphWrapper, listOf(), LEVEL_MAX)
        // Assert
        verify(graphWrapper).appendToSeries(PLACEHOLDER_DETAIL, DataPoint(3, -110), 2, false)
    }

    @Test
    fun addSeriesDataCallsAddDataAndAdjustData() {
        // Arrange
        val wiFiDetails = withWiFiDetails()
        val wiFiDetailsSet = wiFiDetails.toSet()
        // Act
        fixture.addSeriesData(graphWrapper, wiFiDetails, LEVEL_MAX)
        // Assert
        wiFiDetailsSet.forEach {
            verify(graphWrapper).newSeries(it)
        }
        verify(graphWrapper).differenceSeries(wiFiDetailsSet)
        verify(graphWrapper).flushData()
    }

    @Test
    fun addSeriesDoesNotIncreasesScanCountWhenLimitIsReached() {
        // Arrange
        fixture.scanCount = 200
        // Act
        fixture.addSeriesData(graphWrapper, listOf(), LEVEL_MAX)
        // Assert
        assertThat(fixture.scanCount).isEqualTo(200)
    }

    @Test
    fun adjustDataTracksDisappearedNetworks() {
        // Arrange
        fixture.scanCount = 2
        fixture.xValue = 3
        val wiFiDetails: Set<WiFiDetail> = setOf()
        val difference = withWiFiDetails()
        doReturn(difference).whenever(graphWrapper).differenceSeries(wiFiDetails)
        // Act
        fixture.adjustData(graphWrapper, wiFiDetails)
        // Assert
        difference.forEach {
            verify(graphWrapper).appendPoint(it, DataPoint(3, -110), 2)
            verify(timeGraphCache).add(it)
        }
        verify(timeGraphCache).clear()
    }

    @Test
    fun newSeries() {
        // Arrange
        val wiFiDetails = withWiFiDetails().toSet()
        val moreWiFiDetails = withMoreWiFiDetails().toSet()
        doReturn(moreWiFiDetails).whenever(timeGraphCache).active()
        // Act
        val actual = fixture.newSeries(wiFiDetails)
        // Assert
        assertThat(actual).containsAll(wiFiDetails)
        assertThat(actual).containsAll(moreWiFiDetails)
        verify(timeGraphCache).active()
    }

    @Test
    fun addDataToExistingSeries() {
        // Arrange
        val scanCount = fixture.scanCount
        val xValue = fixture.xValue
        val wiFiDetail = withWiFiDetail("SSID")
        val dataPoint = DataPoint(xValue, level)
        doReturn(false).whenever(graphWrapper).newSeries(wiFiDetail)
        // Act
        fixture.addData(graphWrapper, wiFiDetail, LEVEL_MAX)
        // Assert
        verify(graphWrapper).newSeries(wiFiDetail)
        verify(graphWrapper).appendToSeries(
            wiFiDetail,
            dataPoint,
            scanCount,
            wiFiDetail.wiFiAdditional.wiFiConnection.connected,
        )
        verify(timeGraphCache).reset(wiFiDetail)
    }

    @Test
    fun addDataToExistingSeriesExpectLevelToEqualToLevelMax() {
        // Arrange
        val expectedLevel = level - 10
        val scanCount = fixture.scanCount
        val xValue = fixture.xValue
        val wiFiDetail = withWiFiDetail("SSID")
        val dataPoint = DataPoint(xValue, expectedLevel)
        doReturn(false).whenever(graphWrapper).newSeries(wiFiDetail)
        // Act
        fixture.addData(graphWrapper, wiFiDetail, expectedLevel)
        // Assert
        verify(graphWrapper).appendToSeries(
            wiFiDetail,
            dataPoint,
            scanCount,
            wiFiDetail.wiFiAdditional.wiFiConnection.connected,
        )
    }

    @Test
    fun addDataNewSeries() {
        // Arrange
        val xValue = fixture.xValue
        val wiFiDetail = makeWiFiDetailConnected("SSID")
        val dataPoint = DataPoint(xValue, level)
        doReturn(true).whenever(graphWrapper).newSeries(wiFiDetail)
        // Act
        fixture.addData(graphWrapper, wiFiDetail, LEVEL_MAX)
        // Assert
        verify(graphWrapper).newSeries(wiFiDetail)
        verify(timeGraphCache).reset(wiFiDetail)
        verify(graphWrapper).addSeries(
            wiFiDetail,
            listOf(dataPoint),
            wiFiDetail.wiFiAdditional.wiFiConnection.connected,
        )
    }

    private fun makeWiFiDetailConnected(ssid: String): WiFiDetail {
        val wiFiIdentifier = WiFiIdentifier(ssid, bssid)
        val wiFiConnection = WiFiConnection(wiFiIdentifier, "IPADDRESS", 11)
        val wiFiAdditional = WiFiAdditional("VendorName", wiFiConnection)
        return WiFiDetail(wiFiIdentifier, WiFiSecurity.EMPTY, withWiFiSignal(), wiFiAdditional)
    }

    private fun withWiFiSignal(): WiFiSignal = WiFiSignal(2455, 2455, WiFiWidth.MHZ_20, level)

    private fun withWiFiDetail(ssid: String): WiFiDetail =
        WiFiDetail(WiFiIdentifier(ssid, bssid), WiFiSecurity.EMPTY, withWiFiSignal())

    private fun withWiFiDetails(): List<WiFiDetail> =
        listOf(makeWiFiDetailConnected("SSID1"), withWiFiDetail("SSID2"), withWiFiDetail("SSID3"))

    private fun withMoreWiFiDetails(): List<WiFiDetail> = listOf(withWiFiDetail("SSID4"), withWiFiDetail("SSID5"))
}
