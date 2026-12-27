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

import androidx.annotation.StringRes
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.InputTransformation
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.TextFieldState
import androidx.compose.foundation.text.input.maxLengthTrim
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.DialogLightDarkPreviews
import com.vrem.wifianalyzer.ui.IconSize
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.model.Security
import com.vrem.wifianalyzer.wifi.model.Strength
import kotlinx.coroutines.CoroutineScope

private const val SSID_MAX_LENGTH = 25

@Composable
fun FilterScreen(
    ssidAdapter: SSIDAdapter,
    wiFiBandAdapter: WiFiBandAdapter?,
    strengthAdapter: StrengthAdapter,
    securityAdapter: SecurityAdapter,
) {
    Column(Modifier.verticalScroll(rememberScrollState())) {
        Separator()
        SSIDFilter(ssidAdapter)
        if (wiFiBandAdapter != null) {
            EnumFilter(R.string.filter_wifi_band_title, wiFiBandAdapter) { wiFiBand, color ->
                FilterText(wiFiBand.textResource, color)
            }
        }
        EnumFilter(R.string.filter_strength_title, strengthAdapter) { strength, color ->
            Icon(
                painterResource(strength.imageResource),
                null,
                Modifier.size(IconSize.large),
                color,
            )
        }
        EnumFilter(R.string.filter_security_title, securityAdapter) { security, color ->
            FilterText(security.textResource, color)
        }
    }
}

@Composable
private fun SSIDFilter(ssidAdapter: SSIDAdapter) {
    val ssids = rememberTextFieldState(ssidAdapter.text())
    LaunchedEffect(ssids, block = ssidChanges(ssids, ssidAdapter))
    Column(Modifier.padding(top = Spacing.large)) {
        Text(stringResource(R.string.filter_ssid_title))
        TextField(
            ssids,
            Modifier.fillMaxWidth(),
            placeholder = { Text(stringResource(R.string.filter_ssid_hint)) },
            inputTransformation = InputTransformation.maxLengthTrim(SSID_MAX_LENGTH),
            lineLimits = TextFieldLineLimits.SingleLine,
            colors =
                TextFieldDefaults.colors(
                    focusedContainerColor = Color.Transparent,
                    unfocusedContainerColor = Color.Transparent,
                ),
        )
    }
}

private fun ssidChanges(
    ssids: TextFieldState,
    ssidAdapter: SSIDAdapter,
): suspend CoroutineScope.() -> Unit =
    {
        snapshotFlow { ssids.text }.collect { ssidAdapter.text(it) }
    }

@Composable
private fun <T : Enum<T>> EnumFilter(
    @StringRes title: Int,
    adapter: EnumFilterAdapter<T>,
    item: @Composable (T, Color) -> Unit,
) {
    Column(Modifier.padding(top = Spacing.large)) {
        Text(stringResource(title))
        FlowRow(
            Modifier.fillMaxWidth().padding(
                top = Spacing.medium,
                bottom = Spacing.large,
            ),
            horizontalArrangement = Arrangement.SpaceAround,
        ) {
            adapter.defaults.forEach { value ->
                Box(
                    Modifier.toggle(adapter, value),
                    contentAlignment = Alignment.Center,
                ) {
                    item(value, adapter.color(value).color())
                }
            }
        }
        Separator()
    }
}

private fun <T : Enum<T>> Modifier.toggle(
    adapter: EnumFilterAdapter<T>,
    value: T,
): Modifier = toggleable(adapter.contains(value), role = Role.Checkbox) { adapter.toggle(value) }

@Composable
private fun FilterText(
    @StringRes text: Int,
    color: Color,
) {
    Text(stringResource(text), color = color, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
}

@Composable
private fun Separator() {
    HorizontalDivider()
}

@DialogLightDarkPreviews
@Composable
fun FilterScreenPreview() {
    WiFiAnalyzerTheme {
        Box(Modifier.padding(Spacing.large)) {
            FilterScreen(
                SSIDAdapter(setOf("HOME", "OFFICE")),
                WiFiBandAdapter(setOf(WiFiBand.GHZ2, WiFiBand.GHZ5)),
                StrengthAdapter(setOf(Strength.THREE, Strength.FOUR)),
                SecurityAdapter(setOf(Security.WPA2, Security.WPA3)),
            )
        }
    }
}
