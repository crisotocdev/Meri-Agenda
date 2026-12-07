package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.selection.SelectionContainer
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskCategory
import com.cris.meriagenda.data.model.TaskPriority
import com.cris.meriagenda.data.model.TaskRecurrence
import com.cris.meriagenda.ui.theme.MeriSchool
import com.cris.meriagenda.ui.theme.MeriSchoolContainer
import com.cris.meriagenda.ui.theme.MeriUniversity
import com.cris.meriagenda.ui.theme.MeriUniversityContainer
import com.cris.meriagenda.ui.theme.MeriPriorityNormal
import com.cris.meriagenda.ui.theme.MeriPriorityImportant
import com.cris.meriagenda.ui.theme.MeriPriorityUrgent
import com.cris.meriagenda.ui.theme.MeriDarkPriorityNormal
import com.cris.meriagenda.ui.theme.MeriDarkPriorityImportant
import com.cris.meriagenda.ui.theme.MeriDarkPriorityUrgent
import com.cris.meriagenda.ui.theme.MeriSuccess
import com.cris.meriagenda.ui.theme.MeriDarkSuccess
import java.time.LocalDate
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * MERI AGENDA
 *
 * Pantalla de detalles de una tarea.
 *
 * Permite consultar toda la información,
 * leer notas adicionales y acceder a la edición.
 */

@Composable
fun TaskDetailScreen(
    task: Task,
    onBack: () -> Unit,
    onEditClick: () -> Unit,
    onTaskChecked: (Boolean) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    val locale = Locale.forLanguageTag("es-PE")

    /*
     * FORMATO DE FECHA Y HORA
     */

    val dateFormatter = DateTimeFormatter.ofPattern(
        "EEEE, d 'de' MMMM 'de' yyyy",
        locale
    )

    val timeFormatter =
        DateTimeFormatter.ofPattern("HH:mm")

    val dateText = task.dueDate
        .format(dateFormatter)
        .replaceFirstChar {
            it.titlecase(locale)
        }

    val timeText =
        task.dueTime?.format(timeFormatter)
            ?: "Sin hora programada"

    /*
     * INFORMACIÓN DE CATEGORÍA
     */

    val categoryText = when (task.category) {

        TaskCategory.COLEGIO ->
            "🏫 Colegio"

        TaskCategory.UNIVERSIDAD ->
            "🎓 Universidad"
    }

    val categoryColor = when (task.category) {

        TaskCategory.COLEGIO -> {

            if (isDark) {
                Color(0xFFBBDDF8)
            } else {
                MeriSchool
            }
        }

        TaskCategory.UNIVERSIDAD -> {

            if (isDark) {
                Color(0xFFFFD8E8)
            } else {
                MeriUniversity
            }
        }
    }

    val categoryBackground = when (task.category) {

        TaskCategory.COLEGIO -> {

            if (isDark) {
                Color(0xFF263C50)
            } else {
                MeriSchoolContainer
            }
        }

        TaskCategory.UNIVERSIDAD -> {

            if (isDark) {
                Color(0xFF703650)
            } else {
                MeriUniversityContainer
            }
        }
    }

    /*
     * INFORMACIÓN DE PRIORIDAD
     */

    val priorityText = when (task.priority) {

        TaskPriority.NORMAL ->
            "● Normal"

        TaskPriority.IMPORTANTE ->
            "★ Importante"

        TaskPriority.URGENTE ->
            "⚠ Urgente"
    }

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
     * INFORMACIÓN DE RECURRENCIA
     */

    val recurrenceText = when (task.recurrence) {

        TaskRecurrence.NINGUNA ->
            "No se repite"

        TaskRecurrence.DIARIA ->
            "Todos los días"

        TaskRecurrence.SEMANAL ->
            "Todas las semanas"

        TaskRecurrence.MENSUAL ->
            "Todos los meses"
    }

    /*
     * ESTADO DE LA TAREA
     */

    val isOverdue =
        !task.isCompleted &&
                task.dueDate.isBefore(LocalDate.now())

    val successColor = if (isDark) {
        MeriDarkSuccess
    } else {
        MeriSuccess
    }

    val statusText = when {

        task.isCompleted ->
            "✓ Completada"

        isOverdue ->
            "⚠ Atrasada"

        else ->
            "○ Pendiente"
    }

    val statusColor = when {

        task.isCompleted ->
            successColor

        isOverdue ->
            colors.error

        else ->
            colors.primary
    }

    /*
     * CONTENEDOR PRINCIPAL
     */

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {

        LazyColumn(

            modifier = Modifier.fillMaxSize(),

            contentPadding = PaddingValues(
                horizontal = 20.dp,
                vertical = 16.dp
            ),

            verticalArrangement =
                Arrangement.spacedBy(16.dp)
        ) {

            /*
             * ENCABEZADO
             */

            item(key = "detail_header") {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    TextButton(
                        onClick = onBack
                    ) {
                        Text("← Volver")
                    }

                    Text(
                        text = "Detalles de la tarea",

                        style =
                            MaterialTheme.typography.headlineLarge,

                        color = colors.onBackground
                    )

                    Text(
                        text = "Todo lo que necesitas recordar.",

                        style =
                            MaterialTheme.typography.bodyMedium,

                        color = colors.onSurfaceVariant
                    )
                }
            }

            /*
             * INFORMACIÓN PRINCIPAL
             */

            item(key = "task_information") {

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

                        verticalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        Text(

                            text = task.title,

                            style =
                                MaterialTheme.typography.headlineSmall,

                            fontWeight = FontWeight.Bold
                        )

                        Row(

                            modifier = Modifier.fillMaxWidth(),

                            horizontalArrangement =
                                Arrangement.spacedBy(8.dp),

                            verticalAlignment =
                                Alignment.CenterVertically
                        ) {

                            TaskDetailBadge(
                                text = categoryText,
                                contentColor = categoryColor,
                                backgroundColor = categoryBackground
                            )

                            TaskDetailBadge(
                                text = priorityText,
                                contentColor = priorityColor,
                                backgroundColor = colors.surface
                            )
                        }

                        TaskDetailBadge(
                            text = statusText,
                            contentColor = statusColor,
                            backgroundColor = colors.surface
                        )
                    }
                }
            }

            /*
             * FECHA, HORA Y RECURRENCIA
             */

            item(key = "schedule_information") {

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),

                    border = BorderStroke(
                        width = 1.dp,
                        color = colors.outline.copy(alpha = 0.25f)
                    )
                ) {

                    Column(

                        modifier = Modifier.padding(18.dp),

                        verticalArrangement =
                            Arrangement.spacedBy(14.dp)
                    ) {

                        TaskDetailInformationRow(
                            symbol = "📅",
                            label = "Fecha programada",
                            value = dateText
                        )

                        HorizontalDivider(
                            color = colors.outline.copy(alpha = 0.2f)
                        )

                        TaskDetailInformationRow(
                            symbol = "⏰",
                            label = "Hora del recordatorio",
                            value = timeText
                        )

                        HorizontalDivider(
                            color = colors.outline.copy(alpha = 0.2f)
                        )

                        TaskDetailInformationRow(
                            symbol = "↻",
                            label = "Recurrencia",
                            value = recurrenceText
                        )
                    }
                }
            }

            /*
             * ACCIONES PRINCIPALES
             */

            item(key = "task_actions") {

                Row(

                    modifier = Modifier.fillMaxWidth(),

                    horizontalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    Button(

                        onClick = onEditClick,

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(14.dp)
                    ) {

                        Text("Editar tarea")
                    }

                    OutlinedButton(

                        onClick = {
                            onTaskChecked(!task.isCompleted)
                        },

                        modifier = Modifier.weight(1f),

                        shape = RoundedCornerShape(14.dp)
                    ) {

                        Text(
                            text = if (task.isCompleted) {
                                "Desmarcar"
                            } else {
                                "Completar"
                            }
                        )
                    }
                }
            }

            /*
             * ENCABEZADO DE NOTAS
             */

            item(key = "notes_header") {

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(

                        text = "Notas adicionales",

                        style =
                            MaterialTheme.typography.titleLarge,

                        fontWeight = FontWeight.SemiBold,

                        color = colors.onBackground
                    )

                    Text(

                        text = "Comentarios e instrucciones de la tarea.",

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = colors.onSurfaceVariant
                    )
                }
            }

            /*
             * CONTENIDO DE LAS NOTAS
             */

            item(key = "notes_content") {

                TaskDetailNotesCard(
                    notes = task.notes,
                    onEditClick = onEditClick
                )
            }

            /*
             * Aquí incorporaremos posteriormente
             * la sección de grabaciones de voz.
             */
        }
    }
}

/*
 * COMPONENTE REUTILIZABLE PARA ETIQUETAS
 */

@Composable
private fun TaskDetailBadge(
    text: String,
    contentColor: Color,
    backgroundColor: Color
) {

    Surface(

        shape = RoundedCornerShape(10.dp),

        color = backgroundColor,

        contentColor = contentColor
    ) {

        Text(

            text = text,

            modifier = Modifier.padding(
                horizontal = 10.dp,
                vertical = 6.dp
            ),

            style = MaterialTheme.typography.labelMedium,

            fontWeight = FontWeight.Medium
        )
    }
}

/*
 * FILA REUTILIZABLE DE INFORMACIÓN
 */

@Composable
private fun TaskDetailInformationRow(
    symbol: String,
    label: String,
    value: String
) {

    val colors = MaterialTheme.colorScheme

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(12.dp),

        verticalAlignment =
            Alignment.CenterVertically
    ) {

        Surface(

            shape = RoundedCornerShape(12.dp),

            color = colors.primaryContainer
        ) {

            Text(

                text = symbol,

                modifier = Modifier.padding(10.dp),

                style =
                    MaterialTheme.typography.titleLarge,

                color = colors.onPrimaryContainer
            )
        }

        Column(

            modifier = Modifier.weight(1f),

            verticalArrangement =
                Arrangement.spacedBy(4.dp)
        ) {

            Text(

                text = label,

                style =
                    MaterialTheme.typography.bodySmall,

                color = colors.onSurfaceVariant
            )

            Text(

                text = value,

                style =
                    MaterialTheme.typography.bodyLarge,

                fontWeight = FontWeight.Medium,

                color = colors.onSurface
            )
        }
    }
}

/*
 * TARJETA DE NOTAS ADICIONALES
 */

@Composable
private fun TaskDetailNotesCard(
    notes: String,
    onEditClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(20.dp),

        colors = CardDefaults.cardColors(
            containerColor = colors.surface
        ),

        border = BorderStroke(
            width = 1.dp,
            color = colors.outline.copy(alpha = 0.25f)
        )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),

            verticalArrangement =
                Arrangement.spacedBy(12.dp)
        ) {

            if (notes.isBlank()) {

                /*
                 * TAREA SIN NOTAS
                 */

                Text(

                    text = "Todavía no hay notas adicionales.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = colors.onSurfaceVariant
                )

                TextButton(
                    onClick = onEditClick
                ) {

                    Text("＋ Agregar notas")
                }

            } else {

                /*
                 * PERMITIR SELECCIONAR Y COPIAR LAS NOTAS
                 */

                SelectionContainer {

                    Text(

                        text = notes,

                        modifier = Modifier.fillMaxWidth(),

                        style =
                            MaterialTheme.typography.bodyLarge,

                        color = colors.onSurface
                    )
                }

                HorizontalDivider(
                    color = colors.outline.copy(alpha = 0.2f)
                )

                Text(

                    text = "${notes.length} caracteres",

                    modifier = Modifier.align(Alignment.End),

                    style =
                        MaterialTheme.typography.labelSmall,

                    color = colors.onSurfaceVariant
                )

                TextButton(

                    onClick = onEditClick,

                    modifier = Modifier.align(Alignment.End)
                ) {

                    Text("Editar notas")
                }
            }
        }
    }
}