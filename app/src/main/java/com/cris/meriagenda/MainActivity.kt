package com.cris.meriagenda

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.core.splashscreen.SplashScreen.Companion.installSplashScreen
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.glance.appwidget.updateAll
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.cris.meriagenda.data.local.TaskDatabase
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.notifications.NotificationHelper
import com.cris.meriagenda.notifications.ReminderScheduler
import com.cris.meriagenda.ui.components.MeriBottomBar
import com.cris.meriagenda.ui.screens.AddTaskScreen
import com.cris.meriagenda.ui.screens.CalendarScreen
import com.cris.meriagenda.ui.screens.EditTaskScreen
import com.cris.meriagenda.ui.screens.SettingsScreen
import com.cris.meriagenda.ui.screens.TasksScreen
import com.cris.meriagenda.ui.screens.TodayScreen
import com.cris.meriagenda.ui.theme.AppThemePreferences
import com.cris.meriagenda.ui.theme.MeriAgendaTheme
import com.cris.meriagenda.widgets.TodayWidget
import java.time.LocalDate
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    companion object {

        const val ACTION_QUICK_ADD =
            "com.cris.meriagenda.ACTION_QUICK_ADD"
    }

    private var quickAddRequested by mutableStateOf(false)

    private val database by lazy {
        TaskDatabase.getDatabase(applicationContext)
    }

    /*
     * RECIBIR SOLICITUDES DESDE EL WIDGET
     */

    override fun onNewIntent(intent: Intent) {

        super.onNewIntent(intent)

        setIntent(intent)

        if (intent.action == ACTION_QUICK_ADD) {

            quickAddRequested = true
        }
    }

    /*
     * INICIO DE MERI AGENDA
     */

    override fun onCreate(savedInstanceState: Bundle?) {

        /*
         * SPLASH SCREEN PERSONALIZADA
         *
         * Meri y Cris ranita.
         *
         * Debe instalarse antes de super.onCreate().
         */

        installSplashScreen()

        super.onCreate(savedInstanceState)

        /*
         * COMPROBAR ACCESO RÁPIDO DESDE EL WIDGET
         */

        if (savedInstanceState == null) {

            quickAddRequested =
                intent?.action == ACTION_QUICK_ADD
        }

        /*
         * INICIALIZAR NOTIFICACIONES
         */

        NotificationHelper.createNotificationChannel(this)

        enableEdgeToEdge()

        /*
         * CONTENIDO PRINCIPAL
         */

        setContent {

            /*
             * PERSONALIZACIÓN DE LA APLICACIÓN
             */

            val appSettingsFlow = remember {

                AppThemePreferences.observe(applicationContext)
            }

            val initialAppSettings = remember {

                AppThemePreferences.read(applicationContext)
            }

            val appSettings by appSettingsFlow.collectAsState(
                initial = initialAppSettings
            )

            /*
             * APLICAR EL TEMA SELECCIONADO
             */

            MeriAgendaTheme(
                appTheme = appSettings.theme,
                appearance = appSettings.appearance
            ) {

                val coroutineScope =
                    rememberCoroutineScope()

                /*
                 * OBTENER LAS TAREAS DE ROOM
                 */

                val tasks by database
                    .taskDao()
                    .getAllTasks()
                    .collectAsState(
                        initial = emptyList()
                    )

                /*
                 * ACTUALIZAR WIDGET CUANDO CAMBIEN LAS TAREAS
                 */

                LaunchedEffect(tasks) {

                    TodayWidget().updateAll(
                        applicationContext
                    )
                }

                /*
                 * COMPLETAR TAREAS DESDE CUALQUIER PANTALLA
                 */

                val onTaskChecked: (Task, Boolean) -> Unit =
                    { task, checked ->

                        coroutineScope.launch {

                            TaskCompletionManager.setCompleted(
                                context = applicationContext,
                                taskId = task.id,
                                checked = checked
                            )
                        }
                    }

                /*
                 * CONTROLADOR DE NAVEGACIÓN
                 */

                val navController =
                    rememberNavController()

                val backStackEntry by
                navController.currentBackStackEntryAsState()

                val currentRoute =
                    backStackEntry?.destination?.route

                /*
                 * ABRIR NUEVA TAREA DESDE EL WIDGET
                 */

                LaunchedEffect(
                    quickAddRequested,
                    currentRoute
                ) {

                    if (
                        quickAddRequested &&
                        currentRoute != null
                    ) {

                        if (currentRoute != "add?date={date}") {

                            navController.navigate("add") {

                                launchSingleTop = true
                            }
                        }

                        quickAddRequested = false
                    }
                }

                /*
                 * RUTAS PRINCIPALES
                 */

                val mainRoutes = setOf(
                    "today",
                    "tasks",
                    "calendar",
                    "settings"
                )

                /*
                 * ESTRUCTURA PRINCIPAL DE MERI AGENDA
                 */

                Scaffold(

                    bottomBar = {

                        if (currentRoute in mainRoutes) {

                            MeriBottomBar(

                                currentRoute = currentRoute,

                                onNavigate = { route ->

                                    navController.navigate(route) {

                                        popUpTo("today") {

                                            saveState = true
                                        }

                                        launchSingleTop = true

                                        restoreState = true
                                    }
                                }
                            )
                        }
                    }

                ) { innerPadding ->

                    Box(

                        modifier = Modifier.padding(
                            innerPadding
                        )

                    ) {

                        NavHost(

                            navController = navController,

                            startDestination = "today"

                        ) {

                            /*
                             * PANTALLA HOY
                             */

                            composable("today") {

                                TodayScreen(

                                    tasks = tasks.filter {

                                        it.dueDate == LocalDate.now()
                                    },

                                    onAddTaskClick = {

                                        navController.navigate(
                                            "add"
                                        )
                                    },

                                    onViewTasksClick = {

                                        navController.navigate("tasks") {

                                            launchSingleTop = true
                                        }
                                    },

                                    onTaskChecked = onTaskChecked
                                )
                            }

                            /*
                             * PANTALLA TODAS LAS TAREAS
                             */

                            composable("tasks") {

                                TasksScreen(

                                    tasks = tasks,

                                    onBack = {

                                        if (!navController.popBackStack()) {

                                            navController.navigate(
                                                "today"
                                            )
                                        }
                                    },

                                    onAddTaskClick = {

                                        navController.navigate(
                                            "add"
                                        )
                                    },

                                    onTaskChecked = onTaskChecked,

                                    onEditTask = { task ->

                                        navController.navigate(
                                            "edit/${task.id}"
                                        )
                                    },

                                    onDeleteTask = { task ->

                                        coroutineScope.launch {

                                            ReminderScheduler.cancelReminder(
                                                applicationContext,
                                                task.id
                                            )

                                            database
                                                .taskDao()
                                                .deleteTask(task)
                                        }
                                    }
                                )
                            }

                            /*
                             * PANTALLA CALENDARIO
                             */

                            composable("calendar") {

                                CalendarScreen(

                                    tasks = tasks,

                                    onTaskChecked = onTaskChecked,

                                    onAddTaskClick = { selectedDate ->

                                        navController.navigate(
                                            "add?date=$selectedDate"
                                        )
                                    }
                                )
                            }

                            /*
                             * PANTALLA AJUSTES
                             */

                            composable("settings") {

                                SettingsScreen()
                            }

                            /*
                             * CREAR NUEVA TAREA
                             */

                            composable(

                                route = "add?date={date}",

                                arguments = listOf(

                                    navArgument("date") {

                                        type = NavType.StringType

                                        defaultValue = ""
                                    }
                                )

                            ) { entry ->

                                val dateText =
                                    entry.arguments
                                        ?.getString("date")
                                        .orEmpty()

                                val initialDate = try {

                                    if (dateText.isNotBlank()) {

                                        LocalDate.parse(dateText)

                                    } else {

                                        LocalDate.now()
                                    }

                                } catch (_: Exception) {

                                    LocalDate.now()
                                }

                                AddTaskScreen(

                                    initialDate = initialDate,

                                    onBack = {

                                        navController.popBackStack()
                                    },

                                    onSave = { task ->

                                        coroutineScope.launch {

                                            /*
                                             * GUARDAR TAREA EN ROOM
                                             */

                                            val newTaskId =
                                                database
                                                    .taskDao()
                                                    .insertTask(task)

                                            val savedTask =
                                                task.copy(
                                                    id = newTaskId
                                                )

                                            /*
                                             * PROGRAMAR RECORDATORIO
                                             */

                                            ReminderScheduler.scheduleReminder(
                                                applicationContext,
                                                savedTask
                                            )

                                            navController.popBackStack()
                                        }
                                    }
                                )
                            }

                            /*
                             * EDITAR TAREA
                             */

                            composable(

                                route = "edit/{taskId}",

                                arguments = listOf(

                                    navArgument("taskId") {

                                        type = NavType.LongType
                                    }
                                )

                            ) { entry ->

                                val taskId =
                                    entry.arguments
                                        ?.getLong("taskId")

                                val taskToEdit =
                                    tasks.firstOrNull {

                                        it.id == taskId
                                    }

                                if (taskToEdit != null) {

                                    EditTaskScreen(

                                        task = taskToEdit,

                                        onBack = {

                                            navController.popBackStack()
                                        },

                                        onSave = { updatedTask ->

                                            coroutineScope.launch {

                                                /*
                                                 * ACTUALIZAR ROOM
                                                 */

                                                database
                                                    .taskDao()
                                                    .updateTask(
                                                        updatedTask
                                                    )

                                                /*
                                                 * ACTUALIZAR RECORDATORIO
                                                 */

                                                ReminderScheduler.scheduleReminder(
                                                    applicationContext,
                                                    updatedTask
                                                )

                                                navController.popBackStack()
                                            }
                                        }
                                    )

                                } else {

                                    Text("Cargando tarea...")
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}