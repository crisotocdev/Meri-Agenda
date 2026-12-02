package com.cris.meriagenda.widgets

import android.content.Context
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.cris.meriagenda.TaskCompletionManager

class CompleteTaskAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        val taskId = parameters[TASK_ID]
            ?: return

        TaskCompletionManager.setCompleted(
            context = context.applicationContext,
            taskId = taskId,
            checked = true
        )

        TodayWidget().updateAll(
            context.applicationContext
        )
    }

    companion object {

        val TASK_ID =
            ActionParameters.Key<Long>("task_id")
    }
}