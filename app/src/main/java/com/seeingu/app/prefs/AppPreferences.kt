package com.seeingu.app.prefs

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.seeingu.app.data.model.AppMode
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "seeingu_prefs")

/**
 * Lightweight persisted settings: chosen mode, the parent PIN that locks the
 * child device, and whether setup finished (controls icon hiding).
 */
class AppPreferences(private val context: Context) {

    private val modeKey = stringPreferencesKey("mode")
    private val pinKey = stringPreferencesKey("parent_pin")
    private val setupDoneKey = booleanPreferencesKey("setup_done")

    val mode: Flow<AppMode> = context.dataStore.data.map {
        when (it[modeKey]) {
            "CHILD" -> AppMode.CHILD
            "PARENT" -> AppMode.PARENT
            else -> AppMode.UNSET
        }
    }

    val setupDone: Flow<Boolean> = context.dataStore.data.map { it[setupDoneKey] ?: false }

    suspend fun setMode(mode: AppMode) {
        context.dataStore.edit { it[modeKey] = mode.name }
    }

    suspend fun setParentPin(pin: String) {
        context.dataStore.edit { it[pinKey] = pin }
    }

    suspend fun verifyPin(input: String): Boolean {
        val stored = context.dataStore.data.first()[pinKey]
        return stored == input
    }

    suspend fun markSetupDone() {
        context.dataStore.edit { it[setupDoneKey] = true }
    }

    /** Wipe everything collected about the child and reset the app. */
    suspend fun wipeAll() {
        context.dataStore.edit { it.clear() }
    }
}
