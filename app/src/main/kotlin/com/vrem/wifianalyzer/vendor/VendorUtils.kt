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
package com.vrem.wifianalyzer.vendor

import com.vrem.util.EMPTY
import java.util.Locale

const val MAX_SIZE = 6
private const val SEPARATOR = ":"
private const val OCTET_LENGTH = 2
private const val MAC_INCOMPLETE_FORMAT = "*%s*"

fun String.clean(): String = orEmpty().replace(SEPARATOR, String.EMPTY).take(MAX_SIZE).uppercase(Locale.ROOT)

fun String.toMacAddress(): String =
    when {
        isEmpty() -> String.EMPTY
        length < MAX_SIZE -> MAC_INCOMPLETE_FORMAT.format(this)
        else -> take(MAX_SIZE).chunked(OCTET_LENGTH).joinToString(SEPARATOR)
    }
