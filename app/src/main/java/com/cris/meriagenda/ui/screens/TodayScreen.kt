package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.R
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskCategory
import com.cris.meriagenda.data.model.TaskPriority
import com.cris.meriagenda.data.model.TaskRecurrence
import com.cris.meriagenda.ui.theme.MeriDarkPriorityImportant
import com.cris.meriagenda.ui.theme.MeriDarkPriorityNormal
import com.cris.meriagenda.ui.theme.MeriDarkPriorityUrgent
import com.cris.meriagenda.ui.theme.MeriPriorityImportant
import com.cris.meriagenda.ui.theme.MeriPriorityNormal
import com.cris.meriagenda.ui.theme.MeriPriorityUrgent
import com.cris.meriagenda.ui.theme.MeriSchool
import com.cris.meriagenda.ui.theme.MeriSchoolContainer
import com.cris.meriagenda.ui.theme.MeriUniversity
import com.cris.meriagenda.ui.theme.MeriUniversityContainer
import java.time.LocalDate
import java.time.LocalTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.roundToInt

/*
 * MERI AGENDA
 * PANTALLA PRINCIPAL: HOY
 *
 * Incluye acceso a detalles de tareas
 * e indicadores de notas adicionales.
 */

@Composable
fun TodayScreen(
    tasks: List<Task>,
    onAddTaskClick: () -> Unit,
    onViewTasksClick: () -> Unit,
    onTaskChecked: (Task, Boolean) -> Unit,
    onTaskClick: ((Task) -> Unit)? = null
) {

    val colors = MaterialTheme.colorScheme

    /*
     * ESTADÍSTICAS DEL DÍA
     */

    val totalTasks = tasks.size

    val completedTasks = tasks
        .filter { it.isCompleted }
        .sortedBy { it.dueTime ?: LocalTime.MAX }

    val pendingTasks = tasks
        .filter { !it.isCompleted }
        .sortedBy { it.dueTime ?: LocalTime.MAX }

    val completedCount = completedTasks.size

    val schoolCount = pendingTasks.count {
        it.category == TaskCategory.COLEGIO
    }

    val universityCount = pendingTasks.count {
        it.category == TaskCategory.UNIVERSIDAD
    }

    val progress = if (totalTasks > 0) {
        completedCount.toFloat() / totalTasks
    } else {
        0f
    }

    /*
     * ESTRUCTURA PRINCIPAL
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
                top = 20.dp,
                bottom = 100.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(14.dp)
        ) {

            /*
             * SALUDO, FECHA Y MY MELODY
             */

            item {
                TodayHeader()
            }

            /*
             * PROGRESO DIARIO
             */

            item {
                DailyProgressCard(
                    totalTasks = totalTasks,
                    completedCount = completedCount,
                    progress = progress
                )
            }

            /*
             * RESUMEN DE CATEGORÍAS
             */

            item {
                CategorySummary(
                    schoolCount = schoolCount,
                    universityCount = universityCount
                )
            }

            /*
             * TÍTULO DE PENDIENTES
             */

            item {

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {

                    Text(
                        text = "Tus pendientes",
                        modifier = Modifier.weight(1f),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground
                    )

                    TextButton(
                        onClick = onViewTasksClick
                    ) {
                        Text("Ver todas →")
                    }
                }
            }

            /*
             * LISTADO DE TAREAS PENDIENTES
             */

            if (pendingTasks.isEmpty()) {

                item {
                    EmptyTasksCard(
                        allCompleted = totalTasks > 0
                    )
                }

            } else {

                items(
                    items = pendingTasks,
                    key = { task -> task.id }
                ) { task ->

                    TaskCard(

                        task = task,

                        onCheckedChange = { checked ->
                            onTaskChecked(task, checked)
                        },

                        onTaskClick = onTaskClick?.let { callback ->
                            { callback(task) }
                        }
                    )
                }
            }

            /*
             * TAREAS COMPLETADAS
             */

            if (completedTasks.isNotEmpty()) {

                item {

                    Spacer(
                        modifier = Modifier.height(8.dp)
                    )

                    Text(
                        text = "Completadas ($completedCount)",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.onBackground
                    )
                }

                items(
                    items = completedTasks,
                    key = { task -> task.id }
                ) { task ->

                    TaskCard(

                        task = task,

                        onCheckedChange = { checked ->
                            onTaskChecked(task, checked)
                        },

                        onTaskClick = onTaskClick?.let { callback ->
                            { callback(task) }
                        }
                    )
                }
            }
        }
    }
}

/*
 * ENCABEZADO DE LA PANTALLA
 *
 * Fecha, saludo personalizado y mascota.
 */

@Composable
private fun TodayHeader() {

    val colors = MaterialTheme.colorScheme

    val locale = Locale.forLanguageTag("es-PE")

    val dateFormatter = DateTimeFormatter.ofPattern(
        "EEEE, d 'de' MMMM",
        locale
    )

    val todayText = LocalDate.now()
        .format(dateFormatter)
        .replaceFirstChar {
            it.titlecase(locale)
        }

    Row(

        modifier = Modifier.fillMaxWidth(),

        verticalAlignment = Alignment.CenterVertically,

        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {

        /*
         * TEXTOS DEL ENCABEZADO
         */

        Column(

            modifier = Modifier.weight(1f),

            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = todayText,
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant
            )

            Text(
                text = "¡Hola, Meri! 🌷",
                style = MaterialTheme.typography.headlineLarge,
                color = colors.onBackground
            )

            Text(
                text = "Cada pequeño avance cuenta.",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.onSurfaceVariant
            )
        }

        /*
         * MY MELODY CON SU AGENDA
         */

        Image(

            painter = painterResource(
                id = R.drawable.meri_melody_agenda
            ),

            contentDescription = "My Melody con su agenda floral",

            modifier = Modifier.size(110.dp),

            contentScale = ContentScale.Fit
        )
    }
}

/*
 * TARJETA DE PROGRESO DIARIO
 */

@Composable
private fun DailyProgressCard(
    totalTasks: Int,
    completedCount: Int,
    progress: Float
) {

    val colors = MaterialTheme.colorScheme

    val percentage = (progress * 100).roundToInt()

    val message = when {

        totalTasks == 0 ->
            "Un buen día para organizarte."

        completedCount == totalTasks ->
            "¡Lo lograste! Terminaste tus tareas."

        percentage >= 50 ->
            "¡Vas muy bien, Meri!"

        else ->
            "Sigue avanzando a tu ritmo."
    }

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(
            containerColor = colors.primaryContainer,
            contentColor = colors.onPrimaryContainer
        )

    ) {

        Column(

            modifier = Modifier.padding(20.dp),

            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            Text(
                text = "Tu progreso de hoy",
                style = MaterialTheme.typography.titleMedium
            )

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment = Alignment.CenterVertically
            ) {

                Text(
                    text = "$percentage%",
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.displayMedium,
                    fontWeight = FontWeight.Bold
                )

                Column(
                    horizontalAlignment = Alignment.End
                ) {

                    Text(
                        text = "$completedCount de $totalTasks",
                        style = MaterialTheme.typography.titleMedium
                    )

                    Text(
                        text = "Tareas completadas",
                        style = MaterialTheme.typography.bodySmall
                    )
                }
            }

            LinearProgressIndicator(

                progress = { progress },

                modifier = Modifier
                    .fillMaxWidth()
                    .height(9.dp)
                    .clip(RoundedCornerShape(50)),

                color = colors.primary,

                trackColor = colors.onPrimaryContainer.copy(
                    alpha = 0.15f
                )
            )

            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium
            )
        }
    }
}

/*
 * RESUMEN DE COLEGIO Y UNIVERSIDAD
 */

@Composable
private fun CategorySummary(
    schoolCount: Int,
    universityCount: Int
) {

    val isDark =
        MaterialTheme.colorScheme.background.luminance() < 0.5f

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        /*
         * TARJETA DE COLEGIO
         */

        CategorySummaryCard(

            modifier = Modifier.weight(1f),

            title = "Colegio",

            icon = "🏫",

            count = schoolCount,

            backgroundColor = if (isDark) {
                Color(0xFF263C50)
            } else {
                MeriSchoolContainer
            },

            contentColor = if (isDark) {
                Color(0xFFBBDDF8)
            } else {
                MeriSchool
            }
        )

        /*
         * TARJETA DE UNIVERSIDAD
         */

        CategorySummaryCard(

            modifier = Modifier.weight(1f),

            title = "Universidad",

            icon = "🎓",

            count = universityCount,

            backgroundColor = if (isDark) {
                Color(0xFF703650)
            } else {
                MeriUniversityContainer
            },

            contentColor = if (isDark) {
                Color(0xFFFFD8E8)
            } else {
                MeriUniversity
            }
        )
    }
}

/*
 * TARJETA INDIVIDUAL DE CATEGORÍA
 */

@Composable
private fun CategorySummaryCard(
    modifier: Modifier = Modifier,
    title: String,
    icon: String,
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

            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {

            Text(
                text = icon,
                style = MaterialTheme.typography.headlineSmall
            )

            Text(
                text = count.toString(),
                style = MaterialTheme.typography.headlineLarge,
                fontWeight = FontWeight.Bold
            )

            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium
            )

            Text(
                text = if (count == 1) {
                    "Pendiente"
                } else {
                    "Pendientes"
                },
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

/*
 * MENSAJE CUANDO NO HAY TAREAS PENDIENTES
 */

@Composable
private fun EmptyTasksCard(
    allCompleted: Boolean
) {

    val colors = MaterialTheme.colorScheme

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

            horizontalAlignment = Alignment.CenterHorizontally,

            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            Text(
                text = if (allCompleted) {
                    "🎉"
                } else {
                    "🌷"
                },
                style = MaterialTheme.typography.displaySmall
            )

            Text(
                text = if (allCompleted) {
                    "¡Excelente trabajo, Meri!"
                } else {
                    "Un día tranquilo"
                },
                style = MaterialTheme.typography.titleMedium,
                color = colors.onSurface
            )

            Text(
                text = if (allCompleted) {
                    "Has completado todas tus tareas de hoy."
                } else {
                    "No tienes tareas pendientes para hoy."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = colors.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
        }
    }
}

/*
 * TARJETA REUTILIZABLE DE TAREAS
 *
 * Utilizada por Hoy, Tareas y Calendario.
 *
 * Incluye:
 * - Checkbox independiente.
 * - Indicadores de prioridad.
 * - Indicadores de recurrencia.
 * - Indicador de notas adicionales.
 * - Acceso opcional a detalles.
 * - Botones opcionales de edición y eliminación.
 */

@Composable
fun TaskCard(
    task: Task,
    onCheckedChange: (Boolean) -> Unit,
    onEditClick: (() -> Unit)? = null,
    onDeleteClick: (() -> Unit)? = null,
    onTaskClick: (() -> Unit)? = null
) {

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    val timeFormatter =
        DateTimeFormatter.ofPattern("HH:mm")

    val timeText =
        task.dueTime?.format(timeFormatter)
            ?: "Sin hora"

    /*
     * DETECTAR NOTAS ADICIONALES
     */

    val hasNotes =
        task.notes.isNotBlank()

    /*
     * NOMBRE DE LA CATEGORÍA
     */

    val categoryText = when (task.category) {

        TaskCategory.COLEGIO ->
            "Colegio"

        TaskCategory.UNIVERSIDAD ->
            "Universidad"
    }

    /*
     * COLORES DE PRIORIDAD
     */

    val priorityColor = when (task.priority) {

        TaskPriority.NORMAL -> {

            if (isDark) {
                MeriDarkPriorityNormal
            } else {
                MeriPriorityNormal
            }
        }

        TaskPriority.IMPORTANTE -> {

            if (isDark) {
                MeriDarkPriorityImportant
            } else {
                MeriPriorityImportant
            }
        }

        TaskPriority.URGENTE -> {

            if (isDark) {
                MeriDarkPriorityUrgent
            } else {
                MeriPriorityUrgent
            }
        }
    }

    /*
     * TEXTO DE PRIORIDAD
     */

    val priorityText = when (task.priority) {

        TaskPriority.NORMAL ->
            "● Normal"

        TaskPriority.IMPORTANTE ->
            "★ Importante"

        TaskPriority.URGENTE ->
            "⚠ Urgente"
    }

    val accentColor = if (task.isCompleted) {
        colors.outline
    } else {
        priorityColor
    }

    /*
     * MODIFICADOR PARA ABRIR DETALLES
     *
     * Solo se activa cuando la pantalla
     * proporciona una acción de navegación.
     */

    val taskClickModifier = if (onTaskClick != null) {

        Modifier.clickable(
            role = Role.Button,
            onClickLabel = "Ver detalles",
            onClick = onTaskClick
        )

    } else {

        Modifier
    }

    /*
     * CONTENEDOR DE LA TARJETA
     */

    Card(

        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .then(taskClickModifier),

        shape = RoundedCornerShape(16.dp),

        colors = CardDefaults.cardColors(

            containerColor = if (task.isCompleted) {
                colors.surfaceVariant
            } else {
                colors.surface
            },

            contentColor = colors.onSurface
        ),

        border = BorderStroke(
            width = 1.dp,
            color = colors.outline.copy(
                alpha = 0.25f
            )
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )

    ) {

        Row(

            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {

            /*
             * BARRA LATERAL DE PRIORIDAD
             */

            Box(

                modifier = Modifier
                    .width(5.dp)
                    .fillMaxHeight()
                    .background(accentColor)
            )

            /*
             * CONTENIDO PRINCIPAL
             */

            Column(

                modifier = Modifier
                    .weight(1f)
                    .padding(
                        top = 12.dp,
                        bottom = 12.dp,
                        end = 12.dp
                    )
            ) {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    verticalAlignment = Alignment.CenterVertically,

                    horizontalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    /*
                     * CHECKBOX INDEPENDIENTE
                     *
                     * Completar no debe abrir los detalles.
                     */

                    Checkbox(

                        checked = task.isCompleted,

                        onCheckedChange = onCheckedChange
                    )

                    /*
                     * INFORMACIÓN DE LA TAREA
                     */

                    Column(

                        modifier = Modifier.weight(1f),

                        verticalArrangement =
                            Arrangement.spacedBy(4.dp)
                    ) {

                        /*
                         * NOMBRE DE LA TAREA
                         */

                        Text(

                            text = task.title,

                            style =
                                MaterialTheme.typography.titleMedium,

                            color = if (task.isCompleted) {
                                colors.onSurfaceVariant
                            } else {
                                colors.onSurface
                            },

                            textDecoration =
                                if (task.isCompleted) {
                                    TextDecoration.LineThrough
                                } else {
                                    TextDecoration.None
                                }
                        )

                        /*
                         * CATEGORÍA Y HORARIO
                         */

                        Text(

                            text = "$categoryText · $timeText",

                            style =
                                MaterialTheme.typography.bodySmall,

                            color = colors.onSurfaceVariant
                        )

                        /*
                         * ETIQUETA DE PRIORIDAD
                         */

                        Surface(

                            shape = RoundedCornerShape(8.dp),

                            color = accentColor.copy(
                                alpha = 0.12f
                            )
                        ) {

                            Text(

                                text = if (task.isCompleted) {
                                    "Completada"
                                } else {
                                    priorityText
                                },

                                modifier = Modifier.padding(
                                    horizontal = 8.dp,
                                    vertical = 4.dp
                                ),

                                style =
                                    MaterialTheme.typography.labelSmall,

                                color = if (task.isCompleted) {
                                    colors.onSurfaceVariant
                                } else {
                                    priorityColor
                                }
                            )
                        }

                        /*
                         * INDICADOR DE RECURRENCIA
                         */

                        if (
                            task.recurrence != TaskRecurrence.NINGUNA
                        ) {

                            Text(

                                text = when (task.recurrence) {

                                    TaskRecurrence.DIARIA ->
                                        "↻ Repetición diaria"

                                    TaskRecurrence.SEMANAL ->
                                        "↻ Repetición semanal"

                                    TaskRecurrence.MENSUAL ->
                                        "↻ Repetición mensual"

                                    TaskRecurrence.NINGUNA ->
                                        ""
                                },

                                style =
                                    MaterialTheme.typography.labelMedium,

                                color = colors.primary
                            )
                        }

                        /*
                         * NUEVO: INDICADORES DE CONTENIDO
                         */

                        if (hasNotes) {

                            Spacer(
                                modifier = Modifier.height(2.dp)
                            )

                            TaskContentIndicator(
                                symbol = "▤",
                                label = "Contiene notas"
                            )
                        }

                        /*
                         * Aquí incorporaremos posteriormente
                         * el indicador de grabaciones de voz.
                         */

                        /*
                         * NUEVO: ACCESO A DETALLES
                         */

                        if (onTaskClick != null) {

                            Text(

                                text = "Ver detalles →",

                                style =
                                    MaterialTheme.typography.labelMedium,

                                fontWeight = FontWeight.Medium,

                                color = colors.primary
                            )
                        }
                    }
                }

                /*
                 * BOTONES DE EDITAR Y ELIMINAR
                 */

                if (
                    onEditClick != null ||
                    onDeleteClick != null
                ) {

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement = Arrangement.End
                    ) {

                        if (onEditClick != null) {

                            TextButton(
                                onClick = onEditClick
                            ) {

                                Text("Editar")
                            }
                        }

                        if (onDeleteClick != null) {

                            TextButton(
                                onClick = onDeleteClick
                            ) {

                                Text(
                                    text = "Eliminar",
                                    color = colors.error
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/*
 * INDICADOR REUTILIZABLE DE CONTENIDO
 *
 * Actualmente utilizado para notas escritas.
 * Podrá reutilizarse para grabaciones de voz.
 */

@Composable
private fun TaskContentIndicator(
    symbol: String,
    label: String
) {

    val colors = MaterialTheme.colorScheme

    Surface(

        shape = RoundedCornerShape(8.dp),

        color = colors.secondaryContainer,

        contentColor = colors.onSecondaryContainer
    ) {

        Row(

            modifier = Modifier.padding(
                horizontal = 8.dp,
                vertical = 4.dp
            ),

            verticalAlignment = Alignment.CenterVertically,

            horizontalArrangement =
                Arrangement.spacedBy(5.dp)
        ) {

            Text(
                text = symbol,
                style = MaterialTheme.typography.labelMedium
            )

            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall
            )
        }
    }
}