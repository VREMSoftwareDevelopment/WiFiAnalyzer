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
import android.content.Intent
import android.os.Build
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalResources
import androidx.core.net.toUri
import com.vrem.util.EMPTY
import com.vrem.util.SPACE_SEPARATOR
import com.vrem.util.packageInfo
import com.vrem.util.readFile
import com.vrem.util.signature
import com.vrem.wifianalyzer.MainContext
import com.vrem.wifianalyzer.R
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

private const val YEAR_FORMAT = "yyyy"
private const val LABEL_SEPARATOR = " - "

@Composable
fun AboutRoute() {
    val context = LocalContext.current
    val resources = LocalResources.current
    val readText: (Int) -> String = { readFile(resources, it) }
    AboutScreen(aboutInfo(context), readText, onWriteReview = { writeReview(context) })
}

private fun aboutInfo(context: Context): AboutInfo {
    val wiFiManagerWrapper = MainContext.INSTANCE.wiFiManagerWrapper
    return AboutInfo(
        context.packageName,
        version(context),
        copyright(context),
        device(),
        listOf(
            scanThrottle(wiFiManagerWrapper.isScanThrottleEnabled()),
            WiFiCheck(R.string.wifi_band_2ghz, CheckResult.PASSED),
            WiFiCheck(R.string.wifi_band_5ghz, checkResult(wiFiManagerWrapper.is5GHzBandSupported())),
            WiFiCheck(R.string.wifi_band_6ghz, checkResult(wiFiManagerWrapper.is6GHzBandSupported())),
        ),
    )
}

private fun device(): String = listOf(Build.MANUFACTURER, Build.BRAND, Build.MODEL).joinToString(LABEL_SEPARATOR)

private fun scanThrottle(enabled: Boolean): WiFiCheck =
    if (enabled) {
        WiFiCheck(R.string.wifi_throttling_on, CheckResult.FAILED)
    } else {
        WiFiCheck(R.string.wifi_throttling_off, CheckResult.PASSED)
    }

private fun checkResult(passed: Boolean): CheckResult = if (passed) CheckResult.PASSED else CheckResult.FAILED

private fun copyright(context: Context): String =
    context.resources.getString(R.string.app_copyright).trimEnd() + String.SPACE_SEPARATOR +
        SimpleDateFormat(YEAR_FORMAT, Locale.getDefault()).format(Date())

private fun version(context: Context): String {
    val settings = MainContext.INSTANCE.settings
    return applicationVersion(context) +
        (if (settings.cacheAvailable()) "C" else String.EMPTY) +
        " (" + Build.VERSION.RELEASE + "-" + Build.VERSION.SDK_INT + ") " +
        context.signature()
}

private fun applicationVersion(context: Context): String =
    runCatching {
        val packageInfo = context.packageInfo()
        packageInfo.versionName + LABEL_SEPARATOR + packageInfo.longVersionCode
    }.getOrDefault(String.EMPTY)

private fun writeReview(context: Context) {
    val url = "market://details?id=" + context.applicationContext.packageName
    val intent = Intent(Intent.ACTION_VIEW, url.toUri())
    runCatching {
        context.startActivity(intent)
    }.getOrElse {
        MainContext.INSTANCE.messageRequest.show(it)
    }
}
