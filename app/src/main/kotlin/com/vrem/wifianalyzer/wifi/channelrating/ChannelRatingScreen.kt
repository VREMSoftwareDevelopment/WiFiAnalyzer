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
package com.vrem.wifianalyzer.wifi.channelrating

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.progressSemantics
import androidx.compose.material3.Icon
import androidx.compose.material3.LocalTextStyle
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import com.vrem.wifianalyzer.R
import com.vrem.wifianalyzer.ui.AppColors
import com.vrem.wifianalyzer.ui.LightDarkPreviews
import com.vrem.wifianalyzer.ui.RefreshContainer
import com.vrem.wifianalyzer.ui.Spacing
import com.vrem.wifianalyzer.ui.WiFiAnalyzerTheme
import com.vrem.wifianalyzer.wifi.band.WiFiBand
import com.vrem.wifianalyzer.wifi.band.WiFiChannel
import com.vrem.wifianalyzer.wifi.band.WiFiWidth
import com.vrem.wifianalyzer.wifi.model.ChannelAPCount
import com.vrem.wifianalyzer.wifi.model.Strength

const val CHANNEL_RATING_LIST = "channelRatingList"

private const val STAR = "★"
private const val COLUMN_WEIGHT_RATING = 2.5f
private const val COLUMN_WEIGHT_CHANNEL = 1.3f
private const val COLUMN_WEIGHT_COUNT = 0.7f

@Composable
fun ChannelRatingScreen(
    uiState: ChannelRatingUiState,
    onRefresh: () -> Unit,
) {
    Column {
        BestChannels(uiState)
        ChannelRatingHeader()
        RefreshContainer(onRefresh, Modifier.fillMaxSize()) {
            key(uiState.wiFiBand) {
                LazyColumn(
                    Modifier.fillMaxSize().testTag(CHANNEL_RATING_LIST),
                    content = channelRatingRows(uiState.channels),
                )
            }
        }
    }
}

private fun channelRatingRows(channels: List<ChannelRatingItem>): LazyListScope.() -> Unit =
    {
        items(channels.size, { channels[it].wiFiChannel.channel }) { ChannelRatingRow(channels[it]) }
    }

@Composable
private fun BestChannels(uiState: ChannelRatingUiState) {
    Column(Modifier.padding(bottom = Spacing.large)) {
        Row {
            Text(
                stringResource(R.string.channel_rating_best),
                Modifier.padding(end = Spacing.small),
                color = AppColors.channel,
                fontWeight = FontWeight.Bold,
            )
            Text(
                bestChannelsMessage(LocalResources.current, uiState.wiFiBand, uiState.bestChannels),
                color = AppColors.error,
            )
        }
        bestChannels(uiState.bestChannels).forEach { (wiFiWidth, channels) ->
            Row(Modifier.padding(start = Spacing.large)) {
                Text(
                    stringResource(wiFiWidth.textResource),
                    Modifier.padding(end = Spacing.small),
                    color = AppColors.frequency,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    channels,
                    color = AppColors.success,
                    fontWeight = FontWeight.Bold,
                    overflow = TextOverflow.Ellipsis,
                    maxLines = 1,
                )
            }
        }
    }
}

@Composable
private fun ChannelRatingHeader() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Text(
            stringResource(R.string.channel_rating_heading_rating),
            Modifier.weight(COLUMN_WEIGHT_RATING).padding(end = Spacing.small),
            fontWeight = FontWeight.Bold,
        )
        Text(
            stringResource(R.string.channel_rating_heading_number),
            Modifier.weight(COLUMN_WEIGHT_CHANNEL).padding(horizontal = Spacing.small),
            fontWeight = FontWeight.Bold,
        )
        Box(Modifier.weight(COLUMN_WEIGHT_COUNT)) {
            val fontSize = MaterialTheme.typography.bodyLarge.fontSize
            Icon(
                painterResource(R.drawable.ic_network_wifi),
                stringResource(R.string.channel_rating_heading_count),
                Modifier.size(with(LocalDensity.current) { fontSize.toDp() }),
            )
        }
    }
}

@Composable
private fun ChannelRatingRow(channelRatingItem: ChannelRatingItem) {
    Row(Modifier.padding(top = Spacing.small), verticalAlignment = Alignment.CenterVertically) {
        Stars(channelRatingItem.strength, Modifier.weight(COLUMN_WEIGHT_RATING).padding(end = Spacing.small))
        Row(Modifier.weight(COLUMN_WEIGHT_CHANNEL).padding(horizontal = Spacing.small)) {
            Text(
                channelRatingItem.wiFiChannel.channel.toString(),
                Modifier.padding(end = Spacing.small),
                color = AppColors.channelNumber,
                fontWeight = FontWeight.Bold,
            )
            Text(stringResource(channelRatingItem.wiFiWidth.textResource), fontWeight = FontWeight.Bold)
        }
        Text(
            channelRatingItem.count.toString(),
            Modifier.weight(COLUMN_WEIGHT_COUNT),
            color = AppColors.selected,
            fontWeight = FontWeight.Bold,
        )
    }
}

@Composable
private fun Stars(
    strength: Strength,
    modifier: Modifier,
) {
    val starRange = starRange(strength)
    val starWidth = rememberTextMeasurer().measure(STAR, LocalTextStyle.current).size.width
    BoxWithConstraints(modifier.progressSemantics(starRange.current, starRange.range, starRange.steps)) {
        val starsPerLevel = starsPerLevel(constraints.maxWidth, starWidth)
        Row(Modifier.clearAndSetSemantics {}) {
            starColors(strength, starsPerLevel).forEach {
                Text(STAR, color = it.color())
            }
        }
    }
}

@LightDarkPreviews
@Composable
fun ChannelRatingScreenPreview() {
    val channels =
        listOf(
            ChannelRatingItem(WiFiChannel(1, 2412), WiFiWidth.MHZ_20, 3, Strength.ONE),
            ChannelRatingItem(WiFiChannel(6, 2437), WiFiWidth.MHZ_20, 0, Strength.FOUR),
            ChannelRatingItem(WiFiChannel(11, 2462), WiFiWidth.MHZ_20, 1, Strength.THREE),
        )
    val bestChannels = listOf(ChannelAPCount(WiFiChannel(6, 2437), WiFiWidth.MHZ_20, 0))
    val uiState = ChannelRatingUiState(WiFiBand.GHZ2, channels, bestChannels)
    WiFiAnalyzerTheme {
        ChannelRatingScreen(uiState, onRefresh = {})
    }
}
