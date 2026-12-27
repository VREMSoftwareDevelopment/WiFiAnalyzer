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

import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.WiFiDetail
import com.vrem.wifianalyzer.wifi.model.WiFiIdentifier
import com.vrem.wifianalyzer.wifi.model.WiFiSecurity
import com.vrem.wifianalyzer.wifi.model.WiFiSignal
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class SecurityPredicateTest {
    @Test
    fun securityPredicateWithFoundWPAValue() {
        // Arrange
        val wiFiDetail = withWiFiDetail()
        val fixture = Security.WPA.predicate()
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun securityPredicateWithFoundWEPValue() {
        // Arrange
        val wiFiDetail = withWiFiDetail()
        val fixture = Security.WEP.predicate()
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun securityPredicateWithFoundNoneValue() {
        // Arrange
        val wiFiDetail = withWiFiDetailWithNoSecurity()
        val fixture = Security.NONE.predicate()
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isTrue
    }

    @Test
    fun securityPredicateWithNotFoundValue() {
        // Arrange
        val wiFiDetail = withWiFiDetail()
        val fixture = Security.WPA2.predicate()
        // Act
        val actual = fixture(wiFiDetail)
        // Assert
        assertThat(actual).isFalse
    }

    private fun withWiFiDetail(): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("ssid", "bssid"),
            WiFiSecurity("ess-wep-wpa"),
            WiFiSignal(2455, 2455, WiFiWidth.MHZ_20, 1),
        )

    private fun withWiFiDetailWithNoSecurity(): WiFiDetail =
        WiFiDetail(
            WiFiIdentifier("ssid", "bssid"),
            WiFiSecurity("ess"),
            WiFiSignal(2455, 2455, WiFiWidth.MHZ_20, 1),
        )
}
