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
import androidx.glance.LocalSize
import androidx.glance.background
import androidx.glance.currentState
import androidx.glance.action.clickable
import androidx.glance.action.actionStartActivity
import androidx.glance.action.actionParametersOf
import androidx.glance.appwidget.GlanceAppWidget
import androidx.glance.appwidget.CheckBox
import androidx.glance.appwidget.SizeMode
import androidx.glance.appwidget.cornerRadius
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

    // PALETA DE COLORES

    private val backgroundColor =
        Color(0xFFF3EAFB)

    private val primaryColor =
        Color(0xFF654C91)

    private val secondaryColor =
        Color(0xFF625B71)

    private val selectedTabColor =
        Color(0xFFDCCCF2)

    private val unselectedTabColor =
        Color(0xFFEAE1F4)

    // TAMAÑOS DEL WIDGET

    private enum class WidgetLayout {
        COMPACT,
        MEDIUM,
        LARGE
    }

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

            // DETECTAR TAMAÑO DISPONIBLE

            val size = LocalSize.current

            val widgetLayout = when {

                size.height < 240.dp ->
                    WidgetLayout.COMPACT

                size.height >= 320.dp &&
                        size.width >= 300.dp ->
                    WidgetLayout.LARGE

                else ->
                    WidgetLayout.MEDIUM
            }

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
                quickAddIntent = quickAddIntent,
                widgetLayout = widgetLayout
            )
        }
    }

    // CONVERTIR COLORES PARA GLANCE

    private fun widgetColor(color: Color) =
        ColorProvider(
            day = color,
            night = color
        )

    // CONTENIDO PRINCIPAL

    @OptIn(ExperimentalGlanceApi::class)
    @Composable
    private fun WidgetContent(
        tasks: List<Task>,
        selectedTab: String,
        quickAddIntent: Intent,
        widgetLayout: WidgetLayout
    ) {

        val isCompact =
            widgetLayout == WidgetLayout.COMPACT

        val isLarge =
            widgetLayout == WidgetLayout.LARGE

        val contentPadding =
            when (widgetLayout) {

                WidgetLayout.COMPACT -> 8.dp

                WidgetLayout.MEDIUM -> 12.dp

                WidgetLayout.LARGE -> 16.dp
            }

        val sectionSpacing =
            if (isCompact) 4.dp else 8.dp

        Column(
            modifier = GlanceModifier
                .fillMaxSize()
                .background(backgroundColor)
                .cornerRadius(20.dp)
                .padding(contentPadding)
        ) {

            // ENCABEZADO

            WidgetHeader(
                quickAddIntent = quickAddIntent,
                isCompact = isCompact,
                isLarge = isLarge
            )

            Spacer(
                modifier =
                    GlanceModifier.height(sectionSpacing)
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

                    isCompact = isCompact,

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

                    isCompact = isCompact,

                    modifier =
                        GlanceModifier.defaultWeight()
                )
            }

            Spacer(
                modifier =
                    GlanceModifier.height(sectionSpacing)
            )

            // CONTADOR

            if (!isCompact) {

                val pendingText =
                    if (tasks.size == 1) {
                        "1 tarea pendiente"
                    } else {
                        "${tasks.size} tareas pendientes"
                    }

                Text(
                    text = pendingText,

                    style = TextStyle(
                        fontSize = 12.sp,
                        color =
                            widgetColor(secondaryColor)
                    )
                )

                Spacer(
                    modifier =
                        GlanceModifier.height(4.dp)
                )
            }

            // LISTADO DESPLAZABLE

            if (tasks.isEmpty()) {

                Column(
                    modifier = GlanceModifier
                        .defaultWeight()
                        .fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically,

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text =
                            if (isCompact) {
                                "Sin tareas pendientes"
                            } else {
                                "¡No tienes tareas pendientes! 🌷"
                            },

                        style = TextStyle(
                            fontSize =
                                if (isCompact) {
                                    12.sp
                                } else {
                                    14.sp
                                },

                            color =
                                widgetColor(primaryColor)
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
                                        ChangeWidgetTabAction.TAB_UPCOMING,

                            widgetLayout = widgetLayout
                        )
                    }
                }
            }

            // ACCESO INFERIOR A LA AGENDA

            if (!isCompact) {

                Spacer(
                    modifier =
                        GlanceModifier.height(4.dp)
                )

                Column(
                    modifier = GlanceModifier
                        .fillMaxWidth()
                        .background(unselectedTabColor)
                        .cornerRadius(8.dp)
                        .padding(vertical = 6.dp)
                        .clickable(
                            actionStartActivity<MainActivity>()
                        ),

                    horizontalAlignment =
                        Alignment.CenterHorizontally
                ) {

                    Text(
                        text = "Abrir agenda →",

                        style = TextStyle(
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,

                            color =
                                widgetColor(primaryColor)
                        )
                    )
                }
            }
        }
    }

    // ENCABEZADO Y CREACIÓN RÁPIDA

    @OptIn(ExperimentalGlanceApi::class)
    @Composable
    private fun WidgetHeader(
        quickAddIntent: Intent,
        isCompact: Boolean,
        isLarge: Boolean
    ) {

        Row(
            modifier = GlanceModifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically
        ) {

            Text(
                text = "Meri Agenda",

                maxLines = 1,

                modifier = GlanceModifier
                    .defaultWeight()
                    .clickable(
                        actionStartActivity<MainActivity>()
                    ),

                style = TextStyle(
                    fontSize =
                        when {

                            isCompact -> 16.sp

                            isLarge -> 22.sp

                            else -> 19.sp
                        },

                    fontWeight = FontWeight.Bold,

                    color =
                        widgetColor(primaryColor)
                )
            )

            Text(
                text =
                    if (isLarge) {
                        "+ Nueva"
                    } else {
                        "+"
                    },

                modifier = GlanceModifier
                    .background(selectedTabColor)
                    .cornerRadius(12.dp)
                    .padding(
                        horizontal =
                            if (isCompact) 10.dp else 12.dp,

                        vertical =
                            if (isCompact) 4.dp else 8.dp
                    )
                    .clickable(
                        startActivityWithIntent(
                            quickAddIntent
                        )
                    ),

                style = TextStyle(
                    fontSize =
                        if (isLarge) 14.sp else 20.sp,

                    fontWeight = FontWeight.Bold,

                    color =
                        widgetColor(primaryColor)
                )
            )
        }
    }

    // PESTAÑAS

    @Composable
    private fun WidgetTab(
        title: String,
        tab: String,
        selected: Boolean,
        isCompact: Boolean,
        modifier: GlanceModifier = GlanceModifier
    ) {

        val tabBackground =
            if (selected) {
                selectedTabColor
            } else {
                unselectedTabColor
            }

        Column(
            modifier = modifier
                .background(tabBackground)
                .cornerRadius(10.dp)
                .padding(
                    vertical =
                        if (isCompact) 5.dp else 8.dp
                )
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
                    fontSize =
                        if (isCompact) 12.sp else 13.sp,

                    fontWeight =
                        if (selected) {
                            FontWeight.Bold
                        } else {
                            FontWeight.Normal
                        },

                    color =
                        widgetColor(primaryColor)
                )
            )
        }
    }

    // COMPONENTE INDIVIDUAL DE TAREA

    @Composable
    private fun WidgetTask(
        task: Task,
        showDate: Boolean,
        widgetLayout: WidgetLayout
    ) {

        val isCompact =
            widgetLayout == WidgetLayout.COMPACT

        val isLarge =
            widgetLayout == WidgetLayout.LARGE

        val priorityColor =
            when (task.priority) {

                TaskPriority.NORMAL ->
                    secondaryColor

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

        val subtitle =
            if (isCompact) {

                dateTimeText

            } else {

                "$categoryText · $dateTimeText"
            }

        Row(
            modifier = GlanceModifier
                .fillMaxWidth()
                .padding(
                    vertical =
                        when {

                            isCompact -> 2.dp

                            isLarge -> 6.dp

                            else -> 4.dp
                        }
                ),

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

                    maxLines =
                        if (isLarge) 2 else 1,

                    style = TextStyle(
                        fontSize =
                            when {

                                isCompact -> 12.sp

                                isLarge -> 15.sp

                                else -> 14.sp
                            },

                        fontWeight = FontWeight.Medium,

                        color =
                            widgetColor(priorityColor)
                    )
                )

                Text(
                    text = subtitle,

                    maxLines = 1,

                    style = TextStyle(
                        fontSize =
                            if (isLarge) 12.sp else 11.sp,

                        color =
                            widgetColor(secondaryColor)
                    )
                )
            }
        }
    }
}