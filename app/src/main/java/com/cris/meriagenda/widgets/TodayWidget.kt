package com.cris.meriagenda.widgets

import android.content.Context
import android.content.Intent
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.glance.ExperimentalGlanceApi
import androidx.glance.GlanceId
import androidx.glance.GlanceModifier
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.provideContent
import androidx.glance.appwidget.action.actionRunCallback
import androidx.glance.appwidget.action.actionStartActivity as startActivityWithIntent
import androidx.glance.appwidget.lazy.LazyColumn
import androidx.glance.appwidget.lazy.items
import androidx.glance.color.ColorProvider
import androidx.glance.layout.Alignment
import androidx.glance.layout.Column
import androidx.glance.layout.Row
import androidx.glance.layout.Spacer
import androidx.glance.layout.fillMaxSize
import androidx.glance.layout.fillMaxWidth
import androidx.glance.layout.height
import androidx.glance.layout.width
import androidx.glance.layout.padding
import androidx.glance.state.PreferencesGlanceStateDefinition
import androidx.glance.text.FontWeight
import androidx.glance.text.Text
import androidx.glance.text.TextStyle
import com.cris.meriagenda.MainActivity
import com.cris.meriagenda.data.local.TaskDatabase
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskCategory
import com.cris.meriagenda.data.model.TaskPriority
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import kotlinx.coroutines.flow.first

class TodayWidget : GlanceAppWidget() {

    override val stateDefinition =
        PreferencesGlanceStateDefinition

    override val sizeMode =
        SizeMode.Exact

    @OptIn(ExperimentalGlanceApi::class)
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

        val quickAddIntent =
            Intent(
                context,
                MainActivity::class.java
            ).apply {

                action =
                    MainActivity.ACTION_QUICK_ADD

                flags =
                    Intent.FLAG_ACTIVITY_NEW_TASK or
                            Intent.FLAG_ACTIVITY_CLEAR_TOP or
                            Intent.FLAG_ACTIVITY_SINGLE_TOP
            }

        provideContent {

            val tasks by tasksFlow.collectAsState(
                initial = initialTasks
            )

            val selectedTab =
                currentState(
                    ChangeWidgetTabAction.SELECTED_TAB
                ) ?: ChangeWidgetTabAction.TAB_TODAY

            val today = LocalDate.now()

            val filteredTasks = tasks
                .filter { task ->

                    !task.isCompleted &&
                            if (
                                selectedTab ==
                                ChangeWidgetTabAction.TAB_TODAY
                            ) {

                                task.dueDate == today

                            } else {

                                task.dueDate.isAfter(today)
                            }
                }
                .sortedWith(
                    compareBy<Task> {
                        it.dueDate
                    }.thenBy {
                        it.dueTime ?: LocalTime.MAX
                    }
                )

            WidgetContent(
                tasks = filteredTasks,
                selectedTab = selectedTab,
                quickAddIntent = quickAddIntent
            )
        }
    }

    @OptIn(ExperimentalGlanceApi::class)
    @Composable
    private fun WidgetContent(
        tasks: List<Task>,
        selectedTab: String,
        quickAddIntent: Intent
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
                .padding(12.dp)
        ) {

            // ENCABEZADO Y BOTÓN DE NUEVA TAREA

            Row(
                modifier = GlanceModifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically
            ) {

                Text(
                    text = "Meri Agenda",

                    modifier = GlanceModifier
                        .defaultWeight()
                        .clickable(
                            actionStartActivity<MainActivity>()
                        ),

                    style = TextStyle(
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                )

                Text(
                    text = "+",

                    modifier = GlanceModifier
                        .background(Color(0xFFDCCCF2))
                        .padding(
                            horizontal = 14.dp,
                            vertical = 8.dp
                        )
                        .clickable(
                            startActivityWithIntent(
                                quickAddIntent
                            )
                        ),

                    style = TextStyle(
                        fontSize = 22.sp,
                        fontWeight = FontWeight.Bold,
                        color = titleColor
                    )
                )
            }

            Spacer(
                modifier = GlanceModifier.height(8.dp)
            )

            // PESTAÑAS

            Row(
                modifier = GlanceModifier.fillMaxWidth()
            ) {

                WidgetTab(
                    title = "Hoy",

                    tab =
                        ChangeWidgetTabAction.TAB_TODAY,

                    selected =
                        selectedTab ==
                                ChangeWidgetTabAction.TAB_TODAY,

                    modifier =
                        GlanceModifier.defaultWeight()
                )

                Spacer(
                    modifier =
                        GlanceModifier.width(6.dp)
                )

                WidgetTab(
                    title = "Próximas",

                    tab =
                        ChangeWidgetTabAction.TAB_UPCOMING,

                    selected =
                        selectedTab ==
                                ChangeWidgetTabAction.TAB_UPCOMING,

                    modifier =
                        GlanceModifier.defaultWeight()
                )
            }

            Spacer(
                modifier = GlanceModifier.height(8.dp)
            )

            // CONTADOR DE TAREAS

            Text(
                text = "${tasks.size} pendientes",

                style = TextStyle(
                    fontSize = 12.sp,
                    color = secondaryColor
                )
            )

            Spacer(
                modifier = GlanceModifier.height(6.dp)
            )

            // LISTA DESPLAZABLE

            if (tasks.isEmpty()) {

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically
                ) {

                    Text(
                        text =
                            "¡No tienes tareas pendientes! 🌷",

                        style = TextStyle(
                            fontSize = 14.sp,
                            color = titleColor
                        )
                    )
                }

            } else {

                LazyColumn(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxWidth()
                ) {

                    items(
                        items = tasks,
                        itemId = { task -> task.id }
                    ) { task ->

                        WidgetTask(
                            task = task,

                            showDate =
                                selectedTab ==
                                        ChangeWidgetTabAction.TAB_UPCOMING
                        )
                    }
                }
            }

            Spacer(
                modifier = GlanceModifier.height(6.dp)
            )

            // ABRIR AGENDA COMPLETA

            Text(
                text = "Abrir agenda →",

                modifier = GlanceModifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp)
                    .clickable(
                        actionStartActivity<MainActivity>()
                    ),

                style = TextStyle(
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Medium,
                    color = titleColor
                )
            )
        }
    }

    // COMPONENTE DE PESTAÑAS

    @Composable
    private fun WidgetTab(
        title: String,
        tab: String,
        selected: Boolean,
        modifier: GlanceModifier = GlanceModifier
    ) {

        val backgroundColor =
            if (selected) {

                Color(0xFFDCCCF2)

            } else {

                Color(0xFFEAE1F4)
            }

        Column(
            modifier = modifier
                .background(backgroundColor)
                .padding(vertical = 8.dp)
                .clickable(
                    actionRunCallback<ChangeWidgetTabAction>(
                        actionParametersOf(
                            ChangeWidgetTabAction.TAB_PARAMETER to tab
                        )
                    )
                ),

            horizontalAlignment =
                Alignment.CenterHorizontally
        ) {

            Text(
                text = title,

                style = TextStyle(
                    fontSize = 13.sp,

                    fontWeight =
                        if (selected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },

                    color = ColorProvider(
                        day = Color(0xFF654C91),
                        night = Color(0xFF654C91)
                    )
                )
            )
        }
    }

    // COMPONENTE DE CADA TAREA

    @Composable
    private fun WidgetTask(
        task: Task,
        showDate: Boolean
    ) {

        val priorityColor =
            when (task.priority) {

                TaskPriority.NORMAL ->
                    Color(0xFF625B71)

                TaskPriority.IMPORTANTE ->
                    Color(0xFF8D4680)

                TaskPriority.URGENTE ->
                    Color(0xFFB3261E)
            }

        val priorityIcon =
            when (task.priority) {

                TaskPriority.NORMAL -> "●"

                TaskPriority.IMPORTANTE -> "★"

                TaskPriority.URGENTE -> "⚠"
            }

        val categoryText =
            when (task.category) {

                TaskCategory.COLEGIO ->
                    "Colegio"

                TaskCategory.UNIVERSIDAD ->
                    "Universidad"
            }

        val timeFormatter =
            DateTimeFormatter.ofPattern("HH:mm")

        val dateFormatter =
            DateTimeFormatter.ofPattern("dd/MM")

        val timeText =
            task.dueTime?.format(timeFormatter)
                ?: "Sin hora"

        val dateTimeText =
            if (showDate) {

                "${task.dueDate.format(dateFormatter)} · $timeText"

            } else {

                timeText
            }

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(vertical = 4.dp),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            // COMPLETAR TAREA

            CheckBox(
                checked = task.isCompleted,

                onCheckedChange =
                    actionRunCallback<CompleteTaskAction>(
                        actionParametersOf(
                            CompleteTaskAction.TASK_ID to task.id
                        )
                    )
            )

            // INFORMACIÓN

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

                        color = ColorProvider(
                            day = priorityColor,
                            night = priorityColor
                        )
                    )
                )

                Text(
                    text = "$categoryText · $dateTimeText",

                    maxLines = 1,

                    style = TextStyle(
                        fontSize = 11.sp,

                        color = ColorProvider(
                            day = Color(0xFF625B71),
                            night = Color(0xFF625B71)
                        )
                    )
                )
            }
        }
    }
}