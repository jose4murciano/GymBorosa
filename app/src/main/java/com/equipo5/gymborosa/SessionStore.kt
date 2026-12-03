package com.equipo5.gymborosa

import android.content.Context

object SessionStore {
    private const val PREFS = "borosa_session"
    private const val KEY_MEMBER = "member_name"

    // Equivale a sessionStorage: solo vive mientras el proceso está activo
    private var temporaryMember: String? = null

    fun save(context: Context, memberName: String, remember: Boolean) {
        clear(context)
        if (remember) {
            context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
                .edit().putString(KEY_MEMBER, memberName).apply()
        } else {
            temporaryMember = memberName
        }
    }

    fun current(context: Context): String? =
        temporaryMember ?: context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            .getString(KEY_MEMBER, null)

    fun clear(context: Context) {
        temporaryMember = null
        context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit().clear().apply()
    }
}