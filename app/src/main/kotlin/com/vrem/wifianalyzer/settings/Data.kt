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

import com.vrem.util.EMPTY
import com.vrem.util.specialTrim
import java.text.Normalizer

private val DIACRITICS = "\\p{Mn}+".toRegex()

private fun String.withoutDiacritics(): String =
    Normalizer.normalize(this, Normalizer.Form.NFD).replace(DIACRITICS, String.EMPTY)

private fun Data.matches(query: String): Boolean =
    query.isEmpty() ||
        name.withoutDiacritics().contains(query, ignoreCase = true) ||
        code.contains(query, ignoreCase = true)

fun List<Data>.search(query: String): List<Data> {
    val normalizedQuery = query.specialTrim().withoutDiacritics()
    return filter { it.matches(normalizedQuery) }
}

data class Data(
    val code: String,
    val name: String,
) : Comparable<Data> {
    override fun compareTo(other: Data): Int = compareBy<Data> { it.name }.thenBy { it.code }.compare(this, other)
}
