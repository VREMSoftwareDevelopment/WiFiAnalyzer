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
package com.vrem.wifianalyzer.wifi.filter

import com.vrem.wifianalyzer.settings.Settings
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever

class FiltersAdapterTest {
    private var accessPointsSelected = true
    private val ssids = setOf<String>()
    private val wiFiBands = WiFiBand.entries.toSet()
    private val strengths = Strength.entries.toSet()
    private val securities = Security.entries.toSet()
    private val settings: Settings = mock()

    private lateinit var fixture: FiltersAdapter

    @Before
    fun setUp() {
        doReturn(ssids).whenever(settings).findSSIDs()
        doReturn(wiFiBands).whenever(settings).findWiFiBands()
        doReturn(strengths).whenever(settings).findStrengths()
        doReturn(securities).whenever(settings).findSecurities()

        fixture = FiltersAdapter(settings, ::accessPointsSelected)

        verify(settings).findSSIDs()
        verify(settings).findWiFiBands()
        verify(settings).findStrengths()
        verify(settings).findSecurities()
    }

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings)
    }

    @Test
    fun isActive() {
        // Act
        val actual = fixture.isActive()
        // Assert
        assertThat(actual).isFalse
        verifySavedFiltersRead()
    }

    @Test
    fun isNotActiveWhenDraftChangesWithoutSave() {
        // Arrange
        fixture.strengthAdapter().toggle(Strength.THREE)
        fixture.wiFiBandAdapter()!!.toggle(WiFiBand.GHZ2)
        // Act
        val actual = fixture.isActive()
        // Assert
        assertThat(actual).isFalse
        verifySavedFiltersRead()
    }

    @Test
    fun getFilterAdapters() {
        // Act
        val actual = fixture.filterAdapters(true)
        // Assert
        assertThat(actual).hasSize(4)
    }

    @Test
    fun getFilterAdaptersWithNptAccessPoints() {
        // Act
        val actual = fixture.filterAdapters(false)
        // Assert
        assertThat(actual).hasSize(3)
    }

    @Test
    fun isActiveWhenStrengthFilterIsChanged() {
        // Arrange
        val savedStrengths = Strength.entries.toSet() - Strength.THREE
        doReturn(savedStrengths).whenever(settings).findStrengths()
        // Act
        val actual = fixture.isActive()
        // Assert
        assertThat(actual).isTrue
        verifySavedFiltersRead()
    }

    @Test
    fun isActiveWhenWiFiBandFilterIsChanged() {
        // Arrange
        val savedWiFiBands = WiFiBand.entries.toSet() - WiFiBand.GHZ2
        doReturn(savedWiFiBands).whenever(settings).findWiFiBands()
        // Act
        val actual = fixture.isActive()
        // Assert
        assertThat(actual).isTrue
        verifySavedFiltersRead()
    }

    @Test
    fun wiFiBandAdapterOnAccessPoints() {
        // Act
        val actual = fixture.wiFiBandAdapter()
        // Assert
        assertThat(actual!!.selections).isEqualTo(wiFiBands)
    }

    @Test
    fun wiFiBandAdapterIsNullElsewhere() {
        // Arrange
        accessPointsSelected = false
        // Act
        val actual = fixture.wiFiBandAdapter()
        // Assert
        assertThat(actual).isNull()
    }

    @Test
    fun reset() {
        // Act
        fixture.reset()
        // Assert
        verify(settings).saveSSIDs(ssids)
        verify(settings).saveWiFiBands(wiFiBands)
        verify(settings).saveStrengths(strengths)
        verify(settings).saveSecurities(securities)
    }

    @Test
    fun reload() {
        // Act
        fixture.reload()
        // Assert
        verifySavedFiltersRead()
    }

    @Test
    fun save() {
        // Act
        fixture.save()
        // Assert
        verify(settings).saveSSIDs(ssids)
        verify(settings).saveWiFiBands(wiFiBands)
        verify(settings).saveStrengths(strengths)
        verify(settings).saveSecurities(securities)
    }

    private fun verifySavedFiltersRead() {
        verify(settings, times(2)).findSSIDs()
        verify(settings, times(2)).findWiFiBands()
        verify(settings, times(2)).findStrengths()
        verify(settings, times(2)).findSecurities()
    }
}
