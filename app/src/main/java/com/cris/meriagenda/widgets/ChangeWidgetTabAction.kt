package com.cris.meriagenda.widgets

import android.content.Context
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.state.updateAppWidgetState

class ChangeWidgetTabAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val selectedTab =
            parameters[TAB_PARAMETER] ?: return

        if (
            selectedTab != TAB_TODAY &&
            selectedTab != TAB_UPCOMING
        ) {
            return
        }

        updateAppWidgetState(
            context,
            glanceId
        ) { preferences ->

            preferences[SELECTED_TAB] =
                selectedTab
        }

        TodayWidget().update(
            context,
            glanceId
        )
    }

    companion object {

        const val TAB_TODAY = "today"

        const val TAB_UPCOMING = "upcoming"

        val SELECTED_TAB =
            stringPreferencesKey(
                "selected_widget_tab"
            )

        val TAB_PARAMETER =
            ActionParameters.Key<String>(
                "widget_tab"
            )
    }
}