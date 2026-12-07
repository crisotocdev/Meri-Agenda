package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskCategory
import com.cris.meriagenda.ui.theme.MeriSuccess
import com.cris.meriagenda.ui.theme.MeriDarkSuccess
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.text.Normalizer
import java.util.Locale

/*
 * MERI AGENDA
 *
 * Pantalla principal de tareas.
 *
 * Incluye:
 * - Búsqueda por título y notas.
 * - Búsqueda con y sin tildes.
 * - Filtros de categorías.
 * - Acceso a detalles.
 */

/*
 * NORMALIZACIÓN DE TEXTO PARA BÚSQUEDAS
 *
 * Ignora mayúsculas, minúsculas y tildes.
 * Conserva la letra ñ.
 * No modifica la información guardada en Room.
 */

private fun normalizeSearchText(text: String): String {

    return Normalizer
        .normalize(text, Normalizer.Form.NFC)
        .lowercase(Locale.ROOT)
        .replace('á', 'a')
        .replace('é', 'e')
        .replace('í', 'i')
        .replace('ó', 'o')
        .replace('ú', 'u')
}

/*
 * FILTROS DE CATEGORÍAS
 */

private enum class TaskFilter(
    val label: String
) {

    TODAS("Todas"),

    COLEGIO("Colegio"),

    UNIVERSIDAD("Universidad")
}

/*
 * PANTALLA PRINCIPAL DE TAREAS
 */

@Composable
fun TasksScreen(
    tasks: List<Task>,
    onBack: () -> Unit,
    onAddTaskClick: () -> Unit,
    onTaskChecked: (Task, Boolean) -> Unit,
    onEditTask: (Task) -> Unit,
    onDeleteTask: (Task) -> Unit,
    onTaskClick: ((Task) -> Unit)? = null
) {

    val colors = MaterialTheme.colorScheme

    /*
     * ESTADOS DE LA PANTALLA
     */

    var selectedFilter by rememberSaveable {
        mutableStateOf(TaskFilter.TODAS)
    }

    var showCompleted by rememberSaveable {
        mutableStateOf(false)
    }

    var searchQuery by rememberSaveable {
        mutableStateOf("")
    }

    var taskToDelete by remember {
        mutableStateOf<Task?>(null)
    }

    /*
     * ESTADÍSTICAS GENERALES
     */

    val pendingCount = tasks.count {
        !it.isCompleted
    }

    val completedCount = tasks.count {
        it.isCompleted
    }

    /*
     * FILTRAR POR CATEGORÍA
     */

    val categoryFilteredTasks = when (selectedFilter) {

        TaskFilter.TODAS -> tasks

        TaskFilter.COLEGIO -> {

            tasks.filter {
                it.category == TaskCategory.COLEGIO
            }
        }

        TaskFilter.UNIVERSIDAD -> {

            tasks.filter {
                it.category == TaskCategory.UNIVERSIDAD
            }
        }
    }

    /*
     * NORMALIZAR TEXTO DE BÚSQUEDA
     */

    val normalizedQuery =
        normalizeSearchText(searchQuery.trim())

    /*
     * FILTRAR POR ESTADO Y BÚSQUEDA
     *
     * Busca coincidencias en títulos y notas,
     * independientemente de las tildes.
     */

    val filteredTasks = categoryFilteredTasks.filter { task ->

        val matchesStatus =
            showCompleted || !task.isCompleted

        val matchesSearch =

            normalizedQuery.isEmpty() ||

                    normalizeSearchText(task.title)
                        .contains(normalizedQuery) ||

                    normalizeSearchText(task.notes)
                        .contains(normalizedQuery)

        matchesStatus && matchesSearch
    }

    /*
     * ORDENAR Y AGRUPAR POR FECHA
     */

    val groupedTasks = filteredTasks

        .sortedWith(
            compareBy<Task> {

                it.dueDate

            }.thenBy {

                it.dueTime ?: LocalTime.MAX
            }
        )

        .groupBy {
            it.dueDate
        }

    /*
     * INTERFAZ PRINCIPAL
     */

    Scaffold(

        containerColor = colors.background,

        contentWindowInsets = WindowInsets(
            0, 0, 0, 0
        ),

        floatingActionButton = {

            ExtendedFloatingActionButton(

                onClick = onAddTaskClick,

                containerColor = colors.primary,

                contentColor = colors.onPrimary

            ) {

                Text(
                    text = "＋ Nueva tarea",
                    style = MaterialTheme.typography.labelLarge
                )
            }
        }

    ) { innerPadding ->

        LazyColumn(

            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),

            contentPadding = PaddingValues(
                start = 20.dp,
                end = 20.dp,
                top = 12.dp,
                bottom = 100.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)

        ) {

            /*
             * ENCABEZADO
             */

            item(key = "header") {

                Column(

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)

                ) {

                    TextButton(
                        onClick = onBack
                    ) {
                        Text("← Hoy")
                    }

                    Text(
                        text = "Mis tareas",
                        style =
                            MaterialTheme.typography.headlineLarge,
                        color = colors.onBackground
                    )

                    Text(
                        text =
                            "Colegio y universidad en un solo lugar.",

                        style =
                            MaterialTheme.typography.bodyMedium,

                        color = colors.onSurfaceVariant
                    )
                }
            }

            /*
             * RESUMEN DE TAREAS
             */

            item(key = "summary") {

                TasksSummary(
                    pendingCount = pendingCount,
                    completedCount = completedCount
                )
            }

            /*
             * BUSCADOR DE TAREAS
             */

            item(key = "search") {

                OutlinedTextField(

                    value = searchQuery,

                    onValueChange = {
                        searchQuery = it
                    },

                    modifier = Modifier.fillMaxWidth(),

                    label = {
                        Text("Buscar tarea")
                    },

                    placeholder = {
                        Text("Buscar por título o notas")
                    },

                    singleLine = true,

                    shape = RoundedCornerShape(16.dp),

                    supportingText = {

                        Text(
                            text =
                                "Encuentra tareas por su nombre " +
                                        "o sus notas adicionales.",

                            style =
                                MaterialTheme.typography.bodySmall,

                            color = colors.onSurfaceVariant
                        )
                    },

                    trailingIcon = {

                        if (searchQuery.isNotEmpty()) {

                            TextButton(

                                onClick = {
                                    searchQuery = ""
                                }

                            ) {
                                Text("Limpiar")
                            }
                        }
                    }
                )
            }

            /*
             * FILTROS DE CATEGORÍAS
             */

            item(key = "category_filters") {

                Row(

                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(
                            rememberScrollState()
                        ),

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)

                ) {

                    TaskFilter.entries.forEach { filter ->

                        FilterChip(

                            selected =
                                selectedFilter == filter,

                            onClick = {
                                selectedFilter = filter
                            },

                            label = {
                                Text(filter.label)
                            }
                        )
                    }
                }
            }

            /*
             * MOSTRAR U OCULTAR COMPLETADAS
             */

            item(key = "status_filter") {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment =
                        Alignment.CenterVertically

                ) {

                    FilterChip(

                        selected = showCompleted,

                        onClick = {
                            showCompleted = !showCompleted
                        },

                        label = {

                            Text(
                                text = if (showCompleted) {

                                    "Ocultar completadas"

                                } else {

                                    "Mostrar completadas"
                                }
                            )
                        }
                    )

                    Spacer(
                        modifier = Modifier.weight(1f)
                    )

                    Text(

                        text = if (filteredTasks.size == 1) {

                            "1 resultado"

                        } else {

                            "${filteredTasks.size} resultados"
                        },

                        style =
                            MaterialTheme.typography.labelMedium,

                        color = colors.onSurfaceVariant
                    )
                }
            }

            /*
             * ESTADO VACÍO
             */

            if (filteredTasks.isEmpty()) {

                item(key = "empty") {

                    TasksEmptyState(

                        hasSearch =
                            searchQuery.isNotBlank(),

                        hasTasks =
                            tasks.isNotEmpty(),

                        onAddTaskClick =
                            onAddTaskClick,

                        onClearFilters = {

                            searchQuery = ""

                            selectedFilter = TaskFilter.TODAS

                            showCompleted = true
                        }
                    )
                }

            } else {

                /*
                 * LISTADO AGRUPADO POR FECHAS
                 */

                groupedTasks.forEach { (date, tasksForDate) ->

                    item(key = "date_$date") {

                        TaskDateHeader(

                            date = date,

                            pendingCount =
                                tasksForDate.count {
                                    !it.isCompleted
                                },

                            totalCount =
                                tasksForDate.size
                        )
                    }

                    items(

                        items = tasksForDate,

                        key = { task ->
                            task.id
                        }

                    ) { task ->

                        TaskCard(

                            task = task,

                            /*
                             * COMPLETAR O DESMARCAR TAREA
                             */

                            onCheckedChange = { checked ->

                                onTaskChecked(
                                    task,
                                    checked
                                )
                            },

                            /*
                             * EDITAR TAREA
                             */

                            onEditClick = {
                                onEditTask(task)
                            },

                            /*
                             * SOLICITAR ELIMINACIÓN
                             */

                            onDeleteClick = {
                                taskToDelete = task
                            },

                            /*
                             * ABRIR DETALLES
                             */

                            onTaskClick =
                                onTaskClick?.let { callback ->

                                    { callback(task) }
                                }
                        )
                    }
                }
            }
        }
    }

    /*
     * CONFIRMACIÓN PARA ELIMINAR UNA TAREA
     */

    taskToDelete?.let { task ->

        AlertDialog(

            onDismissRequest = {
                taskToDelete = null
            },

            title = {
                Text("Eliminar tarea")
            },

            text = {

                Text(
                    "¿Quieres eliminar \"${task.title}\"? " +
                            "También se eliminarán sus notas. " +
                            "Esta acción no se puede deshacer."
                )
            },

            confirmButton = {

                TextButton(

                    onClick = {

                        onDeleteTask(task)

                        taskToDelete = null
                    }

                ) {

                    Text(
                        text = "Eliminar",
                        color = colors.error
                    )
                }
            },

            dismissButton = {

                TextButton(

                    onClick = {
                        taskToDelete = null
                    }

                ) {

                    Text("Cancelar")
                }
            }
        )
    }
}

/*
 * RESUMEN GENERAL DE TAREAS
 */

@Composable
private fun TasksSummary(
    pendingCount: Int,
    completedCount: Int
) {

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    val successColor = if (isDark) {

        MeriDarkSuccess

    } else {

        MeriSuccess
    }

    val successBackground = if (isDark) {

        Color(0xFF293B30)

    } else {

        Color(0xFFE4F0E6)
    }

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp)

    ) {

        TasksSummaryCard(

            modifier = Modifier.weight(1f),

            title = "Pendientes",

            symbol = "○",

            count = pendingCount,

            backgroundColor =
                colors.primaryContainer,

            contentColor =
                colors.onPrimaryContainer
        )

        TasksSummaryCard(

            modifier = Modifier.weight(1f),

            title = "Completadas",

            symbol = "✓",

            count = completedCount,

            backgroundColor =
                successBackground,

            contentColor =
                successColor
        )
    }
}

/*
 * TARJETA INDIVIDUAL DE ESTADÍSTICAS
 */

@Composable
private fun TasksSummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    symbol: String,
    count: Int,
    backgroundColor: Color,
    contentColor: Color
) {

    Card(

        modifier = modifier,

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = backgroundColor,
            contentColor = contentColor
        )

    ) {

        Column(

            modifier = Modifier.padding(16.dp),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)

        ) {

            Text(
                text = symbol,
                style =
                    MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = count.toString(),
                style =
                    MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style =
                    MaterialTheme.typography.titleSmall
            )
        }
    }
}

/*
 * ENCABEZADO PARA CADA FECHA
 */

@Composable
private fun TaskDateHeader(
    date: LocalDate,
    pendingCount: Int,
    totalCount: Int
) {

    val colors = MaterialTheme.colorScheme

    val today = LocalDate.now()

    val formatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy")

    val isOverdue =
        date.isBefore(today) && pendingCount > 0

    val sectionTitle = when {

        date == today -> {

            "Hoy"
        }

        date == today.plusDays(1) -> {

            "Mañana"
        }

        isOverdue -> {

            "Atrasadas · ${date.format(formatter)}"
        }

        date.isBefore(today) -> {

            "Completadas · ${date.format(formatter)}"
        }

        else -> {

            "Próximas · ${date.format(formatter)}"
        }
    }

    Column(

        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 8.dp),

        verticalArrangement =
            Arrangement.spacedBy(4.dp)

    ) {

        Row(

            modifier = Modifier.fillMaxWidth(),

            verticalAlignment =
                Alignment.CenterVertically

        ) {

            Text(

                text = sectionTitle,

                modifier = Modifier.weight(1f),

                style =
                    MaterialTheme.typography.titleMedium,

                fontWeight = FontWeight.Bold,

                color = if (isOverdue) {

                    colors.error

                } else {

                    colors.onBackground
                }
            )

            Text(

                text = if (totalCount == 1) {

                    "1 tarea"

                } else {

                    "$totalCount tareas"
                },

                style =
                    MaterialTheme.typography.labelMedium,

                color =
                    colors.onSurfaceVariant
            )
        }

        Text(

            text = if (pendingCount == 1) {

                "1 pendiente"

            } else {

                "$pendingCount pendientes"
            },

            style =
                MaterialTheme.typography.bodySmall,

            color = if (isOverdue) {

                colors.error

            } else {

                colors.onSurfaceVariant
            }
        )
    }
}

/*
 * MENSAJE CUANDO NO HAY RESULTADOS
 */

@Composable
private fun TasksEmptyState(
    hasSearch: Boolean,
    hasTasks: Boolean,
    onAddTaskClick: () -> Unit,
    onClearFilters: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val title = when {

        hasSearch -> "No hay resultados"

        !hasTasks -> "Todavía no tienes tareas"

        else -> "No hay tareas con estos filtros"
    }

    val description = when {

        hasSearch -> {

            "Prueba buscando otras palabras " +
                    "del título o de las notas de la tarea."
        }

        !hasTasks -> {

            "Agrega tu primera tarea y comienza a organizar tu día."
        }

        else -> {

            "Cambia los filtros para encontrar tus tareas."
        }
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = colors.surfaceVariant
        )

    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Text(

                text = if (hasSearch || hasTasks) {

                    "⌕"

                } else {

                    "🌷"
                },

                style =
                    MaterialTheme.typography.displaySmall,

                color = colors.primary
            )

            Text(

                text = title,

                style =
                    MaterialTheme.typography.titleMedium,

                color = colors.onSurface,

                textAlign = TextAlign.Center
            )

            Text(

                text = description,

                style =
                    MaterialTheme.typography.bodyMedium,

                color = colors.onSurfaceVariant,

                textAlign = TextAlign.Center
            )

            if (hasTasks) {

                TextButton(
                    onClick = onClearFilters
                ) {

                    Text("Ver todas las tareas")
                }

            } else {

                TextButton(
                    onClick = onAddTaskClick
                ) {

                    Text("Crear mi primera tarea")
                }
            }
        }
    }
}