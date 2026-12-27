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
package com.vrem.wifianalyzer

import android.os.Build
import android.os.Looper
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.navigation.NavigationMenu
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import kotlin.coroutines.ContinuationInterceptor

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class MainContextTest {
    private val mainActivity = RobolectricUtil.INSTANCE.mainActivity
    private val fixture = MainContext.INSTANCE

    @After
    fun tearDown() {
        fixture.navigationMenuController.selectNavigationMenu(mainActivity, NavigationMenu.ACCESS_POINTS)
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun coroutineScopeAvoidsTheAsyncMainDispatcher() {
        // Act
        val actual = fixture.coroutineScope.coroutineContext[ContinuationInterceptor]
        // Assert
        assertThat(actual).isNotEqualTo(Dispatchers.Main)
        assertThat(actual).isNotEqualTo(Dispatchers.Main.immediate)
    }

    @Test
    fun initializeWiresTheApplicationContextIntoMainContext() {
        // Act
        fixture.initialize(mainActivity)
        // Assert
        assertThat(fixture.applicationContext).isSameAs(mainActivity.applicationContext)
    }

    @Test
    fun filtersAdapterHasNoWiFiBandAdapterOffAccessPoints() {
        // Arrange
        fixture.navigationMenuController.selectNavigationMenu(mainActivity, NavigationMenu.ABOUT)
        // Act
        val actual = fixture.filtersAdapter.wiFiBandAdapter()
        // Assert
        assertThat(actual).isNull()
    }

    @Test
    fun coroutineScopeDispatchesOnTheMainThread() {
        // Arrange
        var actual: Looper? = null
        // Act
        fixture.coroutineScope.launch { actual = Looper.myLooper() }
        RobolectricUtil.INSTANCE.clearLooper()
        // Assert
        assertThat(actual).isEqualTo(Looper.getMainLooper())
    }
}
