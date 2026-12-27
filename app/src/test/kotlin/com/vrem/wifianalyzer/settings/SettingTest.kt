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

import android.content.Context
import android.content.res.Resources
import android.os.Build
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.EMPTY
import com.vrem.util.supportedLanguages
import com.vrem.util.toCapitalize
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.wifi.band.WiFiChannelCountry
import com.vrem.wifianalyzer.wifi.detail.AccessPointViewType
import com.vrem.wifianalyzer.wifi.detail.ConnectionViewType
import com.vrem.wifianalyzer.wifi.model.GroupBy
import com.vrem.wifianalyzer.wifi.model.SortBy
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import org.xmlpull.v1.XmlPullParser
import java.util.Locale

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class SettingTest {
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val resources: Resources = context.resources
    private val settings: Settings = mock()
    private lateinit var groups: List<List<Setting>>
    private lateinit var fixture: List<Setting>

    @Before
    fun setUp() {
        doReturn(Locale.GERMAN).whenever(settings).languageLocale()
        groups = settingGroups(resources, settings)
        fixture = groups.flatten()
    }

    @After
    fun tearDown() {
        verify(settings).languageLocale()
        verifyNoMoreInteractions(settings)
    }

    @Test
    fun settingGroups() {
        // Act
        val actual = groups.map { group -> group.map { it.title } }
        // Assert
        assertThat(actual).containsExactly(
            listOf(R.string.scan_speed_title),
            listOf(R.string.sort_by_title, R.string.group_by_title),
            listOf(R.string.connection_view_title, R.string.ap_view_title),
            listOf(R.string.graph_maximum_y_title),
            listOf(R.string.theme_title, R.string.keep_screen_on_title),
            listOf(R.string.country_code_title, R.string.language_title),
        )
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun settingGroupsWithWiFiOffOnExitOnLegacyAndroid() {
        // Act
        val actual = fixture.map { it.title }
        // Assert
        assertThat(actual).containsSequence(
            R.string.theme_title,
            R.string.wifi_off_on_exit_title,
            R.string.keep_screen_on_title,
        )
    }

    @Test
    fun icons() {
        // Act
        val actual = fixture.map { it.icon }
        // Assert
        assertThat(actual).containsExactly(
            R.drawable.ic_fast_forward,
            R.drawable.ic_sort,
            R.drawable.ic_group,
            R.drawable.ic_view_carousel,
            R.drawable.ic_view_carousel,
            R.drawable.ic_height,
            R.drawable.ic_color_lens,
            R.drawable.ic_brightness_low,
            R.drawable.ic_location_on,
            R.drawable.ic_language,
        )
    }

    @Test
    fun onlyCountryAndLanguageAreSearchable() {
        // Act
        val actual = fixture.filterIsInstance<ChoiceSetting>().filter { it.searchable }.map { it.title }
        // Assert
        assertThat(actual).containsExactly(R.string.country_code_title, R.string.language_title)
    }

    @Test
    fun scanSpeed() {
        // Arrange
        val setting = choice(R.string.scan_speed_title)
        doReturn(5).whenever(settings).scanSpeed()
        // Act
        val actual = setting.value()
        setting.save("10")
        // Assert
        assertThat(actual).isEqualTo("5")
        assertThat(setting.summary).isEqualTo(R.string.scan_speed_summary)
        assertThat(setting.choices.map { it.code }).containsExactly("1", "3", "5", "10", "15", "20", "30")
        assertThat(setting.choices.map { it.name }).containsExactly("1", "3", "5", "10", "15", "20", "30")
        verify(settings).scanSpeed()
        verify(settings).saveScanSpeed(10)
    }

    @Test
    fun sortBy() {
        // Arrange
        val setting = choice(R.string.sort_by_title)
        doReturn(SortBy.SSID).whenever(settings).sortBy()
        // Act
        val actual = setting.value()
        setting.save("2")
        // Assert
        assertThat(actual).isEqualTo("1")
        assertThat(setting.summary).isEqualTo(R.string.sort_by_summary)
        assertThat(
            setting.choices,
        ).containsExactly(Data("0", "Signal Strength"), Data("1", "SSID"), Data("2", "Channel"))
        verify(settings).sortBy()
        verify(settings).saveSortBy(SortBy.CHANNEL)
    }

    @Test
    fun groupBy() {
        // Arrange
        val setting = choice(R.string.group_by_title)
        doReturn(GroupBy.CHANNEL).whenever(settings).groupBy()
        // Act
        val actual = setting.value()
        setting.save("3")
        // Assert
        assertThat(actual).isEqualTo("2")
        assertThat(setting.summary).isEqualTo(R.string.group_by_summary)
        assertThat(setting.choices.map { it.name }).containsExactly("None", "SSID", "Channel", "Virtual")
        verify(settings).groupBy()
        verify(settings).saveGroupBy(GroupBy.VIRTUAL)
    }

    @Test
    fun connectionView() {
        // Arrange
        val setting = choice(R.string.connection_view_title)
        doReturn(ConnectionViewType.COMPACT).whenever(settings).connectionViewType()
        // Act
        val actual = setting.value()
        setting.save("2")
        // Assert
        assertThat(actual).isEqualTo("1")
        assertThat(setting.summary).isEqualTo(R.string.connection_view_summary)
        assertThat(setting.choices.map { it.name }).containsExactly("Complete", "Compact", "Hide")
        verify(settings).connectionViewType()
        verify(settings).saveConnectionViewType(ConnectionViewType.HIDE)
    }

    @Test
    fun accessPointView() {
        // Arrange
        val setting = choice(R.string.ap_view_title)
        doReturn(AccessPointViewType.COMPLETE).whenever(settings).accessPointView()
        // Act
        val actual = setting.value()
        setting.save("1")
        // Assert
        assertThat(actual).isEqualTo("0")
        assertThat(setting.summary).isEqualTo(R.string.ap_view_summary)
        assertThat(setting.choices.map { it.name }).containsExactly("Complete", "Compact")
        verify(settings).accessPointView()
        verify(settings).saveAccessPointView(AccessPointViewType.COMPACT)
    }

    @Test
    fun graphMaximumY() {
        // Arrange
        val setting = choice(R.string.graph_maximum_y_title)
        doReturn(2).whenever(settings).graphMaximumYIndex()
        // Act
        val actual = setting.value()
        setting.save("4")
        // Assert
        assertThat(actual).isEqualTo("2")
        assertThat(setting.summary).isEqualTo(R.string.graph_maximum_y_summary)
        assertThat(setting.choices.map { it.code }).containsExactly("0", "1", "2", "3", "4", "5")
        assertThat(setting.choices.map { it.name })
            .containsExactly("0dBm", "-10dBm", "-20dBm", "-30dBm", "-40dBm", "-50dBm")
        verify(settings).graphMaximumYIndex()
        verify(settings).saveGraphMaximumYIndex(4)
    }

    @Test
    fun theme() {
        // Arrange
        val setting = choice(R.string.theme_title)
        doReturn(ThemeStyle.SYSTEM).whenever(settings).themeStyle()
        // Act
        val actual = setting.value()
        setting.save("3")
        // Assert
        assertThat(actual).isEqualTo("2")
        assertThat(setting.summary).isEqualTo(R.string.theme_summary)
        assertThat(setting.choices.map { it.name }).containsExactly("Dark", "Light", "System", "Black")
        verify(settings).themeStyle()
        verify(settings).saveThemeStyle(ThemeStyle.BLACK)
    }

    @Test
    @Config(sdk = [Build.VERSION_CODES.P])
    fun wiFiOffOnExit() {
        // Arrange
        val setting = switch(R.string.wifi_off_on_exit_title)
        doReturn(true).whenever(settings).wiFiOffOnExit()
        // Act
        val actual = setting.value()
        setting.save(false)
        // Assert
        assertThat(actual).isTrue
        assertThat(setting.icon).isEqualTo(R.drawable.ic_signal_wifi_off)
        verify(settings).wiFiOffOnExit()
        verify(settings).saveWiFiOffOnExit(false)
    }

    @Test
    fun keepScreenOn() {
        // Arrange
        val setting = switch(R.string.keep_screen_on_title)
        doReturn(true).whenever(settings).keepScreenOn()
        // Act
        val actual = setting.value()
        setting.save(false)
        // Assert
        assertThat(actual).isTrue
        verify(settings).keepScreenOn()
        verify(settings).saveKeepScreenOn(false)
    }

    @Test
    fun country() {
        // Arrange
        val setting = choice(R.string.country_code_title)
        doReturn("CA").whenever(settings).countryCode()
        // Act
        val actual = setting.value()
        setting.save("DE")
        // Assert
        assertThat(actual).isEqualTo("CA")
        assertThat(setting.summary).isEqualTo(R.string.country_code_summary)
        assertThat(setting.choices).isEqualTo(
            WiFiChannelCountry
                .findAll()
                .map { Data(it.countryCode, it.countryName(Locale.GERMAN)) }
                .sorted(),
        )
        verify(settings).countryCode()
        verify(settings).saveCountryCode("DE")
    }

    @Test
    fun language() {
        // Arrange
        val setting = choice(R.string.language_title)
        doReturn("de").whenever(settings).languageTag()
        // Act
        val actual = setting.value()
        setting.save("fr")
        // Assert
        assertThat(actual).isEqualTo("de")
        assertThat(setting.summary).isEqualTo(R.string.language_summary)
        assertThat(setting.choices.first()).isEqualTo(Data(String.EMPTY, "System default"))
        verify(settings).languageTag()
        verify(settings).saveLanguageTag("fr")
    }

    @Test
    fun experimentalSettings() {
        // Arrange
        val setting = experimentalSettings(settings).single() as SwitchSetting
        doReturn(true).whenever(settings).cacheOff()
        // Act
        val actual = setting.value()
        setting.save(false)
        // Assert
        assertThat(actual).isTrue
        assertThat(setting.title).isEqualTo(R.string.cache_off_title)
        assertThat(setting.icon).isEqualTo(R.drawable.ic_history)
        verify(settings).cacheOff()
        verify(settings).saveCacheOff(false)
    }

    @Test
    fun choiceName() {
        // Arrange
        val setting = choice(R.string.sort_by_title)
        // Act
        val actual = setting.name("1")
        // Assert
        assertThat(actual).isEqualTo("SSID")
    }

    @Test
    fun choiceNameOfUnknownCode() {
        // Arrange
        val setting = choice(R.string.sort_by_title)
        // Act
        val actual = setting.name("9")
        // Assert
        assertThat(actual).isEmpty()
    }

    @Test
    fun languageData() {
        // Arrange
        val languages = supportedLanguages()
        // Act
        val actual = languageData(resources)
        // Assert
        assertThat(actual).hasSize(languages.size + 1)
        assertThat(actual.first()).isEqualTo(Data(String.EMPTY, "System default"))
        languages.forEach {
            assertThat(actual).contains(Data(it.toLanguageTag(), it.getDisplayName(it).toCapitalize(it)))
        }
    }

    @Test
    @Config(qualifiers = "zh-rCN")
    fun languageDataWithSimplifiedChinese() {
        // Act
        val actual = languageData(resources).map { it.name }
        // Assert
        assertThat(actual.first()).isEqualTo("系统默认设置")
        assertThat(actual).contains("English", "Italiano", "Türkçe")
    }

    @Test
    @Config(qualifiers = "zh-rTW")
    fun languageDataWithTraditionalChinese() {
        // Act
        val actual = languageData(resources).map { it.name }
        // Assert
        assertThat(actual.first()).isEqualTo("系統預設")
        assertThat(actual).contains("English", "Italiano", "Türkçe")
    }

    @Test
    @Config(qualifiers = "tr")
    fun languageDataWithTurkish() {
        // Act
        val actual = languageData(resources).map { it.name }
        // Assert
        assertThat(actual.first()).isEqualTo("Sistem varsayılanı")
        assertThat(actual).contains("English", "Italiano", "Türkçe")
    }

    @Test
    fun localeConfigListsEveryLanguage() {
        // Arrange
        val parser = resources.getXml(R.xml.locales_config)
        // Act
        val actual =
            generateSequence { parser.next() }
                .takeWhile { it != XmlPullParser.END_DOCUMENT }
                .filter { it == XmlPullParser.START_TAG && parser.name == "locale" }
                .map { parser.getAttributeValue("http://schemas.android.com/apk/res/android", "name") }
                .toList()
        // Assert
        assertThat(actual).containsExactlyInAnyOrderElementsOf(supportedLanguages().map { it.toLanguageTag() })
    }

    private fun choice(title: Int): ChoiceSetting =
        fixture.filterIsInstance<ChoiceSetting>().single { it.title == title }

    private fun switch(title: Int): SwitchSetting =
        fixture.filterIsInstance<SwitchSetting>().single { it.title == title }
}
