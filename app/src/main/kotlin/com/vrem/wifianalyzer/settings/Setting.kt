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

import android.content.res.Resources
import androidx.annotation.ArrayRes
import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import com.vrem.util.EMPTY
import com.vrem.util.buildMinVersionQ
import com.vrem.util.supportedLanguages
import com.vrem.util.toCapitalize
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiChannelCountry
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.model.GroupBy
import com.vrem.wifianalyzer.wifi.model.SortBy
import kotlin.enums.EnumEntries

sealed class Setting(
    @param:StringRes val title: Int,
    @param:DrawableRes val icon: Int,
)

class ChoiceSetting(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    @param:StringRes val summary: Int,
    val choices: List<Data>,
    val searchable: Boolean,
    private val read: () -> String,
    private val write: (String) -> Unit,
) : Setting(title, icon) {
    fun value(): String = read()

    fun save(code: String): Unit = write(code)

    fun name(code: String): String = choices.firstOrNull { it.code == code }?.name.orEmpty()
}

class SwitchSetting(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    private val read: () -> Boolean,
    private val write: (Boolean) -> Unit,
) : Setting(title, icon) {
    fun value(): Boolean = read()

    fun save(checked: Boolean): Unit = write(checked)
}

fun settingGroups(
    resources: Resources,
    settings: Settings,
): List<List<Setting>> =
    listOf(
        listOf(scanSpeed(resources, settings)),
        listOf(
            enumSetting(
                R.string.sort_by_title,
                R.drawable.ic_sort,
                R.string.sort_by_summary,
                indexed(resources, R.array.sort_by_array),
                SortBy.entries,
                settings::sortBy,
                settings::saveSortBy,
            ),
            enumSetting(
                R.string.group_by_title,
                R.drawable.ic_group,
                R.string.group_by_summary,
                indexed(resources, R.array.group_by_array),
                GroupBy.entries,
                settings::groupBy,
                settings::saveGroupBy,
            ),
        ),
        listOf(
            enumSetting(
                R.string.connection_view_title,
                R.drawable.ic_view_carousel,
                R.string.connection_view_summary,
                indexed(resources, R.array.connection_view_array),
                ConnectionViewType.entries,
                settings::connectionViewType,
                settings::saveConnectionViewType,
            ),
            enumSetting(
                R.string.ap_view_title,
                R.drawable.ic_view_carousel,
                R.string.ap_view_summary,
                indexed(resources, R.array.ap_view_array),
                AccessPointViewType.entries,
                settings::accessPointView,
                settings::saveAccessPointView,
            ),
        ),
        listOf(graphMaximumY(resources, settings)),
        listOfNotNull(
            enumSetting(
                R.string.theme_title,
                R.drawable.ic_color_lens,
                R.string.theme_summary,
                indexed(resources, R.array.theme_array),
                ThemeStyle.entries,
                settings::themeStyle,
                settings::saveThemeStyle,
            ),
            wiFiOffOnExit(settings).takeUnless { buildMinVersionQ() },
            SwitchSetting(
                R.string.keep_screen_on_title,
                R.drawable.ic_brightness_low,
                settings::keepScreenOn,
                settings::saveKeepScreenOn,
            ),
        ),
        listOf(country(settings), language(resources, settings)),
    )

fun experimentalSettings(settings: Settings): List<Setting> =
    listOf(SwitchSetting(R.string.cache_off_title, R.drawable.ic_history, settings::cacheOff, settings::saveCacheOff))

fun countryData(settings: Settings): List<Data> {
    val currentLocale = settings.languageLocale()
    return WiFiChannelCountry
        .findAll()
        .map { Data(it.countryCode, it.countryName(currentLocale)) }
        .sorted()
}

fun languageData(resources: Resources): List<Data> =
    listOf(Data(String.EMPTY, resources.getString(R.string.language_system_default))) +
        supportedLanguages()
            .map { Data(it.toLanguageTag(), it.getDisplayName(it).toCapitalize(it)) }
            .sorted()

private fun scanSpeed(
    resources: Resources,
    settings: Settings,
): ChoiceSetting =
    ChoiceSetting(
        R.string.scan_speed_title,
        R.drawable.ic_fast_forward,
        R.string.scan_speed_summary,
        resources.getStringArray(R.array.scan_speed_array).map { Data(it, it) },
        false,
        { settings.scanSpeed().toString() },
        { settings.saveScanSpeed(it.toInt()) },
    )

private fun graphMaximumY(
    resources: Resources,
    settings: Settings,
): ChoiceSetting =
    ChoiceSetting(
        R.string.graph_maximum_y_title,
        R.drawable.ic_height,
        R.string.graph_maximum_y_summary,
        indexed(resources, R.array.graph_maximum_y_array),
        false,
        { settings.graphMaximumYIndex().toString() },
        { settings.saveGraphMaximumYIndex(it.toInt()) },
    )

private fun <T : Enum<T>> enumSetting(
    @StringRes title: Int,
    @DrawableRes icon: Int,
    @StringRes summary: Int,
    choices: List<Data>,
    entries: EnumEntries<T>,
    read: () -> T,
    write: (T) -> Unit,
): ChoiceSetting =
    ChoiceSetting(
        title,
        icon,
        summary,
        choices,
        false,
        { read().ordinal.toString() },
        { write(entries[it.toInt()]) },
    )

private fun wiFiOffOnExit(settings: Settings): SwitchSetting =
    SwitchSetting(
        R.string.wifi_off_on_exit_title,
        R.drawable.ic_signal_wifi_off,
        settings::wiFiOffOnExit,
        settings::saveWiFiOffOnExit,
    )

private fun country(settings: Settings): ChoiceSetting =
    ChoiceSetting(
        R.string.country_code_title,
        R.drawable.ic_location_on,
        R.string.country_code_summary,
        countryData(settings),
        true,
        settings::countryCode,
        settings::saveCountryCode,
    )

private fun language(
    resources: Resources,
    settings: Settings,
): ChoiceSetting =
    ChoiceSetting(
        R.string.language_title,
        R.drawable.ic_language,
        R.string.language_summary,
        languageData(resources),
        true,
        settings::languageTag,
        settings::saveLanguageTag,
    )

private fun indexed(
    resources: Resources,
    @ArrayRes names: Int,
): List<Data> = resources.getStringArray(names).mapIndexed { index, name -> Data(index.toString(), name) }
