package ru.alopetsiyacraft.mobile.data

import android.content.Context
import android.content.SharedPreferences

/**
 * Локальные настройки: адрес сервера и cookie-сессия NextAuth.
 * SharedPreferences, а не DataStore: к виджету нужен синхронный доступ.
 */
object Prefs {
    private const val FILE = "alopetsiya"
    private const val KEY_SERVER = "server_url"
    private const val KEY_COOKIES = "cookies"

    fun sp(context: Context): SharedPreferences =
        context.getSharedPreferences(FILE, Context.MODE_PRIVATE)

    fun serverUrl(context: Context): String? =
        sp(context).getString(KEY_SERVER, null)?.takeIf { it.isNotBlank() }

    fun setServerUrl(context: Context, url: String) {
        val clean = url.trim().trimEnd('/')
        sp(context).edit().putString(KEY_SERVER, clean).apply()
    }

    fun cookies(context: Context): String? =
        sp(context).getString(KEY_COOKIES, null)?.takeIf { it.isNotBlank() }

    fun setCookies(context: Context, value: String?) {
        sp(context).edit().putString(KEY_COOKIES, value).apply()
    }
}
