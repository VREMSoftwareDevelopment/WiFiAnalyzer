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
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.wifi.model.Strength
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions

class StrengthAdapterTest {
    private val settings: Settings = mock()
    private val fixture = StrengthAdapter(Strength.entries.toSet())

    @After
    fun tearDown() {
        verifyNoMoreInteractions(settings)
    }

    @Test
    fun isActive() {
        assertThat(fixture.isActive()).isFalse
    }

    @Test
    fun isActiveWithChanges() {
        // Arrange
        fixture.toggle(Strength.TWO)
        // Act & Assert
        assertThat(fixture.isActive()).isTrue
    }

    @Test
    fun getValues() {
        // Arrange
        val expected = Strength.entries
        // Act
        val actual = fixture.selections
        // Assert
        assertThat(actual).containsAll(expected.toList())
    }

    @Test
    fun getValuesDefault() {
        // Arrange
        val expected = Strength.entries
        // Act
        val actual = fixture.defaults
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun toggleRemoves() {
        // Act
        val actual = fixture.toggle(Strength.TWO)
        // Assert
        assertThat(actual).isTrue
        assertThat(fixture.contains(Strength.TWO)).isFalse
    }

    @Test
    fun toggleAdds() {
        // Arrange
        fixture.toggle(Strength.THREE)
        // Act
        val actual = fixture.toggle(Strength.THREE)
        // Assert
        assertThat(actual).isTrue
        assertThat(fixture.contains(Strength.THREE)).isTrue
    }

    @Test
    fun removingAllWillNotRemoveLast() {
        // Arrange
        val values = Strength.entries.toSet()
        // Act
        values.forEach { fixture.toggle(it) }
        // Assert
        values.toList().subList(0, values.size - 1).forEach { assertThat(fixture.contains(it)).isFalse }
        assertThat(fixture.contains(values.last())).isTrue
    }

    @Test
    fun getColorWithExisting() {
        // Act & Assert
        assertThat(fixture.color(Strength.TWO)).isEqualTo(Strength.TWO.color)
    }

    @Test
    fun getColorWithNonExisting() {
        // Arrange
        fixture.toggle(Strength.TWO)
        // Act & Assert
        assertThat(fixture.color(Strength.TWO)).isEqualTo(SemanticColor.REGULAR)
    }

    @Test
    fun save() {
        // Arrange
        val expected = fixture.selections
        // Act
        fixture.save(settings)
        // Act
        verify(settings).saveStrengths(expected)
    }
}
