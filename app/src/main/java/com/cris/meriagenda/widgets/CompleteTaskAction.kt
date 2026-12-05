package com.cris.meriagenda.widgets

import android.content.Context
import android.util.Log
import androidx.glance.GlanceId
import androidx.glance.action.ActionParameters
import androidx.glance.appwidget.action.ActionCallback
import androidx.glance.appwidget.updateAll
import com.cris.meriagenda.TaskCompletionManager
import kotlinx.coroutines.CancellationException

class CompleteTaskAction : ActionCallback {

    override suspend fun onAction(
        context: Context,
        glanceId: GlanceId,
        parameters: ActionParameters
    ) {

        Log.d(
            "MeriWidget",
            "Pulsacion del checkbox recibida"
        )

        val taskId = parameters[TASK_ID]

        if (taskId == null) {

            Log.e(
                "MeriWidget",
                "No se recibio el ID de la tarea"
            )

            return
        }

        try {

            Log.d(
                "MeriWidget",
                "Completando tarea ID: $taskId"
            )

            TaskCompletionManager.setCompleted(
                context = context.applicationContext,
                taskId = taskId,
                checked = true
            )

            Log.d(
                "MeriWidget",
                "Proceso de finalizacion ejecutado"
            )

            TodayWidget().updateAll(
                context.applicationContext
            )

            Log.d(
                "MeriWidget",
                "Widget actualizado"
            )

        } catch (e: CancellationException) {

            throw e

        } catch (e: Exception) {

            Log.e(
                "MeriWidget",
                "Error al completar tarea",
                e
            )
        }
    }

    companion object {

        val TASK_ID =
            ActionParameters.Key<Long>("task_id")
    }
}