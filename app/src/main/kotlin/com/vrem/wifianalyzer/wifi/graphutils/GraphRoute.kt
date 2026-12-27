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
package com.vrem.wifianalyzer.wifi.graphutils

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.vrem.wifianalyzer.ui.runOnDispose
import kotlinx.coroutines.CoroutineScope

@Composable
fun GraphRoute(graphAdapterFactory: () -> GraphAdapter) {
    val graphViewModel: GraphViewModel = viewModel()
    val graphAdapter = remember { graphAdapterFactory() }
    val uiState by graphViewModel.uiState.collectAsStateWithLifecycle()
    LifecycleEventEffect(Lifecycle.Event.ON_RESUME, onEvent = graphViewModel::refresh)
    LaunchedEffect(uiState, block = updateGraphs(graphAdapter, uiState))
    DisposableEffect(graphAdapter, effect = runOnDispose(graphAdapter::destroy))
    graphAdapter.graphWrapper(uiState.wiFiBand).Screen(graphViewModel::refresh)
}

private fun updateGraphs(
    graphAdapter: GraphAdapter,
    uiState: GraphUiState,
): suspend CoroutineScope.() -> Unit = { graphAdapter.update(uiState) }
