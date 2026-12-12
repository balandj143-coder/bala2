package com.example.localization

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "rj_coaching_prefs")

enum class AppLang(val code: String, val label: String) {
    HI("hi", "हिंदी"),
    EN("en", "English");

    companion object {
        fun fromCode(code: String?): AppLang =
            entries.firstOrNull { it.code.equals(code, ignoreCase = true) } ?: HI
    }
}

class LanguagePreferences(private val context: Context) {
    private val langKey = stringPreferencesKey("app_language")

    // Primary language defaults to Hindi as requested
    val languageFlow: Flow<AppLang> = context.dataStore.data.map { prefs ->
        AppLang.fromCode(prefs[langKey])
    }

    suspend fun setLanguage(lang: AppLang) {
        context.dataStore.edit { prefs ->
            prefs[langKey] = lang.code
        }
    }
}
