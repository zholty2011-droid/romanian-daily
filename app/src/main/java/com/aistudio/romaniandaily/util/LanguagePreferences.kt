package com.aistudio.romaniandaily.util

import android.content.Context
import com.aistudio.romaniandaily.data.model.AppLanguage

object LanguagePreferences {
    private const val PREFS_NAME = "romanian_language_prefs"
    private const val KEY_ACTIVE_LANGUAGE = "active_language_code"

    fun getLanguage(context: Context): AppLanguage {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        val code = prefs.getString(KEY_ACTIVE_LANGUAGE, AppLanguage.ROMANIAN.code) ?: AppLanguage.ROMANIAN.code
        return AppLanguage.fromCode(code)
    }

    fun setLanguage(context: Context, language: AppLanguage) {
        val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
        prefs.edit()
            .putString(KEY_ACTIVE_LANGUAGE, language.code)
            .apply()
    }
}
