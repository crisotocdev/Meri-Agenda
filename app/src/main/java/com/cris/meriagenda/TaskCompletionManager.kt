package com.cris.meriagenda

import android.content.Context
import androidx.room.withTransaction
import com.cris.meriagenda.data.local.TaskDatabase
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskRecurrence
import com.cris.meriagenda.notifications.ReminderScheduler
import java.time.LocalDate

object TaskCompletionManager {

    suspend fun setCompleted(
        context: Context,
        taskId: Long,
        checked: Boolean
    ) {

        val database =
            TaskDatabase.getDatabase(
                context.applicationContext
            )

        val dao = database.taskDao()

        val result = database.withTransaction {

            val task = dao.getTaskById(taskId)
                ?: return@withTransaction null

            if (task.isCompleted == checked) {
                return@withTransaction null
            }

            val shouldRepeat =
                checked &&
                        task.recurrence != TaskRecurrence.NINGUNA &&
                        !task.nextOccurrenceGenerated

            val updatedTask = task.copy(
                isCompleted = checked,

                nextOccurrenceGenerated =
                    task.nextOccurrenceGenerated || shouldRepeat
            )

            dao.updateTask(updatedTask)

            var nextTask: Task? = null

            if (shouldRepeat) {

                val newTask = task.copy(
                    id = 0L,
                    dueDate = calculateNextDate(task),
                    isCompleted = false,
                    nextOccurrenceGenerated = false
                )

                val newId =
                    dao.insertTask(newTask)

                nextTask = newTask.copy(
                    id = newId
                )
            }

            Pair(updatedTask, nextTask)

        } ?: return

        val updatedTask = result.first
        val nextTask = result.second

        // Actualizar o cancelar alarma original

        ReminderScheduler.scheduleReminder(
            context.applicationContext,
            updatedTask
        )

        // Programar alarma de la nueva tarea

        nextTask?.let { task ->

            ReminderScheduler.scheduleReminder(
                context.applicationContext,
                task
            )
        }
    }

    private fun calculateNextDate(
        task: Task
    ): LocalDate {

        val today = LocalDate.now()

        var nextDate = advanceDate(
            task.dueDate,
            task.recurrence
        )

        // Evitar generar nuevas tareas atrasadas

        while (nextDate.isBefore(today)) {

            nextDate = advanceDate(
                nextDate,
                task.recurrence
            )
        }

        return nextDate
    }

    private fun advanceDate(
        date: LocalDate,
        recurrence: TaskRecurrence
    ): LocalDate {

        return when (recurrence) {

            TaskRecurrence.NINGUNA ->
                date

            TaskRecurrence.DIARIA ->
                date.plusDays(1)

            TaskRecurrence.SEMANAL ->
                date.plusWeeks(1)

            TaskRecurrence.MENSUAL ->
                date.plusMonths(1)
        }
    }
}