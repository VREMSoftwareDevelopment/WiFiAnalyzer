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

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.RobolectricUtil
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class WiFiSecurityTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity

    @Test
    fun wiFiSecurityTypes() {
        // Arrange
        val fixture = WiFiSecurity(securityTypes = WiFiSecurityTypeTest.ALL)
        val expected = WiFiSecurityType.entries.toSet()
        // Act
        val actual: Set<WiFiSecurityType> = fixture.wiFiSecurityTypes
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun securitiesDisplay() {
        // Arrange
        val fixture = WiFiSecurity("[WPS-capabilities][WPA2-XYZ][XYZ-FT]", WiFiSecurityTypeTest.ALL)
        // Act
        val actual = fixture.securitiesDisplay()
        // Assert
        assertThat(actual).isEqualTo("[WPS WEP WPA2 WPA3]")
    }

    @Test
    fun securitiesDisplayWithNoSecurity() {
        // Act
        val actual = WiFiSecurity.EMPTY.securitiesDisplay()
        // Assert
        assertThat(actual).isEqualTo("[NONE]")
    }

    @Test
    fun wiFiSecurityTypesDisplay() {
        // Arrange
        val fixture = WiFiSecurity(securityTypes = WiFiSecurityTypeTest.ALL)
        val expected =
            "[DPP EAP OPEN OSEN PASSPOINT_R1_R2 PASSPOINT_R3 PSK WAPI_CERT WAPI_PSK WEP EAP_WPA3_ENTERPRISE EAP_WPA3_ENTERPRISE_192_BIT OWE SAE]"
        // Act
        val actual = fixture.wiFiSecurityTypesDisplay(mainActivity.applicationContext)
        // Assert
        assertThat(actual).isEqualTo(expected)
    }
}
