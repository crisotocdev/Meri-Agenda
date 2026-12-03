package com.cris.meriagenda.widgets

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged

object WidgetThemePreferences {

    private const val PREFS_NAME =
        "meri_widget_preferences"

    private const val THEME_KEY =
        "widget_theme"

    private fun preferences(
        context: Context
    ): SharedPreferences {

        return context.applicationContext
            .getSharedPreferences(
                PREFS_NAME,
                Context.MODE_PRIVATE
            )
    }

    fun getTheme(context: Context): WidgetTheme {

        val savedTheme = preferences(context)
            .getString(
                THEME_KEY,
                WidgetTheme.LAVENDER.name
            )

        return WidgetTheme.entries.firstOrNull {
            it.name == savedTheme
        } ?: WidgetTheme.LAVENDER
    }

    fun setTheme(
        context: Context,
        theme: WidgetTheme
    ) {

        preferences(context)
            .edit()
            .putString(
                THEME_KEY,
                theme.name
            )
            .apply()
    }

    fun observeTheme(
        context: Context
    ): Flow<WidgetTheme> = callbackFlow {

        val prefs = preferences(context)

        val listener =
            SharedPreferences.OnSharedPreferenceChangeListener {
                    _, key ->

                if (key == THEME_KEY) {

                    trySend(getTheme(context))
                }
            }

        prefs.registerOnSharedPreferenceChangeListener(
            listener
        )

        trySend(getTheme(context))

        awaitClose {

            prefs.unregisterOnSharedPreferenceChangeListener(
                listener
            )
        }

    }.distinctUntilChanged()
}