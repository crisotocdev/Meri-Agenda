package com.cris.meriagenda.notifications

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log
import com.cris.meriagenda.data.local.TaskDatabase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

class BootReceiver : BroadcastReceiver() {

    override fun onReceive(
        context: Context,
        intent: Intent
    ) {

        if (intent.action != Intent.ACTION_BOOT_COMPLETED) {
            return
        }

        Log.d("MeriBoot", "Reinicio detectado")

        val pendingResult = goAsync()

        CoroutineScope(Dispatchers.IO).launch {

            try {

                val database =
                    TaskDatabase.getDatabase(
                        context.applicationContext
                    )

                val tasks =
                    database.taskDao()
                        .getAllTasks()
                        .first()

                Log.d(
                    "MeriBoot",
                    "Tareas recuperadas: ${tasks.size}"
                )

                tasks.forEach { task ->

                    Log.d(
                        "MeriBoot",
                        "Tarea ID: ${task.id} | " +
                                "Fecha: ${task.dueDate} | " +
                                "Hora: ${task.dueTime} | " +
                                "Completada: ${task.isCompleted}"
                    )

                    ReminderScheduler.scheduleReminder(
                        context.applicationContext,
                        task
                    )
                }

                Log.d(
                    "MeriBoot",
                    "Proceso de restauracion finalizado"
                )

            } catch (e: Exception) {

                Log.e(
                    "MeriBoot",
                    "Error restaurando alarmas",
                    e
                )

            } finally {

                pendingResult.finish()
            }
        }
    }
}