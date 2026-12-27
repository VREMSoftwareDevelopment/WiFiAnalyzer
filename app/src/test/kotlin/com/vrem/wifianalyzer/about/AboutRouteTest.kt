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
package com.vrem.wifianalyzer.about

import android.content.Context
import android.content.ContextWrapper
import android.content.Intent
import android.os.Build
import androidx.activity.ComponentActivity
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.test.hasAnyAncestor
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isDialog
import androidx.compose.ui.test.junit4.v2.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.core.net.toUri
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.util.packageInfo
import com.vrem.util.readFile
import com.vrem.wifianalyzer.MainContextHelper
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.navigation.NavigationMenu
import com.vrem.wifianalyzer.navigation.ScreenHost
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import java.text.SimpleDateFormat
import java.util.Date

private const val THROTTLING_DISABLED = "Wi-Fi scan throttling is disabled"
private const val THROTTLING_ENABLED = "Wi-Fi scan throttling is enabled"
private const val WRITE_A_REVIEW = "Write a Review"

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class AboutRouteTest {
    @get:Rule
    val composeTestRule = createAndroidComposeRule<ComponentActivity>()

    private val activity: ComponentActivity get() = composeTestRule.activity
    private val settings = MainContextHelper.INSTANCE.settings
    private val wiFiManagerWrapper = MainContextHelper.INSTANCE.wiFiManagerWrapper

    @Before
    fun setUp() {
        doReturn(false).whenever(wiFiManagerWrapper).isScanThrottleEnabled()
        doReturn(false).whenever(wiFiManagerWrapper).is5GHzBandSupported()
        doReturn(false).whenever(wiFiManagerWrapper).is6GHzBandSupported()
        doReturn(true).whenever(settings).cacheAvailable()
    }

    @After
    fun tearDown() {
        verify(wiFiManagerWrapper).isScanThrottleEnabled()
        verify(wiFiManagerWrapper).is5GHzBandSupported()
        verify(wiFiManagerWrapper).is6GHzBandSupported()
        verify(settings).cacheAvailable()
        MainContextHelper.INSTANCE.restore()
    }

    @Test
    fun aboutRoute() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText("WiFiAnalyzer (open-source)").assertExists()
    }

    @Test
    fun versionNumber() {
        // Arrange
        val packageInfo = activity.packageInfo()
        val expected =
            packageInfo.versionName + " - " + packageInfo.longVersionCode + "C" +
                " (" + Build.VERSION.RELEASE + "-" + Build.VERSION.SDK_INT + ") "
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(expected).assertExists()
    }

    @Test
    fun packageName() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(activity.packageName).assertExists()
    }

    @Test
    fun copyright() {
        // Arrange
        val expected = "Copyright © 2015 - " + SimpleDateFormat("yyyy").format(Date())
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(expected).assertExists()
    }

    @Test
    fun device() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText("robolectric - robolectric - robolectric").assertExists()
    }

    @Test
    fun scanThrottleDisabled() {
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(THROTTLING_DISABLED).assertExists()
        composeTestRule.onNodeWithText(THROTTLING_ENABLED).assertDoesNotExist()
    }

    @Test
    fun scanThrottleEnabled() {
        // Arrange
        doReturn(true).whenever(wiFiManagerWrapper).isScanThrottleEnabled()
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText(THROTTLING_ENABLED).assertExists()
        composeTestRule.onNodeWithText(THROTTLING_DISABLED).assertDoesNotExist()
    }

    @Test
    fun bands() {
        // Arrange
        doReturn(true).whenever(wiFiManagerWrapper).is5GHzBandSupported()
        doReturn(true).whenever(wiFiManagerWrapper).is6GHzBandSupported()
        // Act
        showRoute()
        // Assert
        composeTestRule.onNodeWithText("2.4 GHz").assertExists()
        composeTestRule.onNodeWithText("5 GHz").assertExists()
        composeTestRule.onNodeWithText("6 GHz").assertExists()
    }

    @Test
    fun writeReview() {
        // Arrange
        showRoute()
        // Act
        composeTestRule.onNodeWithText(WRITE_A_REVIEW).performScrollTo().performClick()
        // Assert
        val actual = shadowOf(activity).nextStartedActivity
        assertThat(actual.action).isEqualTo(Intent.ACTION_VIEW)
        assertThat(actual.data).isEqualTo(("market://details?id=" + activity.packageName).toUri())
    }

    @Test
    fun writeReviewFailureShowsMessage() {
        // Arrange
        val messageRequest = MainContextHelper.INSTANCE.messageRequest
        val exception = RuntimeException("error")
        showRoute(StartActivityFailingContext(activity, exception))
        // Act
        composeTestRule.onNodeWithText(WRITE_A_REVIEW).performScrollTo().performClick()
        // Assert
        verify(messageRequest).show(exception)
    }

    @Test
    fun notice() {
        // Arrange
        val expected = readFile(activity.resources, R.raw.contributors)
        showRoute()
        // Act
        composeTestRule.onNodeWithText("Contributors").performScrollTo().performClick()
        // Assert
        composeTestRule.onNode(hasText(expected) and hasAnyAncestor(isDialog())).assertExists()
    }

    private fun showRoute(context: Context = activity) {
        composeTestRule.setContent {
            CompositionLocalProvider(LocalContext provides context) { ScreenHost(NavigationMenu.ABOUT) }
        }
    }

    private class StartActivityFailingContext(
        base: Context,
        private val exception: RuntimeException,
    ) : ContextWrapper(base) {
        override fun startActivity(intent: Intent) = throw exception
    }
}
