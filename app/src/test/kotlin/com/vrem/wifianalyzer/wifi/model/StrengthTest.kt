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

import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.SemanticColor
import org.assertj.core.api.Assertions.assertThat
import org.junit.Test

class StrengthTest {
    @Test
    fun strength() {
        assertThat(Strength.entries)
            .hasSize(5)
            .containsExactly(Strength.ZERO, Strength.ONE, Strength.TWO, Strength.THREE, Strength.FOUR)
    }

    @Test
    fun strengthOrdinal() {
        assertThat(Strength.ZERO.ordinal).isEqualTo(0)
        assertThat(Strength.ONE.ordinal).isEqualTo(1)
        assertThat(Strength.TWO.ordinal).isEqualTo(2)
        assertThat(Strength.THREE.ordinal).isEqualTo(3)
        assertThat(Strength.FOUR.ordinal).isEqualTo(4)
    }

    @Test
    fun imageResource() {
        // Act
        val actual = Strength.entries.map { it.imageResource }
        // Assert
        assertThat(actual).containsExactly(
            R.drawable.ic_signal_wifi_0_bar,
            R.drawable.ic_signal_wifi_1_bar,
            R.drawable.ic_signal_wifi_2_bar,
            R.drawable.ic_signal_wifi_3_bar,
            R.drawable.ic_signal_wifi_4_bar,
        )
    }

    @Test
    fun color() {
        // Act
        val actual = Strength.entries.map { it.color }
        // Assert
        assertThat(actual).containsExactly(
            SemanticColor.ERROR,
            SemanticColor.WARNING,
            SemanticColor.WARNING,
            SemanticColor.SUCCESS,
            SemanticColor.SUCCESS,
        )
    }

    @Test
    fun weak() {
        assertThat(Strength.ZERO.weak()).isTrue
        assertThat(Strength.ONE.weak()).isFalse
        assertThat(Strength.TWO.weak()).isFalse
        assertThat(Strength.THREE.weak()).isFalse
        assertThat(Strength.FOUR.weak()).isFalse
    }

    @Test
    fun fromRssi() {
        val testCases =
            listOf(
                -89 to Strength.ZERO,
                -88 to Strength.ONE,
                -78 to Strength.ONE,
                -77 to Strength.TWO,
                -67 to Strength.TWO,
                -66 to Strength.THREE,
                -56 to Strength.THREE,
                -55 to Strength.FOUR,
                0 to Strength.FOUR,
            )
        testCases.forEach { (input, expected) ->
            assertThat(Strength.fromRssi(input)).isEqualTo(expected)
        }
    }

    @Test
    fun reverse() {
        // Arrange
        val expected = listOf(Strength.FOUR, Strength.THREE, Strength.TWO, Strength.ONE, Strength.ZERO)
        // Act
        val actual = Strength.entries.map { it.reverse() }
        // Assert
        assertThat(actual).isEqualTo(expected)
    }

    @Test
    fun colorForRssi() {
        // rssi >= -67 (success)
        assertThat(Strength.colorForRssi(-67)).isEqualTo(SemanticColor.SUCCESS)
        assertThat(Strength.colorForRssi(0)).isEqualTo(SemanticColor.SUCCESS)
        assertThat(Strength.colorForRssi(-66)).isEqualTo(SemanticColor.SUCCESS)
        // -70 <= rssi < -67 (warning)
        assertThat(Strength.colorForRssi(-68)).isEqualTo(SemanticColor.WARNING)
        assertThat(Strength.colorForRssi(-69)).isEqualTo(SemanticColor.WARNING)
        assertThat(Strength.colorForRssi(-70)).isEqualTo(SemanticColor.WARNING)
        // rssi < -70 (error)
        assertThat(Strength.colorForRssi(-71)).isEqualTo(SemanticColor.ERROR)
        assertThat(Strength.colorForRssi(-100)).isEqualTo(SemanticColor.ERROR)
    }

    @Test
    fun fromRssiLevelBoundaries() {
        assertThat(Strength.fromRssi(-200)).isEqualTo(Strength.ZERO)
        assertThat(Strength.fromRssi(200)).isEqualTo(Strength.FOUR)
    }
}
