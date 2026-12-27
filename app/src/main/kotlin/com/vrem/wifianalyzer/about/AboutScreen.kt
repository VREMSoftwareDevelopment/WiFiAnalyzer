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

import androidx.annotation.DrawableRes
import androidx.annotation.RawRes
import androidx.annotation.StringRes
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.sp
import com.vrem.util.EMPTY
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.Link
import com.vrem.wifianalyzer.ui.SemanticColor
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

private val NOTICE_TEXT_SIZE = 8.sp

enum class CheckResult(
    @DrawableRes val icon: Int,
    val color: SemanticColor,
) {
    PASSED(R.drawable.ic_check, SemanticColor.SUCCESS),
    FAILED(R.drawable.ic_close, SemanticColor.ERROR),
}

class WiFiCheck(
    @StringRes val text: Int,
    val result: CheckResult,
)

class AboutInfo(
    val packageName: String,
    val version: String,
    val copyright: String,
    val device: String,
    val wiFiChecks: List<WiFiCheck>,
)

enum class Notice(
    @StringRes val title: Int,
    @RawRes val text: Int,
    val fontSize: TextUnit,
) {
    GPL(R.string.gpl, R.raw.gpl, NOTICE_TEXT_SIZE),
    AL(R.string.al, R.raw.al, NOTICE_TEXT_SIZE),
    CONTRIBUTORS(R.string.about_contributor_title, R.raw.contributors, TextUnit.Unspecified),
}

@Composable
fun AboutScreen(
    aboutInfo: AboutInfo,
    readText: (Int) -> String,
    onWriteReview: () -> Unit,
) {
    val notice = rememberSaveable { mutableStateOf<Notice?>(null) }
    Column(Modifier.fillMaxSize()) {
        Header(aboutInfo)
        Text(aboutInfo.device, fontWeight = FontWeight.Bold)
        aboutInfo.wiFiChecks.forEach { WiFiCheckRow(it) }
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(vertical = Spacing.large),
        ) {
            Link(stringResource(R.string.app_url))
            Title(R.string.about_license_title)
            NoticeLink(Notice.GPL, show(notice, Notice.GPL))
            Link(stringResource(R.string.gpl_url))
            Title(R.string.about_description_title)
            Text(stringResource(R.string.about_description_text))
            LabeledLink(R.string.about_documentation, R.string.about_documentation_url)
            LabeledLink(R.string.about_how_to, R.string.about_how_to_url)
            LabeledLink(R.string.about_faq, R.string.about_faq_url)
            LabeledLink(R.string.about_privacy_policy, R.string.about_privacy_policy_url)
            FilledTonalButton(show(notice, Notice.CONTRIBUTORS), Modifier.padding(top = Spacing.large)) {
                Text(stringResource(R.string.about_contributor_title))
            }
            FilledTonalButton(onWriteReview, Modifier.padding(top = Spacing.large)) {
                Text(stringResource(R.string.about_write_review))
            }
            Title(R.string.about_libraries_title)
            Library(R.string.about_library_graph, R.string.about_library_graph_url, show(notice, Notice.AL))
            Library(R.string.about_library_material, R.string.about_library_material_url, show(notice, Notice.AL))
            Toolchain(show(notice, Notice.AL))
        }
    }
    notice.value?.let { NoticeDialog(it, readText(it.text), close(notice)) }
}

private fun show(
    notice: MutableState<Notice?>,
    value: Notice,
): () -> Unit = { notice.value = value }

private fun close(notice: MutableState<Notice?>): () -> Unit = { notice.value = null }

@Composable
private fun Header(aboutInfo: AboutInfo) {
    Row(Modifier.padding(bottom = Spacing.large), verticalAlignment = Alignment.CenterVertically) {
        Image(painterResource(R.drawable.ic_app), stringResource(R.string.app_full_name))
        Column(Modifier.padding(horizontal = Spacing.large)) {
            Text(stringResource(R.string.app_full_name), fontWeight = FontWeight.Bold)
            Text(aboutInfo.packageName)
            Text(aboutInfo.version, fontWeight = FontWeight.Bold)
            Text(stringResource(R.string.app_company_name), fontWeight = FontWeight.Bold)
            Text(aboutInfo.copyright, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
private fun WiFiCheckRow(wiFiCheck: WiFiCheck) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(painterResource(wiFiCheck.result.icon), null, tint = wiFiCheck.result.color.color())
        Text(
            stringResource(wiFiCheck.text),
            Modifier.padding(start = Spacing.large),
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun Title(
    @StringRes text: Int,
) {
    Text(
        stringResource(text),
        Modifier
            .padding(vertical = Spacing.large)
            .semantics { heading() },
        fontStyle = FontStyle.Italic,
    )
}

@Composable
private fun LabeledLink(
    @StringRes label: Int,
    @StringRes url: Int,
) {
    Text(stringResource(label), Modifier.padding(top = Spacing.large))
    Link(stringResource(url))
}

@Composable
private fun NoticeLink(
    notice: Notice,
    onClick: () -> Unit,
) {
    Text(
        stringResource(notice.title),
        Modifier.clickable(role = Role.Button, onClick = onClick),
        textDecoration = TextDecoration.Underline,
    )
}

@Composable
private fun Library(
    @StringRes name: Int,
    @StringRes url: Int,
    onLicense: () -> Unit,
) {
    Text(stringResource(name))
    Column(Modifier.padding(start = Spacing.large)) {
        Link(stringResource(url))
        ApacheLicense(onLicense)
    }
}

@Composable
private fun Toolchain(onLicense: () -> Unit) {
    Text(stringResource(R.string.about_library_toolchain))
    Column(Modifier.padding(start = Spacing.large)) {
        ApacheLicense(onLicense)
    }
}

@Composable
private fun ApacheLicense(onLicense: () -> Unit) {
    NoticeLink(Notice.AL, onLicense)
    Link(stringResource(R.string.al_url))
}

@Composable
private fun NoticeDialog(
    notice: Notice,
    text: String,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onDismiss) { Text(stringResource(android.R.string.ok)) } },
        title = { Text(stringResource(notice.title)) },
        text = {
            Text(
                text,
                Modifier.verticalScroll(rememberScrollState()),
                fontSize = notice.fontSize,
                style = MaterialTheme.typography.bodyLarge,
            )
        },
    )
}

@LightDarkPreviews
@Composable
fun AboutScreenPreview() {
    val wiFiChecks =
        listOf(
            WiFiCheck(R.string.wifi_throttling_off, CheckResult.PASSED),
            WiFiCheck(R.string.wifi_band_2ghz, CheckResult.PASSED),
            WiFiCheck(R.string.wifi_band_5ghz, CheckResult.PASSED),
            WiFiCheck(R.string.wifi_band_6ghz, CheckResult.FAILED),
        )
    val aboutInfo =
        AboutInfo(
            "com.vrem.wifianalyzer",
            "4.0.1 - 73C (17-37) c4460f",
            "Copyright © 2015 -2026",
            "Google - google - Pixel 9",
            wiFiChecks,
        )
    WiFiAnalyzerTheme {
        AboutScreen(aboutInfo, readText = { String.EMPTY }, onWriteReview = {})
    }
}
