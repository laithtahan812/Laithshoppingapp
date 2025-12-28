package com.laith.lab5

import android.annotation.TargetApi
import android.content.Context
import android.content.res.Configuration
import android.os.Build
import java.util.Locale

object LocaleHelper {

    fun setLocale(ctx: Context, language: String): Context {
        val locale = Locale(language)
        Locale.setDefault(locale)

        val res = ctx.resources
        val config = Configuration(res.configuration)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.N) {
            config.setLocale(locale)
            return ctx.createConfigurationContext(config)
        } else {
            config.locale = locale
            @Suppress("DEPRECATION")
            res.updateConfiguration(config, res.displayMetrics)
            return ctx
        }
    }
}
