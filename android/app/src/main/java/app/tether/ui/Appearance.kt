package app.tether.ui

import android.app.UiModeManager
import android.content.Context
import android.content.res.Configuration
import android.os.Build

/**
 * Settings › Appearance: follow the phone, or always dark, or always light. The light palette is in values/colors.xml,
 * the dark one in values-night. Android 12 and later keep the choice per app (UiModeManager), which every screen and
 * the call screen follow; older Android gets it through [wrap] in each of the app's screens.
 */
object Appearance {
    const val AUTO = 0
    const val DARK = 1
    const val LIGHT = 2
    private const val PREF = "ui_theme"

    fun get(ctx: Context) = ctx.getSharedPreferences("app", Context.MODE_PRIVATE).getInt(PREF, AUTO)

    fun set(ctx: Context, mode: Int) {
        ctx.getSharedPreferences("app", Context.MODE_PRIVATE).edit().putInt(PREF, mode).apply()
        apply(ctx)
    }

    /** Hands the choice to Android (12 and later), which recreates the open screens in the new palette. */
    fun apply(ctx: Context) {
        if (Build.VERSION.SDK_INT < 31) return
        runCatching {
            ctx.getSystemService(UiModeManager::class.java).setApplicationNightMode(when (get(ctx)) {
                DARK -> UiModeManager.MODE_NIGHT_YES
                LIGHT -> UiModeManager.MODE_NIGHT_NO
                else -> UiModeManager.MODE_NIGHT_AUTO
            })
        }
    }

    /** Before Android 12: a context whose night mode is the chosen one, for a screen's attachBaseContext. */
    fun wrap(base: Context): Context {
        if (Build.VERSION.SDK_INT >= 31) return base
        val night = when (get(base)) { DARK -> Configuration.UI_MODE_NIGHT_YES; LIGHT -> Configuration.UI_MODE_NIGHT_NO; else -> return base }
        val config = Configuration(base.resources.configuration)
        config.uiMode = (config.uiMode and Configuration.UI_MODE_NIGHT_MASK.inv()) or night
        return base.createConfigurationContext(config)
    }

    fun isNight(ctx: Context) =
        (ctx.resources.configuration.uiMode and Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES
}
