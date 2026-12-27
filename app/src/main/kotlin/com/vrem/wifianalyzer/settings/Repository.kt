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

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.preferences.SharedPreferencesMigration
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.distinctUntilChangedBy
import kotlinx.coroutines.flow.drop
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import java.io.IOException

private const val DATA_STORE_NAME = "settings"
private const val DEFAULT_SHARED_PREFERENCES_SUFFIX = "_preferences"

private val dataStoreScope = CoroutineScope(SupervisorJob() + Dispatchers.IO.limitedParallelism(1))

fun sharedPreferencesMigrations(context: Context) =
    listOf(SharedPreferencesMigration(context, context.packageName + DEFAULT_SHARED_PREFERENCES_SUFFIX))

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = DATA_STORE_NAME,
    corruptionHandler = ReplaceFileCorruptionHandler { emptyPreferences() },
    produceMigrations = ::sharedPreferencesMigrations,
    scope = dataStoreScope,
)

fun makeRepository(context: Context): Repository = Repository(context, context.settingsDataStore, dataStoreScope)

class Repository(
    private val context: Context,
    private val dataStore: DataStore<Preferences>,
    private val coroutineScope: CoroutineScope,
) {
    private var snapshot: Preferences = runBlocking { preferences().first() }

    fun changes(vararg ignoredKeys: Int): Flow<Preferences> =
        preferences().distinctUntilChangedBy { withoutKeys(it, ignoredKeys) }.drop(1)

    fun save(
        key: Int,
        value: Int,
    ): Unit = save(key, value.toString())

    fun save(
        key: Int,
        value: String,
    ) {
        persist(stringPreferencesKey(context.getString(key)), value)
    }

    fun save(
        key: Int,
        value: Boolean,
    ) {
        persist(booleanPreferencesKey(context.getString(key)), value)
    }

    fun saveStringSet(
        key: Int,
        values: Set<String>,
    ) {
        persist(stringSetPreferencesKey(context.getString(key)), values)
    }

    fun remove(key: Int) {
        val preferencesKey = stringPreferencesKey(context.getString(key))
        update { it.remove(preferencesKey) }
    }

    fun clear() {
        val write = update { it.clear() }
        runBlocking { write.join() }
    }

    fun stringAsInteger(
        key: Int,
        defaultValue: Int,
    ): Int = string(key, defaultValue.toString()).toIntOrNull() ?: defaultValue

    fun string(
        key: Int,
        defaultValue: String,
    ): String = read(stringPreferencesKey(context.getString(key)), defaultValue)

    fun boolean(
        key: Int,
        defaultValue: Boolean,
    ): Boolean = read(booleanPreferencesKey(context.getString(key)), defaultValue)

    fun stringSet(
        key: Int,
        defaultValues: Set<String>,
    ): Set<String> = read(stringSetPreferencesKey(context.getString(key)), defaultValues)

    private inline fun <reified T : Any> read(
        key: Preferences.Key<T>,
        defaultValue: T,
    ): T =
        when (val value: Any? = snapshot[key]) {
            null -> defaultValue
            is T -> value
            else -> persist(key, defaultValue)
        }

    private fun <T : Any> persist(
        key: Preferences.Key<T>,
        value: T,
    ): T {
        update { it[key] = value }
        return value
    }

    private fun update(transform: (MutablePreferences) -> Unit): Job {
        snapshot = snapshot.toMutablePreferences().apply(transform)
        return write(transform)
    }

    private fun write(transform: (MutablePreferences) -> Unit): Job =
        coroutineScope.launch {
            try {
                dataStore.edit { transform(it) }
            } catch (e: IOException) {
                // the snapshot already holds the value
            }
        }

    private fun withoutKeys(
        preferences: Preferences,
        keys: IntArray,
    ): Preferences =
        preferences.toMutablePreferences().apply {
            keys.forEach { remove(stringPreferencesKey(context.getString(it))) }
        }

    private fun preferences(): Flow<Preferences> =
        dataStore.data
            .catch { if (it is IOException) emit(emptyPreferences()) else throw it }
}
