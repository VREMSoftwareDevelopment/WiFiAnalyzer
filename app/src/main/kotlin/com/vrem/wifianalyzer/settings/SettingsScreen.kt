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

import androidx.annotation.DrawableRes
import androidx.annotation.StringRes
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ProvideTextStyle
import androidx.compose.material3.RadioButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchColors
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.MutableIntState
import androidx.compose.runtime.MutableState
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.Dp
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.NoData
import com.vrem.wifianalyzer.ui.SearchField
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme

private const val HEIGHT_RATIO = 0.6f
private const val SWITCH_TRACK_ALPHA = 0.3f

@Composable
fun SettingsScreen(
    groups: List<List<Setting>>,
    experimental: List<Setting>,
    onReset: () -> Unit,
) {
    val resets = remember { mutableIntStateOf(0) }
    val confirm = rememberSaveable { mutableStateOf(false) }
    Column(Modifier.verticalScroll(rememberScrollState())) {
        key(resets.intValue) {
            groups.forEach { group ->
                group.forEach { SettingRow(it) }
                HorizontalDivider()
            }
        }
        SettingItem(R.drawable.ic_reset, R.string.reset_title, null, Modifier.clickable { confirm.value = true })
        HorizontalDivider()
        Text(
            stringResource(R.string.experimental_title),
            Modifier
                .padding(Spacing.large)
                .semantics { heading() },
            MaterialTheme.colorScheme.secondary,
        )
        key(resets.intValue) {
            experimental.forEach { SettingRow(it) }
        }
    }
    if (confirm.value) {
        ResetDialog(reset(onReset, resets, confirm), close(confirm))
    }
}

private fun reset(
    onReset: () -> Unit,
    resets: MutableIntState,
    open: MutableState<Boolean>,
): () -> Unit =
    {
        onReset()
        resets.intValue++
        open.value = false
    }

@Composable
private fun ResetDialog(
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onConfirm) { Text(stringResource(R.string.reset_title)) } },
        dismissButton = { TextButton(onDismiss) { Text(stringResource(android.R.string.cancel)) } },
        title = { Text(stringResource(R.string.reset_confirmation_title)) },
    )
}

@Composable
private fun SettingRow(setting: Setting) {
    when (setting) {
        is ChoiceSetting -> ChoiceItem(setting)
        is SwitchSetting -> SwitchItem(setting)
    }
}

@Composable
private fun ChoiceItem(setting: ChoiceSetting) {
    val value = remember { mutableStateOf(setting.value()) }
    val open = rememberSaveable { mutableStateOf(false) }
    SettingItem(
        setting.icon,
        setting.title,
        stringResource(setting.summary, setting.name(value.value)),
        Modifier.clickable { open.value = true },
    )
    if (open.value) {
        val onSelect = select(setting, value, open)
        val onDismiss = close(open)
        if (setting.searchable) {
            SearchChoiceDialog(setting.title, setting.choices, value.value, onSelect, onDismiss)
        } else {
            ChoiceDialog(setting.title, setting.choices, value.value, onSelect, onDismiss)
        }
    }
}

private fun select(
    setting: ChoiceSetting,
    value: MutableState<String>,
    open: MutableState<Boolean>,
): (String) -> Unit =
    {
        setting.save(it)
        value.value = setting.value()
        open.value = false
    }

private fun close(open: MutableState<Boolean>): () -> Unit = { open.value = false }

@Composable
private fun SwitchItem(setting: SwitchSetting) {
    val checked = remember { mutableStateOf(setting.value()) }
    SettingItem(setting.icon, setting.title, null, Modifier.toggle(setting, checked)) {
        Switch(checked.value, null, colors = switchColors())
    }
}

@Composable
private fun switchColors(): SwitchColors =
    SwitchDefaults.colors(
        checkedThumbColor = MaterialTheme.colorScheme.primary,
        checkedTrackColor = MaterialTheme.colorScheme.primary.copy(alpha = SWITCH_TRACK_ALPHA),
        checkedBorderColor = Color.Transparent,
        uncheckedBorderColor = Color.Transparent,
    )

private fun Modifier.toggle(
    setting: SwitchSetting,
    checked: MutableState<Boolean>,
): Modifier =
    toggleable(checked.value, role = Role.Switch) {
        setting.save(it)
        checked.value = setting.value()
    }

@Composable
private fun SettingItem(
    @DrawableRes icon: Int,
    @StringRes title: Int,
    summary: String?,
    modifier: Modifier,
    trailing: @Composable () -> Unit = {},
) {
    Row(
        modifier
            .fillMaxWidth()
            .padding(Spacing.large),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(painterResource(icon), null, tint = Color.Unspecified)
        Column(
            Modifier
                .weight(1f)
                .padding(start = Spacing.large),
        ) {
            Text(stringResource(title), color = MaterialTheme.colorScheme.onSurface)
            summary?.let { Text(it) }
        }
        trailing()
    }
}

@Composable
private fun ChoiceDialog(
    @StringRes title: Int,
    choices: List<Data>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    AlertDialog(
        onDismiss,
        { TextButton(onDismiss) { Text(stringResource(android.R.string.cancel)) } },
        title = { Text(stringResource(title)) },
        text = {
            ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
                ChoiceList(choices, selected, onSelect)
            }
        },
    )
}

@Composable
private fun SearchChoiceDialog(
    @StringRes title: Int,
    choices: List<Data>,
    selected: String,
    onSelect: (String) -> Unit,
    onDismiss: () -> Unit,
) {
    val query = rememberTextFieldState()
    val found = choices.search(query.text.toString())
    AlertDialog(
        onDismiss,
        { TextButton(onDismiss) { Text(stringResource(android.R.string.cancel)) } },
        title = { Text(stringResource(title)) },
        text = {
            ProvideTextStyle(MaterialTheme.typography.bodyLarge) {
                Column(Modifier.height(dialogHeight())) {
                    SearchField(query, android.R.string.search_go, KeyboardCapitalization.None)
                    if (found.isEmpty()) {
                        NoData()
                    } else {
                        ChoiceList(found, selected, onSelect)
                    }
                }
            }
        },
    )
}

@Composable
private fun ChoiceList(
    choices: List<Data>,
    selected: String,
    onSelect: (String) -> Unit,
) {
    key(choices) {
        LazyColumn(
            state = rememberLazyListState(selectedIndex(choices, selected)),
            content = choiceRows(choices, selected, onSelect),
        )
    }
}

private fun selectedIndex(
    choices: List<Data>,
    selected: String,
): Int = choices.indexOfFirst { it.code == selected }.coerceAtLeast(0)

private fun choiceRows(
    choices: List<Data>,
    selected: String,
    onSelect: (String) -> Unit,
): LazyListScope.() -> Unit =
    {
        items(choices.size, { choices[it].code }) { ChoiceRow(choices[it], choices[it].code == selected, onSelect) }
    }

@Composable
private fun ChoiceRow(
    choice: Data,
    selected: Boolean,
    onSelect: (String) -> Unit,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .minimumInteractiveComponentSize()
            .select(choice, selected, onSelect),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        RadioButton(selected, null)
        Text(choice.name, Modifier.padding(start = Spacing.large))
    }
}

private fun Modifier.select(
    choice: Data,
    selected: Boolean,
    onSelect: (String) -> Unit,
): Modifier = selectable(selected, role = Role.RadioButton) { onSelect(choice.code) }

@Composable
private fun dialogHeight(): Dp =
    with(LocalDensity.current) { (LocalWindowInfo.current.containerSize.height * HEIGHT_RATIO).toDp() }

@LightDarkPreviews
@Composable
fun SettingsScreenPreview() {
    val choices = listOf(Data("0", "Dark"), Data("1", "Light"))
    val theme =
        ChoiceSetting(
            R.string.theme_title,
            R.drawable.ic_color_lens,
            R.string.theme_summary,
            choices,
            false,
            { "0" },
            {},
        )
    val keepScreenOn = SwitchSetting(R.string.keep_screen_on_title, R.drawable.ic_brightness_low, { true }, {})
    val cacheOff = SwitchSetting(R.string.cache_off_title, R.drawable.ic_history, { false }, {})
    val groups = listOf(listOf(theme, keepScreenOn))
    val experimental = listOf(cacheOff)
    WiFiAnalyzerTheme {
        SettingsScreen(groups, experimental, onReset = {})
    }
}
