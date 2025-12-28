package com.laith.lab5

import android.content.Context
import android.content.SharedPreferences

object Prefs {
    private const val NAME = "app_prefs_v1"
    private const val KEY_USERNAME = "username"
    private const val KEY_PHONE = "phone"
    private const val KEY_LANGUAGE = "language"
    private const val KEY_DARK_MODE = "dark_mode"
    private const val KEY_PROFILE_URI = "profile_uri"

    private fun prefs(ctx: Context): SharedPreferences =
        ctx.getSharedPreferences(NAME, Context.MODE_PRIVATE)

    fun saveUsername(ctx: Context, name: String) {
        prefs(ctx).edit().putString(KEY_USERNAME, name).apply()
    }

    fun getUsername(ctx: Context): String = prefs(ctx).getString(KEY_USERNAME, "") ?: ""

    fun savePhone(ctx: Context, phone: String) {
        prefs(ctx).edit().putString(KEY_PHONE, phone).apply()
    }

    fun getPhone(ctx: Context): String = prefs(ctx).getString(KEY_PHONE, "") ?: ""

    fun saveLanguage(ctx: Context, lang: String) {
        prefs(ctx).edit().putString(KEY_LANGUAGE, lang).apply()
    }

    fun getLanguage(ctx: Context): String = prefs(ctx).getString(KEY_LANGUAGE, "ru") ?: "ru"

    fun saveDarkMode(ctx: Context, dark: Boolean) {
        prefs(ctx).edit().putBoolean(KEY_DARK_MODE, dark).apply()
    }

    fun isDarkMode(ctx: Context): Boolean = prefs(ctx).getBoolean(KEY_DARK_MODE, false)

    fun saveProfileUri(ctx: Context, uriString: String) {
        prefs(ctx).edit().putString(KEY_PROFILE_URI, uriString).apply()
    }

    fun getProfileUri(ctx: Context): String? = prefs(ctx).getString(KEY_PROFILE_URI, null)

    fun clearAll(ctx: Context) {
        prefs(ctx).edit().clear().apply()
    }
}
