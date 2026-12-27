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

import android.net.wifi.WifiInfo
import android.os.Build
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test
import org.junit.experimental.runners.Enclosed
import org.junit.runner.RunWith
import org.robolectric.ParameterizedRobolectricTestRunner
import org.robolectric.ParameterizedRobolectricTestRunner.Parameters
import org.robolectric.annotation.Config

@RunWith(Enclosed::class)
class WiFiSecurityParameterizedTest {
    @RunWith(ParameterizedRobolectricTestRunner::class)
    @Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
    class SecuritiesByWiFiSecurity(
        private val wiFiSecurity: WiFiSecurity,
        private val expected: Set<Security>,
    ) {
        @Test
        fun securities() {
            // Act
            val actual = wiFiSecurity.securities
            // Assert
            assertThat(actual).isEqualTo(expected)
        }

        companion object {
            @JvmStatic
            @Parameters(name = "{index}: {0} -> {1}")
            fun data() =
                listOf(
                    arrayOf(WiFiSecurity(), setOf(Security.NONE)),
                    arrayOf(
                        WiFiSecurity("WPA-WPA2-WPA-WEP-YZX-WPA3-WPS-WPA2-NONE"),
                        setOf(Security.WPS, Security.WEP, Security.WPA, Security.WPA2, Security.WPA3),
                    ),
                    arrayOf(
                        WiFiSecurity("WPA-[FT/WPA2]-[WPA]-[WEP-FT/SAE+TST][KPG-WPS-NONE]EAP_SUITE_B_192"),
                        setOf(Security.WPS, Security.WEP, Security.WPA, Security.WPA2, Security.WPA3),
                    ),
                    arrayOf(WiFiSecurity(securityTypes = WiFiSecurityTypeTest.ALL), setOf(Security.WEP, Security.WPA3)),
                    arrayOf(WiFiSecurity(securityTypes = WiFiSecurityTypeTest.WEP), setOf(Security.WEP)),
                    arrayOf(WiFiSecurity(securityTypes = WiFiSecurityTypeTest.WPA3), setOf(Security.WPA3)),
                    arrayOf(WiFiSecurity(securityTypes = WiFiSecurityTypeTest.NONE), setOf(Security.NONE)),
                    arrayOf(WiFiSecurity("YZX-NONE", WiFiSecurityTypeTest.NONE), setOf(Security.NONE)),
                    arrayOf(
                        WiFiSecurity(
                            "WPA-WPA2-WPA-YZX-WPS-NONE",
                            listOf(WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE, WifiInfo.SECURITY_TYPE_WEP),
                        ),
                        setOf(Security.WPS, Security.WEP, Security.WPA, Security.WPA2, Security.WPA3),
                    ),
                )
        }
    }

    @RunWith(ParameterizedRobolectricTestRunner::class)
    @Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
    class SecurityByWiFiSecurity(
        private val security: Security,
        private val wiFiSecurities: List<WiFiSecurity>,
    ) {
        @Test
        fun security() {
            // Arrange
            val expected = wiFiSecurities.associateWith { security }
            // Act
            val actual = wiFiSecurities.associateWith { it.security }
            // Assert
            assertThat(actual).isEqualTo(expected)
        }

        companion object {
            @JvmStatic
            @Parameters(name = "{index}: {0} -> {1}")
            fun data() =
                listOf(
                    arrayOf(
                        Security.NONE,
                        listOf(
                            WiFiSecurity(),
                            WiFiSecurity("xyz"),
                            WiFiSecurity("ESS"),
                            WiFiSecurity(securityTypes = WiFiSecurityTypeTest.NONE),
                            WiFiSecurity("xyz", WiFiSecurityTypeTest.NONE),
                        ),
                    ),
                    arrayOf(
                        Security.WPS,
                        listOf(
                            WiFiSecurity("WPA3-WPA2+WPA[ESS]WEP[]WPS-NONE"),
                            WiFiSecurity("WPA3-WPA2+WPA[ESS]WEP[]WPS"),
                            WiFiSecurity("WPS", WiFiSecurityTypeTest.ALL),
                        ),
                    ),
                    arrayOf(
                        Security.WEP,
                        listOf(
                            WiFiSecurity("WPA3-WPA2+WPA[ESS]WEP[]"),
                            WiFiSecurity(securityTypes = WiFiSecurityTypeTest.WEP),
                            WiFiSecurity("WEP", WiFiSecurityTypeTest.ALL),
                        ),
                    ),
                    arrayOf(
                        Security.WPA,
                        listOf(
                            WiFiSecurity("WPA3-WPA2+WPA[ESS]"),
                            WiFiSecurity("WPA", WiFiSecurityTypeTest.NONE + WiFiSecurityTypeTest.WPA3),
                        ),
                    ),
                    arrayOf(
                        Security.WPA2,
                        listOf(
                            WiFiSecurity("WPA3-WPA2+[ESS]"),
                            WiFiSecurity("WPA2", WiFiSecurityTypeTest.NONE + WiFiSecurityTypeTest.WPA3),
                        ),
                    ),
                    arrayOf(
                        Security.WPA3,
                        listOf(
                            WiFiSecurity("WPA3+[ESS]"),
                            WiFiSecurity("[FT/SAE]+ESS"),
                            WiFiSecurity("[RSN-EAP_SUITE_B_192-GCMP-56][ESS][MFPR][MFPC]"),
                            WiFiSecurity("[RSN-SAE-CCMP][ESS]"),
                            WiFiSecurity("[RSN-EAP_SUITE_B_192-CCMP][ESS]"),
                            WiFiSecurity("[RSN-OWE-CCMP][ESS]"),
                            WiFiSecurity(securityTypes = WiFiSecurityTypeTest.WPA3),
                            WiFiSecurity("WPA3", WiFiSecurityTypeTest.NONE),
                        ),
                    ),
                )
        }
    }
}
