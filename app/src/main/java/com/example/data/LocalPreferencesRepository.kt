package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.model.AppLanguage
import com.example.model.DocumentAvailability
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "formsaathi_prefs")

@JsonClass(generateAdapter = true)
data class SavedFormProgress(
    val formId: String,
    val fieldValues: Map<String, String>,
    val docAvailability: Map<String, String>,
    val updatedAtMillis: Long
)

data class UserPreferencesState(
    val language: AppLanguage = AppLanguage.ENGLISH,
    val hasCompletedOnboarding: Boolean = false,
    val speechRate: Float = 1.0f,
    val authorityId: String = "tg_meeseva",
    val savedProgress: SavedFormProgress? = null
)

class LocalPreferencesRepository(private val context: Context) {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()
    private val progressAdapter = moshi.adapter(SavedFormProgress::class.java)

    private object Keys {
        val LANGUAGE = stringPreferencesKey("preferred_language")
        val ONBOARDING_DONE = booleanPreferencesKey("onboarding_done")
        val SPEECH_RATE = floatPreferencesKey("speech_rate")
        val AUTHORITY_ID = stringPreferencesKey("authority_id")
        val SAVED_PROGRESS = stringPreferencesKey("saved_form_progress")
        val LAST_UPDATED = longPreferencesKey("last_updated")
    }

    val preferencesFlow: Flow<UserPreferencesState> = context.dataStore.data.map { prefs ->
        val lang = AppLanguage.fromCode(prefs[Keys.LANGUAGE])
        val onboarding = prefs[Keys.ONBOARDING_DONE] ?: false
        val rate = prefs[Keys.SPEECH_RATE] ?: 1.0f
        val authority = prefs[Keys.AUTHORITY_ID] ?: "tg_meeseva"
        val progressJson = prefs[Keys.SAVED_PROGRESS]
        val progress = progressJson?.let {
            runCatching { progressAdapter.fromJson(it) }.getOrNull()
        }
        UserPreferencesState(
            language = lang,
            hasCompletedOnboarding = onboarding,
            speechRate = rate,
            authorityId = authority,
            savedProgress = progress
        )
    }

    suspend fun setLanguage(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
        }
    }

    suspend fun completeOnboarding(language: AppLanguage) {
        context.dataStore.edit { prefs ->
            prefs[Keys.LANGUAGE] = language.code
            prefs[Keys.ONBOARDING_DONE] = true
        }
    }

    suspend fun setSpeechRate(rate: Float) {
        context.dataStore.edit { prefs ->
            prefs[Keys.SPEECH_RATE] = rate
        }
    }

    suspend fun setAuthorityId(authorityId: String) {
        context.dataStore.edit { prefs ->
            prefs[Keys.AUTHORITY_ID] = authorityId
        }
    }

    suspend fun saveFormProgress(
        formId: String,
        fieldValues: Map<String, String>,
        docAvailability: Map<String, DocumentAvailability>
    ) {
        val payload = SavedFormProgress(
            formId = formId,
            fieldValues = fieldValues,
            docAvailability = docAvailability.mapValues { it.value.name },
            updatedAtMillis = System.currentTimeMillis()
        )
        val json = progressAdapter.toJson(payload)
        context.dataStore.edit { prefs ->
            prefs[Keys.SAVED_PROGRESS] = json
            prefs[Keys.LAST_UPDATED] = payload.updatedAtMillis
        }
    }

    suspend fun clearProgress() {
        context.dataStore.edit { prefs ->
            prefs.remove(Keys.SAVED_PROGRESS)
        }
    }
}
