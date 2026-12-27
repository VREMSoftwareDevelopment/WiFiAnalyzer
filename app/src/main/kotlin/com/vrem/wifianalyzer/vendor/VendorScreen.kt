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

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import com.vrem.util.specialTrim
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.NoData
import com.vrem.wifianalyzer.ui.SearchField
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

const val VENDOR_ROW = "vendorRow"

@Composable
fun VendorScreen(
    findVendors: (String) -> List<String>,
    findMacAddresses: (String) -> List<String>,
) {
    val query = rememberTextFieldState()
    val vendors = findVendors(query.text.toString().specialTrim())
    Column {
        SearchField(query, R.string.vendor_search_hint, KeyboardCapitalization.Characters)
        if (vendors.isEmpty()) {
            NoData()
        } else {
            LazyColumn(Modifier.fillMaxSize(), content = vendorRows(vendors, findMacAddresses))
        }
    }
}

private fun vendorRows(
    vendors: List<String>,
    findMacAddresses: (String) -> List<String>,
): LazyListScope.() -> Unit =
    {
        items(vendors.size, { vendors[it] }) { VendorRow(vendors[it], findMacAddresses(vendors[it])) }
    }

@Composable
private fun VendorRow(
    vendorName: String,
    macAddresses: List<String>,
) {
    SelectionContainer {
        Column(
            Modifier
                .padding(top = Spacing.small)
                .testTag(VENDOR_ROW),
        ) {
            Text(vendorName, fontWeight = FontWeight.Bold)
            Text(
                macAddresses.joinToString(),
                Modifier.padding(start = Spacing.extraLarge),
                color = AppColors.channel,
            )
        }
    }
}

@LightDarkPreviews
@Composable
fun VendorScreenPreview() {
    WiFiAnalyzerTheme {
        VendorScreen(
            findVendors = { listOf("CISCO MERAKI", "CISCO SYSTEMS INC") },
            findMacAddresses = { listOf("00:18:0A", "00:84:1E", "08:6A:0B") },
        )
    }
}
