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
package com.vrem.wifianalyzer.wifi.scanner

import com.vrem.annotation.OpenClass
import com.vrem.wifianalyzer.settings.Settings
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.seconds

private val DELAY_INITIAL = 1.milliseconds

@OpenClass
class PeriodicScan(
    private val scanner: ScannerService,
    private val coroutineScope: CoroutineScope,
    private val settings: Settings,
) {
    private var job: Job? = null
    private val runningState = MutableStateFlow(false)

    fun running(): StateFlow<Boolean> = runningState

    fun stop() {
        job?.cancel()
        job = null
        runningState.value = false
    }

    fun start() {
        stop()
        job = scanLoop()
        runningState.value = true
    }

    private fun scanLoop(): Job =
        coroutineScope.launch {
            delay(DELAY_INITIAL)
            while (true) {
                scanner.update()
                delay(settings.scanSpeed().seconds)
            }
        }
}
