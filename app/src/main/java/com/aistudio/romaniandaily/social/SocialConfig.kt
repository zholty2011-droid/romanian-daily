package com.aistudio.romaniandaily.social

import android.content.Context
import com.google.firebase.FirebaseApp

/** Настроен ли Firebase в этой сборке: без google-services.json обращаться к нему нельзя. */
object SocialConfig {
    /** Ищется по имени: ресурс создаёт плагин Google, и только если в проекте включён вход через Google. */
    fun webClientId(context: Context): String {
        val id = context.resources.getIdentifier("default_web_client_id", "string", context.packageName)
        return if (id == 0) "" else context.getString(id)
    }

    fun isAvailable(context: Context): Boolean =
        FirebaseApp.getApps(context).isNotEmpty() && webClientId(context).isNotBlank()
}
