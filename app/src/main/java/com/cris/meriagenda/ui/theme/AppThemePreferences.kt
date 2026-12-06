package com.cris.meriagenda.ui.theme

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

data class AppThemeSettings(
    val theme: AppTheme = AppTheme.LAVENDER,
    val appearance: AppAppearance = AppAppearance.SYSTEM
)

object AppThemePreferences {

    private const val PREFS_NAME = "meri_app_preferences"

    private const val KEY_THEME = "app_theme"

    private const val KEY_APPEARANCE = "app_appearance"

    private fun preferences(
        context: Context
    ): SharedPreferences {

        return context.applicationContext.getSharedPreferences(
            PREFS_NAME,
            Context.MODE_PRIVATE
        )
    }

    /*
     * LEER CONFIGURACIÓN GUARDADA
     */

    fun read(context: Context): AppThemeSettings {

        val prefs = preferences(context)

        val themeName = prefs.getString(
            KEY_THEME,
            AppTheme.LAVENDER.name
        )

        val appearanceName = prefs.getString(
            KEY_APPEARANCE,
            AppAppearance.SYSTEM.name
        )

        val theme = AppTheme.entries.firstOrNull {
            it.name == themeName
        } ?: AppTheme.LAVENDER

        val appearance = AppAppearance.entries.firstOrNull {
            it.name == appearanceName
        } ?: AppAppearance.SYSTEM

        return AppThemeSettings(
            theme = theme,
            appearance = appearance
        )
    }

    /*
     * GUARDAR PALETA
     */

    fun setTheme(
        context: Context,
        theme: AppTheme
    ) {

        preferences(context)
            .edit()
            .putString(KEY_THEME, theme.name)
            .apply()
    }

    /*
     * GUARDAR MODO DE APARIENCIA
     */

    fun setAppearance(
        context: Context,
        appearance: AppAppearance
    ) {

        preferences(context)
            .edit()
            .putString(KEY_APPEARANCE, appearance.name)
            .apply()
    }

    /*
     * RESTAURAR APARIENCIA ORIGINAL
     */

    fun reset(context: Context) {

        preferences(context)
            .edit()
            .putString(KEY_THEME, AppTheme.LAVENDER.name)
            .putString(KEY_APPEARANCE, AppAppearance.SYSTEM.name)
            .apply()
    }

    /*
     * OBSERVAR CAMBIOS EN TIEMPO REAL
     */

    fun observe(
        context: Context
    ): Flow<AppThemeSettings> = callbackFlow {

        val prefs = preferences(context)

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener { _, key ->

                if (
                    key == KEY_THEME ||
                    key == KEY_APPEARANCE ||
                    key == null
                ) {
                    trySend(read(context))
                }
            }

        prefs.registerOnSharedPreferenceChangeListener(listener)

        trySend(read(context))

        awaitClose {

            prefs.unregisterOnSharedPreferenceChangeListener(
                listener
            )
        }

    }.distinctUntilChanged()
}