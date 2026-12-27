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
package com.vrem.wifianalyzer.navigation

import android.os.Build
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.MainContextHelper
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.robolectric.annotation.Config

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class OptionActionTest {
    private val scannerService = MainContextHelper.INSTANCE.scannerService
    private val filter = MainContextHelper.INSTANCE.filter

    @After
    fun tearDown() {
        verifyNoMoreInteractions(scannerService, filter)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun scannerActionTogglesScannerService() {
        // Act
        OptionAction.SCANNER.action()
        // Assert
        verify(scannerService).toggle()
    }

    @Test
    fun filterActionShowsFilter() {
        // Act
        OptionAction.FILTER.action()
        // Assert
        verify(filter).show()
    }
}
