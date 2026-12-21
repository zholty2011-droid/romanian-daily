package com.aistudio.romaniandaily.data.repository

import android.content.Context

/** Какие диалоги ученик уже прошёл, отвечая сам. */
object LiveDialogProgress {
    private fun prefs(context: Context) = context.getSharedPreferences("live_dialogs", Context.MODE_PRIVATE)

    fun done(context: Context): Set<String> = prefs(context).getStringSet("done", emptySet()).orEmpty().toSet()

    fun setDone(context: Context, ids: Set<String>) {
        prefs(context).edit().putStringSet("done", ids).apply()
    }

    fun markDone(context: Context, id: String) = setDone(context, done(context) + id)
}
