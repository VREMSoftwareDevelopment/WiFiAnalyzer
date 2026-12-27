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
import android.content.SharedPreferences
import android.os.Build
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import org.assertj.core.api.Assertions.assertThat
import org.junit.After
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.annotation.Config
import java.io.File
import java.nio.file.Files

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class RepositoryMigrationTest {
    private val scanSpeed = "7"
    private val keepScreenOn = true
    private val filterSSIDs = setOf("SSID1", "SSID2")
    private val context: Context = ApplicationProvider.getApplicationContext()
    private val sharedPreferences: SharedPreferences =
        context.getSharedPreferences("${context.packageName}_preferences", Context.MODE_PRIVATE)
    private val scanSpeedKey = context.getString(R.string.scan_speed_key)
    private val keepScreenOnKey = context.getString(R.string.keep_screen_on_key)
    private val filterSSIDKey = context.getString(R.string.filter_ssid_key)
    private val coroutineScope = CoroutineScope(Dispatchers.Unconfined)
    private val dataStoreFile = File(Files.createTempDirectory("migration").toFile(), "settings.preferences_pb")
    private val dataStore =
        PreferenceDataStoreFactory.create(
            migrations = sharedPreferencesMigrations(context),
            scope = coroutineScope,
        ) { dataStoreFile }

    @Before
    fun setUp() {
        sharedPreferences
            .edit()
            .putString(scanSpeedKey, scanSpeed)
            .putBoolean(keepScreenOnKey, keepScreenOn)
            .putStringSet(filterSSIDKey, filterSSIDs)
            .commit()
    }

    @After
    fun tearDown() {
        sharedPreferences.edit().clear().commit()
    }

    @Test
    fun migratesSharedPreferencesValues() {
        // Act
        val fixture = Repository(context, dataStore, coroutineScope)
        // Assert
        assertThat(fixture.string(R.string.scan_speed_key, "1")).isEqualTo(scanSpeed)
        assertThat(fixture.boolean(R.string.keep_screen_on_key, false)).isEqualTo(keepScreenOn)
        assertThat(fixture.stringSet(R.string.filter_ssid_key, emptySet())).isEqualTo(filterSSIDs)
    }

    @Test
    fun migrationRemovesSharedPreferencesValues() {
        // Act
        Repository(context, dataStore, coroutineScope)
        // Assert
        assertThat(sharedPreferences.contains(scanSpeedKey)).isFalse
        assertThat(sharedPreferences.contains(keepScreenOnKey)).isFalse
        assertThat(sharedPreferences.contains(filterSSIDKey)).isFalse
    }
}
