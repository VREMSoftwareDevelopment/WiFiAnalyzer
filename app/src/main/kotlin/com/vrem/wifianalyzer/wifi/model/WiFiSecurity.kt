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

import android.annotation.SuppressLint
import android.content.Context
import android.net.wifi.ScanResult
import android.net.wifi.WifiInfo
import android.os.Build
import androidx.annotation.DrawableRes
import androidx.annotation.RequiresApi
import androidx.annotation.StringRes
import com.vrem.util.EMPTY
import com.vrem.util.SPACE_SEPARATOR
import com.vrem.util.buildMinVersionT
import com.vrem.wifianalyzer.R
import java.util.Locale

private val EXTRAS_WPA3 = listOf("SAE", "EAP_SUITE_B_192", "OWE")
private val CAPABILITY_SEPARATOR = Regex("[^A-Z0-9_]")

private fun List<Any>.bracketed(): String = joinToString(String.SPACE_SEPARATOR, "[", "]")

enum class Security(
    @get:DrawableRes @param:DrawableRes val imageResource: Int,
    @get:StringRes @param:StringRes val textResource: Int,
    val extras: List<String> = listOf(),
) {
    NONE(R.drawable.ic_lock_open, R.string.security_none),
    WPS(R.drawable.ic_lock_outline, R.string.security_wps),
    WEP(R.drawable.ic_lock_outline, R.string.security_wep),
    WPA(R.drawable.ic_lock, R.string.security_wpa),
    WPA2(R.drawable.ic_lock, R.string.security_wpa2),
    WPA3(R.drawable.ic_lock, R.string.security_wpa3, EXTRAS_WPA3),
}

typealias SecurityTypeId = Int

@SuppressLint("InlinedApi")
enum class WiFiSecurityType(
    val securityTypeId: SecurityTypeId,
    @get:StringRes @param:StringRes val textResource: Int,
    val security: Security = Security.NONE,
) {
    UNKNOWN(WifiInfo.SECURITY_TYPE_UNKNOWN, R.string.security_type_unknown),
    OPEN(WifiInfo.SECURITY_TYPE_OPEN, R.string.security_type_open),
    WEP(WifiInfo.SECURITY_TYPE_WEP, R.string.security_type_wep, Security.WEP),
    PSK(WifiInfo.SECURITY_TYPE_PSK, R.string.security_type_psk),
    EAP(WifiInfo.SECURITY_TYPE_EAP, R.string.security_type_eap),
    SAE(WifiInfo.SECURITY_TYPE_SAE, R.string.security_type_sae, Security.WPA3),
    EAP_WPA3_ENTERPRISE_192_BIT(
        WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE_192_BIT,
        R.string.security_type_eap_wpa3_enterprise_192_bit,
        Security.WPA3,
    ),
    OWE(WifiInfo.SECURITY_TYPE_OWE, R.string.security_type_owe, Security.WPA3),
    WAPI_PSK(WifiInfo.SECURITY_TYPE_WAPI_PSK, R.string.security_type_wapi_psk),
    WAPI_CERT(WifiInfo.SECURITY_TYPE_WAPI_CERT, R.string.security_type_wapi_cert),
    EAP_WPA3_ENTERPRISE(
        WifiInfo.SECURITY_TYPE_EAP_WPA3_ENTERPRISE,
        R.string.security_type_eap_wpa3_enterprise,
        Security.WPA3,
    ),
    OSEN(WifiInfo.SECURITY_TYPE_OSEN, R.string.security_type_osen),
    PASSPOINT_R1_R2(WifiInfo.SECURITY_TYPE_PASSPOINT_R1_R2, R.string.security_type_passpoint_r1_r2),
    PASSPOINT_R3(WifiInfo.SECURITY_TYPE_PASSPOINT_R3, R.string.security_type_passpoint_r3),
    SECURITY_TYPE_DPP(WifiInfo.SECURITY_TYPE_DPP, R.string.security_type_dpp),
    ;

    companion object {
        fun findOne(securityTypeId: SecurityTypeId) =
            entries.firstOrNull { it.securityTypeId == securityTypeId } ?: UNKNOWN

        fun findAll(securityTypes: List<Int>): Set<WiFiSecurityType> = securityTypes.map { findOne(it) }.toSet()

        fun find(scanResult: ScanResult): List<Int> =
            if (buildMinVersionT()) {
                securityTypeValues(scanResult)
            } else {
                listOf()
            }

        @RequiresApi(Build.VERSION_CODES.TIRAMISU)
        private fun securityTypeValues(scanResult: ScanResult) = scanResult.securityTypes.asList()
    }
}

data class WiFiSecurity(
    val capabilities: String = String.EMPTY,
    val securityTypes: List<Int> = listOf(),
) {
    val security: Security get() = securities.first()

    val securities: Set<Security>
        get() = (transformCapabilities() + transformSecurityTypes()).toSortedSet().ifEmpty { setOf(Security.NONE) }

    val wiFiSecurityTypes: Set<WiFiSecurityType> get() = WiFiSecurityType.findAll(securityTypes)

    fun securitiesDisplay(): String = securities.toList().bracketed()

    fun wiFiSecurityTypesDisplay(context: Context): String =
        wiFiSecurityTypes
            .map { securityType -> context.getString(securityType.textResource) }
            .filter { text -> text.isNotBlank() }
            .toList()
            .bracketed()

    private fun transformCapabilities(): Set<Security> =
        capabilities
            .uppercase(Locale.getDefault())
            .split(CAPABILITY_SEPARATOR)
            .filter { it.isNotBlank() && it != Security.NONE.name }
            .mapNotNull { transformCapability(it) }
            .toSet()

    private fun transformCapability(name: String) =
        Security.entries.firstOrNull { security -> security.name == name }
            ?: Security.entries.firstOrNull { security -> security.extras.contains(name) }

    private fun transformSecurityTypes(): Set<Security> =
        wiFiSecurityTypes.filter { it.security != Security.NONE }.map { it.security }.toSet()

    companion object {
        val EMPTY = WiFiSecurity()
    }
}
