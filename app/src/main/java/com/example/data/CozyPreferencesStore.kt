package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.cozyPrefsDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "cozy_stock_prefs"
)

class CozyPreferencesStore(context: Context) {
    private val dataStore = context.applicationContext.cozyPrefsDataStore

    private object Keys {
        val SOUND_ENABLED = booleanPreferencesKey("sound_enabled")
        val DEFAULT_SCANNED_BY = stringPreferencesKey("default_scanned_by")
        val REPORT_TITLE = stringPreferencesKey("report_title")
        val SAVED_SIG_NAME = stringPreferencesKey("saved_signature_name")
        val SAVED_SIG_STROKES = stringPreferencesKey("saved_signature_strokes")
    }

    val preferencesFlow: Flow<UserPreferences> = dataStore.data.map { prefs ->
        UserPreferences(
            soundEnabled = prefs[Keys.SOUND_ENABLED] ?: true,
            defaultScannedBy = prefs[Keys.DEFAULT_SCANNED_BY] ?: "Alex Rivera",
            reportTitle = prefs[Keys.REPORT_TITLE] ?: "Cozy Stock Count",
            savedSignatureName = prefs[Keys.SAVED_SIG_NAME] ?: "",
            savedSignatureStrokes = prefs[Keys.SAVED_SIG_STROKES] ?: "",
        )
    }

    suspend fun updatePreferences(
        soundEnabled: Boolean,
        defaultScannedBy: String,
        reportTitle: String,
    ) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = soundEnabled
            prefs[Keys.DEFAULT_SCANNED_BY] = defaultScannedBy.trim().take(80)
            prefs[Keys.REPORT_TITLE] = reportTitle.trim().ifEmpty { "Cozy Stock Count" }.take(120)
        }
    }

    suspend fun setSoundEnabled(enabled: Boolean) {
        dataStore.edit { prefs ->
            prefs[Keys.SOUND_ENABLED] = enabled
        }
    }

    suspend fun savePersonnelAndSignature(
        scannedBy: String,
        signatureName: String,
        signatureStrokes: String,
    ) {
        dataStore.edit { prefs ->
            if (scannedBy.trim().isNotEmpty()) {
                prefs[Keys.DEFAULT_SCANNED_BY] = scannedBy.trim().take(80)
            }
            prefs[Keys.SAVED_SIG_NAME] = signatureName.trim().take(80)
            prefs[Keys.SAVED_SIG_STROKES] = signatureStrokes
        }
    }
}
