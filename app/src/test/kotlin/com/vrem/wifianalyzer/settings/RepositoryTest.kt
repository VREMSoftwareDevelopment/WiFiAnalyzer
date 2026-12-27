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
import android.os.Build
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.emptyPreferences
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.vrem.wifianalyzer.R
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import org.assertj.core.api.Assertions.assertThat
import org.assertj.core.api.Assertions.assertThatThrownBy
import org.junit.After
import org.junit.Test
import org.junit.runner.RunWith
import org.mockito.kotlin.doReturn
import org.mockito.kotlin.mock
import org.mockito.kotlin.times
import org.mockito.kotlin.verify
import org.mockito.kotlin.verifyNoMoreInteractions
import org.mockito.kotlin.whenever
import org.robolectric.annotation.Config
import java.io.File
import java.io.IOException
import java.nio.file.Files
import kotlin.time.Duration.Companion.milliseconds

private val DELAY_WRITE = 100.milliseconds

@RunWith(AndroidJUnit4::class)
@Config(sdk = [Build.VERSION_CODES.CINNAMON_BUN])
class RepositoryTest {
    private val keyIndex = R.string.app_full_name
    private val keyValue = "xyz"
    private val context: Context = mock()
    private val coroutineScope = CoroutineScope(Dispatchers.Unconfined)
    private val dataStoreFile = File(Files.createTempDirectory("repository").toFile(), "settings.preferences_pb")
    private val dataStore = PreferenceDataStoreFactory.create(scope = coroutineScope) { dataStoreFile }
    private val fixture = Repository(context, dataStore, coroutineScope)

    @After
    fun tearDown() {
        verifyNoMoreInteractions(context)
    }

    @Test
    fun changesSkipsTheInitialEmission() {
        // Arrange
        val actual = mutableListOf<Preferences>()
        // Act
        val job = collectChanges(actual)
        // Assert
        assertThat(actual).isEmpty()
        job.cancel()
    }

    @Test
    fun changesEmitsWhenValueIsSaved() {
        // Arrange
        val value = "1111"
        val actual = mutableListOf<Preferences>()
        doReturn(keyValue).whenever(context).getString(keyIndex)
        val job = collectChanges(actual)
        // Act
        fixture.save(keyIndex, value)
        // Assert
        assertThat(actual).hasSize(1)
        assertThat(actual.single()[stringPreferencesKey(keyValue)]).isEqualTo(value)
        verify(context).getString(keyIndex)
        job.cancel()
    }

    @Test
    fun changesSkipsSaveOfIgnoredKey() {
        // Arrange
        val actual = mutableListOf<Preferences>()
        doReturn(keyValue).whenever(context).getString(keyIndex)
        val job = coroutineScope.launch { fixture.changes(keyIndex).toList(actual) }
        // Act
        fixture.save(keyIndex, "1111")
        // Assert
        assertThat(actual).isEmpty()
        verify(context, times(3)).getString(keyIndex)
        job.cancel()
    }

    @Test
    fun changesEmitsWhenOtherThanIgnoredKeyIsSaved() {
        // Arrange
        val value = "1111"
        val ignoredKeyIndex = R.string.selected_menu_key
        val actual = mutableListOf<Preferences>()
        doReturn(keyValue).whenever(context).getString(keyIndex)
        doReturn("abc").whenever(context).getString(ignoredKeyIndex)
        val job = coroutineScope.launch { fixture.changes(ignoredKeyIndex).toList(actual) }
        fixture.save(ignoredKeyIndex, "2222")
        // Act
        fixture.save(keyIndex, value)
        // Assert
        assertThat(actual).hasSize(1)
        assertThat(actual.single()[stringPreferencesKey(keyValue)]).isEqualTo(value)
        verify(context).getString(keyIndex)
        verify(context, times(4)).getString(ignoredKeyIndex)
        job.cancel()
    }

    @Test
    fun saveString() {
        // Arrange
        val value = "1111"
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        fixture.save(keyIndex, value)
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo(value)
        assertThat(persisted()[stringPreferencesKey(keyValue)]).isEqualTo(value)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun saveInteger() {
        // Arrange
        val value = 1111
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        fixture.save(keyIndex, value)
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo(value.toString())
        assertThat(persisted()[stringPreferencesKey(keyValue)]).isEqualTo(value.toString())
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun saveBoolean() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        fixture.save(keyIndex, true)
        // Assert
        assertThat(fixture.boolean(keyIndex, false)).isTrue
        assertThat(persisted()[booleanPreferencesKey(keyValue)]).isTrue
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun saveStringSet() {
        // Arrange
        val values = setOf("123")
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        fixture.saveStringSet(keyIndex, values)
        // Assert
        assertThat(fixture.stringSet(keyIndex, setOf("567"))).isEqualTo(values)
        assertThat(persisted()[stringSetPreferencesKey(keyValue)]).isEqualTo(values)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun remove() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, "1111")
        // Act
        fixture.remove(keyIndex)
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo("2222")
        assertThat(persisted()[stringPreferencesKey(keyValue)]).isNull()
        verify(context, times(3)).getString(keyIndex)
    }

    @Test
    fun clear() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, "1111")
        // Act
        fixture.clear()
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo("2222")
        assertThat(persisted().asMap()).isEmpty()
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun clearWaitsForTheWrite() {
        // Arrange
        val delayedWriteDataStore = DelayedWriteDataStore()
        val fixture = Repository(context, delayedWriteDataStore, coroutineScope)
        // Act
        fixture.clear()
        // Assert
        assertThat(delayedWriteDataStore.written).isTrue
    }

    @Test
    fun string() {
        // Arrange
        val value = "1111"
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, value)
        // Act
        val actual = fixture.string(keyIndex, "2222")
        // Assert
        assertThat(actual).isEqualTo(value)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun stringWithoutStoredValue() {
        // Arrange
        val defaultValue = "2222"
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        val actual = fixture.string(keyIndex, defaultValue)
        // Assert
        assertThat(actual).isEqualTo(defaultValue)
        assertThat(persisted()[stringPreferencesKey(keyValue)]).isNull()
        verify(context).getString(keyIndex)
    }

    @Test
    fun stringWithWrongTypeStoredValue() {
        // Arrange
        val defaultValue = "2222"
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, true)
        // Act
        val actual = fixture.string(keyIndex, defaultValue)
        // Assert
        assertThat(actual).isEqualTo(defaultValue)
        assertThat(persisted()[stringPreferencesKey(keyValue)]).isEqualTo(defaultValue)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun stringAsInteger() {
        // Arrange
        val value = 1111
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, value.toString())
        // Act
        val actual = fixture.stringAsInteger(keyIndex, 2222)
        // Assert
        assertThat(actual).isEqualTo(value)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun stringAsIntegerWithNonNumericStoredValue() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, "dark")
        // Act
        val actual = fixture.stringAsInteger(keyIndex, 2222)
        // Assert
        assertThat(actual).isEqualTo(2222)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun boolean() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, true)
        // Act
        val actual = fixture.boolean(keyIndex, false)
        // Assert
        assertThat(actual).isTrue
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun booleanWithoutStoredValue() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        val actual = fixture.boolean(keyIndex, true)
        // Assert
        assertThat(actual).isTrue
        assertThat(persisted()[booleanPreferencesKey(keyValue)]).isNull()
        verify(context).getString(keyIndex)
    }

    @Test
    fun booleanWithWrongTypeStoredValue() {
        // Arrange
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, "1111")
        // Act
        val actual = fixture.boolean(keyIndex, true)
        // Assert
        assertThat(actual).isTrue
        assertThat(persisted()[booleanPreferencesKey(keyValue)]).isTrue
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun stringSet() {
        // Arrange
        val expected = setOf("123")
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.saveStringSet(keyIndex, expected)
        // Act
        val actual = fixture.stringSet(keyIndex, setOf("567"))
        // Assert
        assertThat(actual).isEqualTo(expected)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun stringSetWithoutStoredValue() {
        // Arrange
        val defaultValues = setOf("567")
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        val actual = fixture.stringSet(keyIndex, defaultValues)
        // Assert
        assertThat(actual).isEqualTo(defaultValues)
        assertThat(persisted()[stringSetPreferencesKey(keyValue)]).isNull()
        verify(context).getString(keyIndex)
    }

    @Test
    fun stringSetWithWrongTypeStoredValue() {
        // Arrange
        val defaultValues = setOf("567")
        doReturn(keyValue).whenever(context).getString(keyIndex)
        fixture.save(keyIndex, "1111")
        // Act
        val actual = fixture.stringSet(keyIndex, defaultValues)
        // Assert
        assertThat(actual).isEqualTo(defaultValues)
        assertThat(persisted()[stringSetPreferencesKey(keyValue)]).isEqualTo(defaultValues)
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun readsDefaultsWhenDataStoreIsUnreadable() {
        // Arrange
        val unreadableDataStore = ReadFailureDataStore(IOException("unreadable"))
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        val fixture = Repository(context, unreadableDataStore, coroutineScope)
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo("2222")
        assertThat(fixture.boolean(keyIndex, true)).isTrue
        verify(context, times(2)).getString(keyIndex)
    }

    @Test
    fun changesEmitsNothingWhenDataStoreIsUnreadable() {
        // Arrange
        val actual = mutableListOf<Preferences>()
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val fixture = Repository(context, ReadFailureDataStore(IOException("unreadable")), scope)
        // Act
        scope.launch { fixture.changes().toList(actual) }
        // Assert
        assertThat(actual).isEmpty()
        assertThat(scope.isActive).isTrue
    }

    @Test
    fun constructionFailsWhenDataStoreThrowsNonIOException() {
        // Arrange
        val unreadableDataStore = ReadFailureDataStore(IllegalStateException("unexpected"))
        // Act & Assert
        assertThatThrownBy { Repository(context, unreadableDataStore, coroutineScope) }
            .isInstanceOf(IllegalStateException::class.java)
            .hasMessage("unexpected")
    }

    @Test
    fun saveKeepsValueInMemoryWhenDataStoreWriteFails() {
        // Arrange
        val value = "1111"
        val scope = CoroutineScope(Dispatchers.Unconfined)
        val fixture = Repository(context, WriteFailureDataStore(IOException("unwritable")), scope)
        doReturn(keyValue).whenever(context).getString(keyIndex)
        // Act
        fixture.save(keyIndex, value)
        // Assert
        assertThat(fixture.string(keyIndex, "2222")).isEqualTo(value)
        assertThat(scope.isActive).isTrue
        verify(context, times(2)).getString(keyIndex)
    }

    private fun collectChanges(changes: MutableList<Preferences>): Job =
        coroutineScope.launch { fixture.changes().toList(changes) }

    private fun persisted(): Preferences = runBlocking { dataStore.data.first() }
}

private class ReadFailureDataStore(
    private val failure: Throwable,
) : DataStore<Preferences> {
    override val data: Flow<Preferences> = flow { throw failure }

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences = emptyPreferences()
}

private class WriteFailureDataStore(
    private val failure: IOException,
) : DataStore<Preferences> {
    override val data: Flow<Preferences> = flowOf(emptyPreferences())

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences = throw failure
}

private class DelayedWriteDataStore : DataStore<Preferences> {
    var written = false

    override val data: Flow<Preferences> = flowOf(emptyPreferences())

    override suspend fun updateData(transform: suspend (Preferences) -> Preferences): Preferences {
        delay(DELAY_WRITE)
        written = true
        return emptyPreferences()
    }
}
