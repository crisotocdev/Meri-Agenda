package com.cris.meriagenda.widgets

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.background
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.padding
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.cris.meriagenda.MainActivity
import com.cris.meriagenda.data.local.TaskDatabase
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskPriority
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.first

class TodayWidget : GlanceAppWidget() {

    override suspend fun provideGlance(
        context: Context,
        id: GlanceId
    ) {

        val database =
            TaskDatabase.getDatabase(
                context.applicationContext
            )

        val tasksFlow =
            database.taskDao().getAllTasks()

        val initialTasks =
            tasksFlow.first()

        provideContent {

            val tasks by tasksFlow.collectAsState(
                initial = initialTasks
            )

            val todayTasks = tasks
                .filter {
                    it.dueDate == LocalDate.now() &&
                            !it.isCompleted
                }
                .sortedBy {
                    it.dueTime ?: LocalTime.MAX
                }

            WidgetContent(todayTasks)
        }
    }

    @Composable
    private fun WidgetContent(
        tasks: List<Task>
    ) {

        val titleColor = ColorProvider(
            day = Color(0xFF654C91),
            night = Color(0xFF654C91)
        )

        val secondaryColor = ColorProvider(
            day = Color(0xFF625B71),
            night = Color(0xFF625B71)
        )

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(Color(0xFFF3EAFB))
                .padding(16.dp)
        ) {

            // ENCABEZADO: ABRIR MERI AGENDA

            Column(
                modifier = GlanceModifier
                    .fillMaxWidth()
                    .clickable(
                        actionStartActivity<MainActivity>()
                    )
            ) {

                Text(
                    text = "Meri Agenda",
                    style = TextStyle(
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                )

                Spacer(
                    modifier = GlanceModifier.height(4.dp)
                )

                Text(
                    text = "Hoy · ${tasks.size} pendientes",
                    style = TextStyle(
                        fontSize = 13.sp,
                        color = secondaryColor
                    )
                )
            }

            Spacer(
                modifier = GlanceModifier.height(8.dp)
            )

            // LISTA DE TAREAS

            if (tasks.isEmpty()) {

                Text(
                    text = "¡No tienes tareas pendientes! 🌷",
                    style = TextStyle(
                        fontSize = 14.sp,
                        color = titleColor
                    )
                )

            } else {

                tasks.take(3).forEach { task ->

                    WidgetTask(task)

                    Spacer(
                        modifier =
                            GlanceModifier.height(4.dp)
                    )
                }

                if (tasks.size > 3) {

                    Text(
                        text = "+ ${tasks.size - 3} tareas más",
                        modifier = GlanceModifier.clickable(
                            actionStartActivity<MainActivity>()
                        ),
                        style = TextStyle(
                            fontSize = 12.sp,
                            color = titleColor
                        )
                    )
                }
            }
        }
    }

    @Composable
    private fun WidgetTask(
        task: Task
    ) {

        val priorityColor = when (task.priority) {

            TaskPriority.NORMAL ->
                Color(0xFF625B71)

            TaskPriority.IMPORTANTE ->
                Color(0xFF8D4680)

            TaskPriority.URGENTE ->
                Color(0xFFB3261E)
        }

        val priorityColorProvider = ColorProvider(
            day = priorityColor,
            night = priorityColor
        )

        val timeColor = ColorProvider(
            day = Color(0xFF625B71),
            night = Color(0xFF625B71)
        )

        val priorityIcon = when (task.priority) {

            TaskPriority.NORMAL -> "●"

            TaskPriority.IMPORTANTE -> "★"

            TaskPriority.URGENTE -> "⚠"
        }

        val formatter =
            DateTimeFormatter.ofPattern("HH:mm")

        val timeText =
            task.dueTime?.format(formatter)
                ?: "Sin hora"

        Row(
            modifier = GlanceModifier.fillMaxWidth(),

            verticalAlignment = Alignment.CenterVertically
        ) {

            // CHECKBOX INTERACTIVO

            CheckBox(
                checked = task.isCompleted,

                onCheckedChange =
                    actionRunCallback<CompleteTaskAction>(
                        actionParametersOf(
                            CompleteTaskAction.TASK_ID to task.id
                        )
                    )
            )

            // INFORMACIÓN DE LA TAREA

            Column(
                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(
                        actionStartActivity<MainActivity>()
                    )
            ) {

                Text(
                    text = "$priorityIcon ${task.title}",
                    maxLines = 1,

                    style = TextStyle(
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Medium,
                        color = priorityColorProvider
                    )
                )

                Text(
                    text = timeText,

                    style = TextStyle(
                        fontSize = 11.sp,
                        color = timeColor
                    )
                )
            }
        }
    }
}