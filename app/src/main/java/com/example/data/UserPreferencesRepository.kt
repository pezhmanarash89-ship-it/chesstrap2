package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.chessTrapDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "chesstrap_prefs"
)

class UserPreferencesRepository(private val context: Context) {
    private object Keys {
        val IS_PREMIUM_ACTIVATED = booleanPreferencesKey("is_premium_activated")
        val APP_LANGUAGE = stringPreferencesKey("app_language")
        val SEED_VERSION = intPreferencesKey("seed_version")
    }

    val isPremiumActivated: Flow<Boolean> =
        context.chessTrapDataStore.data.map { prefs ->
            prefs[Keys.IS_PREMIUM_ACTIVATED] ?: false
        }

    val appLanguage: Flow<AppLanguage> =
        context.chessTrapDataStore.data.map { prefs ->
            val code = prefs[Keys.APP_LANGUAGE] ?: AppLanguage.EN.code
            if (code == AppLanguage.FA.code) AppLanguage.FA else AppLanguage.EN
        }

    val seedVersion: Flow<Int> =
        context.chessTrapDataStore.data.map { prefs ->
            prefs[Keys.SEED_VERSION] ?: 0
        }

    suspend fun setPremiumActivated(activated: Boolean) {
        context.chessTrapDataStore.edit { prefs ->
            prefs[Keys.IS_PREMIUM_ACTIVATED] = activated
        }
    }

    suspend fun setAppLanguage(language: AppLanguage) {
        context.chessTrapDataStore.edit { prefs ->
            prefs[Keys.APP_LANGUAGE] = language.code
        }
    }

    suspend fun setSeedVersion(version: Int) {
        context.chessTrapDataStore.edit { prefs ->
            prefs[Keys.SEED_VERSION] = version
        }
    }
}
