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
package com.vrem.wifianalyzer.settings

import com.vrem.annotation.OpenClass
import com.vrem.util.EMPTY
import com.vrem.util.buildMinVersionQ
import com.vrem.util.findByLegacyLanguageTag
import com.vrem.util.findOne
import com.vrem.util.findSet
import com.vrem.util.findSupportedLanguage
import com.vrem.util.ordinals
import com.vrem.util.toLegacyLanguageTag
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.model.GroupBy
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.SortBy
import com.vrem.wifianalyzer.wifi.model.Strength
import kotlinx.coroutines.flow.Flow
import java.util.Locale
import kotlin.enums.EnumEntries

private const val SCAN_SPEED_DEFAULT = 5
private const val GRAPH_Y_MULTIPLIER = -10
private const val GRAPH_Y_DEFAULT = 2
private const val CACHE_TYPE1 = -611889960
private const val CACHE_TYPE2 = 763443211
private const val CACHE_TYPE3 = 1684422982
private const val CACHE_TYPE4 = 1684482361

@OpenClass
class Settings(
    private val repository: Repository,
    private val appLocales: AppLocales,
) {
    fun changes(): Flow<Any> = repository.changes(R.string.selected_menu_key)

    fun reset() {
        repository.clear()
        saveLanguageTag(String.EMPTY)
    }

    fun scanSpeed(): Int = repository.stringAsInteger(R.string.scan_speed_key, SCAN_SPEED_DEFAULT)

    fun saveScanSpeed(scanSpeed: Int): Unit = repository.save(R.string.scan_speed_key, scanSpeed)

    fun cacheOff(): Boolean = repository.boolean(R.string.cache_off_key, false)

    fun saveCacheOff(cacheOff: Boolean): Unit = repository.save(R.string.cache_off_key, cacheOff)

    private val cacheAvailableDefault: Boolean by lazy {
        val value =
            runCatching {
                MainContext.INSTANCE.applicationContext.packageName
                    .hashCode()
            }.getOrDefault(CACHE_TYPE1)
        value == CACHE_TYPE1 || value == CACHE_TYPE2 || value == CACHE_TYPE3 || value == CACHE_TYPE4
    }

    fun cacheAvailable(): Boolean = repository.boolean(R.string.cache_available_key, cacheAvailableDefault)

    fun graphMaximumY(): Int = graphMaximumYIndex() * GRAPH_Y_MULTIPLIER

    fun graphMaximumYIndex(): Int = repository.stringAsInteger(R.string.graph_maximum_y_key, GRAPH_Y_DEFAULT)

    fun saveGraphMaximumYIndex(index: Int): Unit = repository.save(R.string.graph_maximum_y_key, index)

    fun saveWiFiBand(wiFiBand: WiFiBand): Unit = settingsSave(R.string.wifi_band_key, wiFiBand)

    fun countryCode(): String = repository.string(R.string.country_code_key, defaultCountryCode())

    fun saveCountryCode(countryCode: String): Unit = repository.save(R.string.country_code_key, countryCode)

    fun defaultCountryCode(): String = appLocales.systemLocale()?.country.orEmpty()

    fun languageLocale(): Locale = appLocales.applicationLocale() ?: Locale.getDefault()

    fun languageTag(): String =
        appLocales.applicationLocale()?.let { findSupportedLanguage(it)?.toLanguageTag() }.orEmpty()

    fun saveLanguageTag(languageTag: String): Unit = appLocales.save(languageTag)

    fun migrateLanguage() {
        val legacyLanguageTag = repository.string(R.string.language_key, String.EMPTY)
        if (legacyLanguageTag.isEmpty()) {
            return
        }
        if (appLocales.applicationLocale() == null && legacyLanguageTag != systemLegacyLanguageTag()) {
            findByLegacyLanguageTag(legacyLanguageTag)?.let { saveLanguageTag(it.toLanguageTag()) }
        }
        repository.remove(R.string.language_key)
    }

    private fun systemLegacyLanguageTag(): String = appLocales.systemLocale()?.let { toLegacyLanguageTag(it) }.orEmpty()

    fun sortBy(): SortBy = settingsFind(SortBy.entries, R.string.sort_by_key, SortBy.STRENGTH)

    fun saveSortBy(sortBy: SortBy): Unit = settingsSave(R.string.sort_by_key, sortBy)

    fun groupBy(): GroupBy = settingsFind(GroupBy.entries, R.string.group_by_key, GroupBy.NONE)

    fun saveGroupBy(groupBy: GroupBy): Unit = settingsSave(R.string.group_by_key, groupBy)

    fun accessPointView(): AccessPointViewType =
        settingsFind(AccessPointViewType.entries, R.string.ap_view_key, AccessPointViewType.COMPLETE)

    fun saveAccessPointView(accessPointViewType: AccessPointViewType): Unit =
        settingsSave(R.string.ap_view_key, accessPointViewType)

    fun connectionViewType(): ConnectionViewType =
        settingsFind(ConnectionViewType.entries, R.string.connection_view_key, ConnectionViewType.COMPACT)

    fun saveConnectionViewType(connectionViewType: ConnectionViewType): Unit =
        settingsSave(R.string.connection_view_key, connectionViewType)

    fun wiFiBand(): WiFiBand = settingsFind(WiFiBand.entries, R.string.wifi_band_key, WiFiBand.GHZ2)

    fun wiFiOffOnExit(): Boolean =
        if (buildMinVersionQ()) {
            false
        } else {
            repository.boolean(R.string.wifi_off_on_exit_key, false)
        }

    fun saveWiFiOffOnExit(wiFiOffOnExit: Boolean): Unit = repository.save(R.string.wifi_off_on_exit_key, wiFiOffOnExit)

    fun keepScreenOn(): Boolean = repository.boolean(R.string.keep_screen_on_key, false)

    fun saveKeepScreenOn(keepScreenOn: Boolean): Unit = repository.save(R.string.keep_screen_on_key, keepScreenOn)

    fun themeStyle(): ThemeStyle = settingsFind(ThemeStyle.entries, R.string.theme_key, ThemeStyle.DARK)

    fun saveThemeStyle(themeStyle: ThemeStyle): Unit = settingsSave(R.string.theme_key, themeStyle)

    fun <T : Enum<T>> selectedMenu(
        values: EnumEntries<T>,
        defaultValue: T,
    ): T = settingsFind(values, R.string.selected_menu_key, defaultValue)

    fun <T : Enum<T>> saveSelectedMenu(value: T): Unit = settingsSave(R.string.selected_menu_key, value)

    fun findSSIDs(): Set<String> = repository.stringSet(R.string.filter_ssid_key, setOf())

    fun saveSSIDs(values: Set<String>): Unit = repository.saveStringSet(R.string.filter_ssid_key, values)

    fun findWiFiBands(): Set<WiFiBand> = settingsFindSet(WiFiBand.entries, R.string.filter_wifi_band_key, WiFiBand.GHZ2)

    fun saveWiFiBands(values: Set<WiFiBand>): Unit = settingsSaveSet(R.string.filter_wifi_band_key, values)

    fun findStrengths(): Set<Strength> = settingsFindSet(Strength.entries, R.string.filter_strength_key, Strength.FOUR)

    fun saveStrengths(values: Set<Strength>): Unit = settingsSaveSet(R.string.filter_strength_key, values)

    fun findSecurities(): Set<Security> = settingsFindSet(Security.entries, R.string.filter_security_key, Security.NONE)

    fun saveSecurities(values: Set<Security>): Unit = settingsSaveSet(R.string.filter_security_key, values)

    private fun <T : Enum<T>> settingsFind(
        values: EnumEntries<T>,
        key: Int,
        defaultValue: T,
    ): T {
        val value = repository.stringAsInteger(key, defaultValue.ordinal)
        return findOne(values, value, defaultValue)
    }

    private fun <T : Enum<T>> settingsFindSet(
        values: EnumEntries<T>,
        key: Int,
        defaultValue: T,
    ): Set<T> {
        val ordinalDefault = ordinals(values)
        val ordinalSaved = repository.stringSet(key, ordinalDefault)
        return findSet(values, ordinalSaved, defaultValue)
    }

    private fun <T : Enum<T>> settingsSave(
        key: Int,
        value: T,
    ): Unit = repository.save(key, value.ordinal)

    private fun <T : Enum<T>> settingsSaveSet(
        key: Int,
        values: Set<T>,
    ): Unit = repository.saveStringSet(key, ordinals(values))
}
