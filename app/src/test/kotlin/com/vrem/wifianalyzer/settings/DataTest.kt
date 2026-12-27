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

import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class DataTest {
    private val unitedStates = Data("US", "United States")
    private val canada = Data("CA", "Canada")
    private val germany = Data("DE", "Germany")
    private val countries = listOf(unitedStates, canada, germany)

    @Test
    fun compareToWhenAreSame() {
        // Arrange
        val data1 = Data("code", "name")
        val data2 = Data("code", "name")
        // Act
        val actual = data1.compareTo(data2)
        // Assert
        assertThat(actual).isEqualTo(0)
    }

    @Test
    fun compareToWhenCodesAreDifferent() {
        // Arrange
        val data1 = Data("code1", "name")
        val data2 = Data("code2", "name")
        // Act
        val actual = data1.compareTo(data2)
        // Assert
        assertThat(actual).isEqualTo(-1)
    }

    @Test
    fun compareToWhenNamesAreDifferent() {
        // Arrange
        val data1 = Data("code", "name1")
        val data2 = Data("code", "name2")
        // Act
        val actual = data1.compareTo(data2)
        // Assert
        assertThat(actual).isEqualTo(-1)
    }

    @Test
    fun compareToComparesNamesBeforeCodes() {
        // Arrange
        val data1 = Data("code1", "name2")
        val data2 = Data("code2", "name1")
        // Act
        val actual = data1.compareTo(data2)
        // Assert
        assertThat(actual).isEqualTo(1)
    }

    @Test
    fun searchWithEmptyQueryReturnsAllValues() {
        // Act
        val actual = countries.search("")
        // Assert
        assertThat(actual).containsExactlyElementsOf(countries)
    }

    @Test
    fun searchByName() {
        // Act
        val actual = countries.search("Canada")
        // Assert
        assertThat(actual).containsExactly(canada)
    }

    @Test
    fun searchByCode() {
        // Act
        val actual = countries.search("DE")
        // Assert
        assertThat(actual).containsExactly(germany)
    }

    @Test
    fun searchIgnoresCase() {
        // Act
        val actual = countries.search("germany")
        // Assert
        assertThat(actual).containsExactly(germany)
    }

    @Test
    fun searchIgnoresDiacriticsInName() {
        // Arrange
        val ivoryCoast = Data("CI", "Côte d'Ivoire")
        // Act
        val actual = listOf(ivoryCoast).search("cote")
        // Assert
        assertThat(actual).containsExactly(ivoryCoast)
    }

    @Test
    fun searchIgnoresDiacriticsInQuery() {
        // Arrange
        val ivoryCoast = Data("CI", "Cote d'Ivoire")
        // Act
        val actual = listOf(ivoryCoast).search("Côte")
        // Assert
        assertThat(actual).containsExactly(ivoryCoast)
    }

    @Test
    fun searchTrimsQuery() {
        // Act
        val actual = countries.search("  Canada  ")
        // Assert
        assertThat(actual).containsExactly(canada)
    }

    @Test
    fun searchWithoutMatchReturnsNothing() {
        // Act
        val actual = countries.search("NonExistingCountry")
        // Assert
        assertThat(actual).isEmpty()
    }
}
