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
package com.vrem.wifianalyzer.wifi.predicate

import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.Predicate
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.Strength
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class PredicateTest {
    private val ssid = "SSID"
    private val wpa2 = "WPA2"

    private val settings: Settings = mock()

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings)
    }

    @Test
    fun makeAccessPointsPredicate() {
        // Arrange
        withSettings()
        // Act
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        // Assert
        assertThat(fixture).isNotNull()
        verifySettings()
    }

    @Test
    fun makeAccessPointsPredicateIsTrue() {
        // Arrange
        withSettings()
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        val wiFiDetail = withWiFiDetail(ssid, wpa2)
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
        verifySettings()
    }

    @Test
    fun makeAccessPointsPredicateWithSecurityToFalse() {
        // Arrange
        withSettings()
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        val wiFiDetail = withWiFiDetail(ssid, "WPA")
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isFalse
        verifySettings()
    }

    @Test
    fun makeAccessPointsPredicateWithSSIDToFalse() {
        // Arrange
        withSettings()
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        val wiFiDetail = withWiFiDetail("WIFI", wpa2)
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isFalse
        verifySettings()
    }

    @Test
    fun makeAccessPointsPredicateIsAllPredicate() {
        // Arrange
        val wiFiDetail = WiFiDetail.EMPTY
        withFullSettings()
        // Act
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        // Assert
        assertThat(fixture(wiFiDetail)).isTrue
        verifySettings()
    }

    @Test
    fun makeAccessPointsPredicateIsTrueWhenFullSet() {
        // Arrange
        withFullSettings()
        val wiFiDetail = withWiFiDetail(ssid, wpa2)
        val fixture: Predicate = makeAccessPointsPredicate(settings)
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
        verifySettings()
    }

    @Test
    fun makeOtherPredicate() {
        // Arrange
        doReturn(WiFiBand.GHZ5).whenever(settings).wiFiBand()
        doReturn(setOf(ssid, ssid)).whenever(settings).findSSIDs()
        doReturn(setOf(Strength.TWO, Strength.FOUR)).whenever(settings).findStrengths()
        doReturn(setOf(Security.WEP, Security.WPA2)).whenever(settings).findSecurities()
        // Act
        val fixture: Predicate = makeOtherPredicate(settings)
        // Assert
        assertThat(fixture).isNotNull()
        verify(settings).wiFiBand()
        verify(settings).findSSIDs()
        verify(settings).findStrengths()
        verify(settings).findSecurities()
    }

    private fun withFullSettings() {
        doReturn(setOf<String>()).whenever(settings).findSSIDs()
        doReturn(WiFiBand.entries.toSet()).whenever(settings).findWiFiBands()
        doReturn(Strength.entries.toSet()).whenever(settings).findStrengths()
        doReturn(Security.entries.toSet()).whenever(settings).findSecurities()
    }

    private fun withSettings() {
        doReturn(setOf(ssid, ssid)).whenever(settings).findSSIDs()
        doReturn(setOf(WiFiBand.GHZ2)).whenever(settings).findWiFiBands()
        doReturn(setOf(Strength.TWO, Strength.FOUR)).whenever(settings).findStrengths()
        doReturn(setOf(Security.WEP, Security.WPA2)).whenever(settings).findSecurities()
    }

    private fun verifySettings() {
        verify(settings).findSSIDs()
        verify(settings).findWiFiBands()
        verify(settings).findStrengths()
        verify(settings).findSecurities()
    }

    private fun withWiFiDetail(
        ssid: String,
        capabilities: String,
    ): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier(ssid, "bssid"),
            WiFiSecurity(capabilities),
            WiFiSignal(2445, 2445, WiFiWidth.MHZ_20, -40),
        )
}
