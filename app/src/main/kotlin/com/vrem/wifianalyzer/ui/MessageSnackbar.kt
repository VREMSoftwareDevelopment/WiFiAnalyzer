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
package com.vrem.wifianalyzer.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import com.vrem.annotation.OpenClass
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

@OpenClass
class MessageRequest {
    private val messageState = MutableStateFlow<String?>(null)

    fun message(): StateFlow<String?> = messageState

    fun show(message: String) {
        messageState.value = message
    }

    fun show(throwable: Throwable) = show(throwable.localizedMessage ?: throwable.toString())

    fun dismiss() {
        messageState.value = null
    }
}

@Composable
fun MessageSnackbar(
    message: String?,
    onDismiss: () -> Unit,
) {
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(message, block = showSnackbar(snackbarHostState, message, onDismiss))
    SnackbarHost(snackbarHostState) { ThemedSnackbar(it.visuals.message) }
}

private fun showSnackbar(
    snackbarHostState: SnackbarHostState,
    message: String?,
    onDismiss: () -> Unit,
): suspend CoroutineScope.() -> Unit =
    {
        if (message != null) {
            snackbarHostState.showSnackbar(message, duration = SnackbarDuration.Short)
            onDismiss()
        }
    }

@Composable
private fun ThemedSnackbar(message: String) {
    Snackbar(
        Modifier.padding(Spacing.medium),
        containerColor = MaterialTheme.colorScheme.surfaceContainerHigh,
        contentColor = MaterialTheme.colorScheme.onSurface,
    ) {
        Text(message, style = MaterialTheme.typography.bodyLarge)
    }
}

@LightDarkPreviews
@Composable
fun MessageSnackbarPreview() {
    WiFiAnalyzerTheme {
        MessageSnackbar("Export failed", onDismiss = {})
    }
}
