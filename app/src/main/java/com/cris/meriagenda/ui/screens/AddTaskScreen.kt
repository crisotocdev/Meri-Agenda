package com.cris.meriagenda.ui.screens

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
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
import java.time.LocalDate
import java.time.LocalTime
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import androidx.compose.material3.AlertDialog

/*
 * MERI AGENDA
 * Formulario de creación de tareas
 */

@Composable
fun AddTaskScreen(
    initialDate: LocalDate = LocalDate.now(),
    onBack: () -> Unit,
    onSave: (Task) -> Unit
) {

    val context = LocalContext.current

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    /*
     * ESTADOS DEL FORMULARIO
     */

    var title by rememberSaveable {
        mutableStateOf("")
    }

    var category by rememberSaveable {
        mutableStateOf(TaskCategory.COLEGIO)
    }

    var priority by rememberSaveable {
        mutableStateOf(TaskPriority.NORMAL)
    }

    var recurrence by rememberSaveable {
        mutableStateOf(TaskRecurrence.NINGUNA)
    }

    var dueDateText by rememberSaveable(
        initialDate.toString()
    ) {
        mutableStateOf(initialDate.toString())
    }

    var dueTimeText by rememberSaveable {
        mutableStateOf<String?>(null)
    }

    var showPastReminderWarning by rememberSaveable {
        mutableStateOf(false)
    }

    val dueDate =
        LocalDate.parse(dueDateText)

    val dueTime =
        dueTimeText?.let {
            LocalTime.parse(it)
        }

    val dateFormatter =
        DateTimeFormatter.ofPattern("dd/MM/yyyy")

    val timeFormatter =
        DateTimeFormatter.ofPattern("HH:mm")

    val isPastReminder = dueTime?.let { time ->

        !LocalDateTime.of(dueDate, time)
            .isAfter(LocalDateTime.now())

    } ?: false

    fun updateSchedule(
        date: LocalDate,
        time: LocalTime?
    ) {

        dueDateText = date.toString()

        dueTimeText = time?.toString()

        showPastReminderWarning = time?.let {

            !LocalDateTime.of(date, it)
                .isAfter(LocalDateTime.now())

        } ?: false
    }

    /*
     * COLORES DE CATEGORÍAS
     */

    val schoolColor = if (isDark) {
        Color(0xFFBBDDF8)
    } else {
        MeriSchool
    }

    val schoolBackground = if (isDark) {
        Color(0xFF263C50)
    } else {
        MeriSchoolContainer
    }

    val universityColor = if (isDark) {
        Color(0xFFFFD8E8)
    } else {
        MeriUniversity
    }

    val universityBackground = if (isDark) {
        Color(0xFF703650)
    } else {
        MeriUniversityContainer
    }

    /*
     * COLORES DE PRIORIDADES
     */

    val normalColor = if (isDark) {
        MeriDarkPriorityNormal
    } else {
        MeriPriorityNormal
    }

    val importantColor = if (isDark) {
        MeriDarkPriorityImportant
    } else {
        MeriPriorityImportant
    }

    val urgentColor = if (isDark) {
        MeriDarkPriorityUrgent
    } else {
        MeriPriorityUrgent
    }

    if (showPastReminderWarning) {

        AlertDialog(

            onDismissRequest = {
                showPastReminderWarning = false
            },

            icon = {

                Text(
                    text = "⚠",
                    style = MaterialTheme.typography.headlineLarge,
                    color = colors.error
                )
            },

            title = {

                Text("La hora ya pasó")
            },

            text = {

                Text(
                    "La fecha y hora seleccionadas son " +
                            "anteriores al momento actual.\n\n" +
                            "Puedes guardar la tarea, pero no " +
                            "recibirás un recordatorio para esa hora."
                )
            },

            confirmButton = {

                TextButton(
                    onClick = {

                        showPastReminderWarning = false
                    }
                ) {

                    Text("Entendido")
                }
            }
        )
    }

    /*
     * CONTENEDOR PRINCIPAL
     */

    Surface(
        modifier = Modifier.fillMaxSize(),
        color = colors.background
    ) {

        Column(
            modifier = Modifier
                .fillMaxSize()
                .imePadding()
        ) {

            /*
             * FORMULARIO DESPLAZABLE
             */

            Column(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(
                        rememberScrollState()
                    )
                    .padding(
                        horizontal = 20.dp,
                        vertical = 12.dp
                    ),

                verticalArrangement =
                    Arrangement.spacedBy(18.dp)
            ) {

                /*
                 * ENCABEZADO
                 */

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
                        text = "Nueva tarea",

                        style =
                            MaterialTheme.typography.headlineLarge,

                        color = colors.onBackground
                    )

                    Text(
                        text =
                            "Un pequeño paso para organizar tu día.",

                        style =
                            MaterialTheme.typography.bodyMedium,

                        color =
                            colors.onSurfaceVariant
                    )
                }

                /*
                 * NOMBRE DE LA TAREA
                 */

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    AddTaskSectionTitle(
                        text = "¿Qué tienes que hacer?"
                    )

                    OutlinedTextField(

                        value = title,

                        onValueChange = {
                            title = it
                        },

                        modifier = Modifier.fillMaxWidth(),

                        placeholder = {
                            Text(
                                "Ej. Preparar sesión de Matemática"
                            )
                        },

                        label = {
                            Text("Nombre de la tarea")
                        },

                        minLines = 2,

                        maxLines = 4,

                        shape = RoundedCornerShape(16.dp),

                        textStyle =
                            MaterialTheme.typography.bodyLarge
                    )
                }

                /*
                 * CATEGORÍAS
                 */

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    AddTaskSectionTitle(
                        text = "Categoría"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp)
                    ) {

                        AddTaskOptionCard(

                            modifier = Modifier.weight(1f),

                            title = "Colegio",

                            symbol = "🏫",

                            selected =
                                category == TaskCategory.COLEGIO,

                            accentColor = schoolColor,

                            selectedBackground =
                                schoolBackground,

                            onClick = {

                                category =
                                    TaskCategory.COLEGIO
                            }
                        )

                        AddTaskOptionCard(

                            modifier = Modifier.weight(1f),

                            title = "Universidad",

                            symbol = "🎓",

                            selected =
                                category ==
                                        TaskCategory.UNIVERSIDAD,

                            accentColor = universityColor,

                            selectedBackground =
                                universityBackground,

                            onClick = {

                                category =
                                    TaskCategory.UNIVERSIDAD
                            }
                        )
                    }
                }

                /*
                 * FECHA Y HORA
                 */

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    AddTaskSectionTitle(
                        text = "Fecha y hora"
                    )

                    Card(

                        modifier = Modifier.fillMaxWidth(),

                        shape = RoundedCornerShape(20.dp),

                        colors = CardDefaults.cardColors(
                            containerColor = colors.surface
                        ),

                        border = BorderStroke(
                            1.dp,
                            colors.outline.copy(alpha = 0.25f)
                        )
                    ) {

                        Column(
                            modifier = Modifier.padding(16.dp),

                            verticalArrangement =
                                Arrangement.spacedBy(10.dp)
                        ) {

                            /*
                             * SELECTOR DE FECHA
                             */

                            Text(
                                text = "Fecha de la tarea",

                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            OutlinedButton(

                                onClick = {

                                    DatePickerDialog(
                                        context,

                                        { _, year, month, day ->

                                            updateSchedule(
                                                date = LocalDate.of(
                                                    year,
                                                    month + 1,
                                                    day
                                                ),
                                                time = dueTime
                                            )
                                        },

                                        dueDate.year,

                                        dueDate.monthValue - 1,

                                        dueDate.dayOfMonth

                                    ).show()
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(12.dp)
                            ) {

                                Text(

                                    text =
                                        if (dueDate == LocalDate.now()) {

                                            "Hoy · ${
                                                dueDate.format(
                                                    dateFormatter
                                                )
                                            }"

                                        } else {

                                            dueDate.format(
                                                dateFormatter
                                            )
                                        }
                                )
                            }

                            HorizontalDivider(
                                color = colors.outline.copy(
                                    alpha = 0.2f
                                )
                            )

                            /*
                             * SELECTOR DE HORA
                             */

                            Text(
                                text = "Hora del recordatorio",

                                style =
                                    MaterialTheme.typography.titleMedium
                            )

                            OutlinedButton(

                                onClick = {

                                    val initialTime =
                                        dueTime ?: LocalTime.now()

                                    TimePickerDialog(
                                        context,

                                        { _, hour, minute ->

                                            updateSchedule(
                                                date = dueDate,
                                                time = LocalTime.of(
                                                    hour,
                                                    minute
                                                )
                                            )
                                        },

                                        initialTime.hour,

                                        initialTime.minute,

                                        true

                                    ).show()
                                },

                                modifier =
                                    Modifier.fillMaxWidth(),

                                shape = RoundedCornerShape(12.dp)
                            ) {

                                Text(
                                    text =
                                        dueTime?.format(
                                            timeFormatter
                                        ) ?: "Seleccionar hora"
                                )
                            }

                            if (dueTime != null) {

                                TextButton(

                                    onClick = {
                                        dueTimeText = null
                                    },

                                    modifier =
                                        Modifier.align(
                                            Alignment.End
                                        )
                                ) {

                                    Text("Quitar hora")
                                }
                            }

                            /*
                             * INFORMACIÓN DEL RECORDATORIO
                             */

                            Text(

                                text = when {

                                    dueTime == null ->

                                        "La hora es opcional. Puedes guardar la tarea sin recordatorio."

                                    isPastReminder ->

                                        "La fecha y hora seleccionadas ya pasaron. La tarea se guardará, pero no tendrá una alarma futura."

                                    else ->

                                        "Meri Agenda programará un recordatorio para esta fecha y hora si los permisos están activados."
                                },

                                style =
                                    MaterialTheme.typography.bodySmall,

                                color = if (isPastReminder) {

                                    colors.error

                                } else {

                                    colors.onSurfaceVariant
                                }
                            )
                        }
                    }
                }

                /*
                 * PRIORIDADES
                 */

                Column(
                    verticalArrangement =
                        Arrangement.spacedBy(10.dp)
                ) {

                    AddTaskSectionTitle(
                        text = "Prioridad"
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .selectableGroup(),

                        horizontalArrangement =
                            Arrangement.spacedBy(8.dp)
                    ) {

                        AddTaskOptionCard(

                            modifier = Modifier.weight(1f),

                            title = "Normal",

                            symbol = "●",

                            selected =
                                priority == TaskPriority.NORMAL,

                            accentColor = normalColor,

                            selectedBackground =
                                normalColor.copy(alpha = 0.12f),

                            compact = true,

                            onClick = {

                                priority = TaskPriority.NORMAL
                            }
                        )

                        AddTaskOptionCard(

                            modifier = Modifier.weight(1f),

                            title = "Importante",

                            symbol = "★",

                            selected =
                                priority ==
                                        TaskPriority.IMPORTANTE,

                            accentColor = importantColor,

                            selectedBackground =
                                importantColor.copy(alpha = 0.12f),

                            compact = true,

                            onClick = {

                                priority =
                                    TaskPriority.IMPORTANTE
                            }
                        )

                        AddTaskOptionCard(

                            modifier = Modifier.weight(1f),

                            title = "Urgente",

                            symbol = "⚠",

                            selected =
                                priority ==
                                        TaskPriority.URGENTE,

                            accentColor = urgentColor,

                            selectedBackground =
                                urgentColor.copy(alpha = 0.12f),

                            compact = true,

                            onClick = {

                                priority =
                                    TaskPriority.URGENTE
                            }
                        )
                    }

                    Text(

                        text = when (priority) {

                            TaskPriority.NORMAL ->

                                "Una tarea que puedes realizar a tu ritmo."

                            TaskPriority.IMPORTANTE ->

                                "Una tarea que necesita especial atención."

                            TaskPriority.URGENTE ->

                                "Una tarea que requiere atención prioritaria."
                        },

                        style =
                            MaterialTheme.typography.bodySmall,

                        color =
                            colors.onSurfaceVariant
                    )
                }

                /*
                 * REPETICIÓN DE TAREAS
                 */

                Card(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(20.dp),

                    colors = CardDefaults.cardColors(
                        containerColor = colors.surface
                    ),

                    border = BorderStroke(
                        1.dp,
                        colors.outline.copy(alpha = 0.25f)
                    )
                ) {

                    Column(
                        modifier = Modifier.padding(16.dp)
                    ) {

                        TaskRecurrenceSelector(

                            recurrence = recurrence,

                            onRecurrenceChange = {

                                recurrence = it
                            }
                        )
                    }
                }

                Spacer(
                    modifier = Modifier.height(8.dp)
                )

            } // FIN DEL FORMULARIO DESPLAZABLE

            /*
             * BOTÓN FIJO DE GUARDADO
             */

            HorizontalDivider(
                color = colors.outline.copy(
                    alpha = 0.2f
                )
            )

            Surface(

                modifier = Modifier.fillMaxWidth(),

                color = colors.surface,

                tonalElevation = 0.dp
            ) {

                Column(

                    modifier = Modifier.padding(
                        horizontal = 20.dp,
                        vertical = 14.dp
                    ),

                    verticalArrangement =
                        Arrangement.spacedBy(8.dp)
                ) {

                    if (title.isBlank()) {

                        Text(

                            text =
                                "Escribe el nombre de la tarea para continuar.",

                            style =
                                MaterialTheme.typography.bodySmall,

                            color =
                                colors.onSurfaceVariant
                        )
                    }

                    Button(

                        onClick = {

                            onSave(
                                Task(
                                    title = title.trim(),
                                    category = category,
                                    dueDate = dueDate,
                                    dueTime = dueTime,
                                    priority = priority,
                                    recurrence = recurrence
                                )
                            )
                        },

                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 54.dp),

                        enabled = title.isNotBlank(),

                        shape = RoundedCornerShape(16.dp)
                    ) {

                        Text(

                            text = "✓ Guardar tarea",

                            style =
                                MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }
        }
    }
}

/*
 * TÍTULO DE CADA SECCIÓN
 */

@Composable
private fun AddTaskSectionTitle(
    text: String
) {

    Text(

        text = text,

        style =
            MaterialTheme.typography.titleMedium,

        fontWeight = FontWeight.SemiBold,

        color =
            MaterialTheme.colorScheme.onBackground
    )
}

/*
 * TARJETA SELECCIONABLE
 *
 * Reutilizada para categorías y prioridades.
 */

@Composable
private fun AddTaskOptionCard(
    modifier: Modifier = Modifier,
    title: String,
    symbol: String,
    selected: Boolean,
    accentColor: Color,
    selectedBackground: Color,
    compact: Boolean = false,
    onClick: () -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val shape = RoundedCornerShape(16.dp)

    Surface(

        modifier = modifier
            .clip(shape)
            .selectable(
                selected = selected,
                onClick = onClick,
                role = Role.RadioButton
            ),

        shape = shape,

        color = if (selected) {

            selectedBackground

        } else {

            colors.surface
        },

        border = BorderStroke(

            width = if (selected) {
                2.dp
            } else {
                1.dp
            },

            color = if (selected) {

                accentColor

            } else {

                colors.outline.copy(alpha = 0.3f)
            }
        )
    ) {

        Column(

            modifier = Modifier
                .fillMaxWidth()
                .heightIn(
                    min = if (compact) 88.dp else 100.dp
                )
                .padding(
                    horizontal = if (compact) 6.dp else 12.dp,
                    vertical = 12.dp
                ),

            horizontalAlignment =
                if (compact) {
                    Alignment.CenterHorizontally
                } else {
                    Alignment.Start
                },

            verticalArrangement =
                Arrangement.spacedBy(6.dp)
        ) {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically,

                horizontalArrangement =
                    if (compact) {
                        Arrangement.Center
                    } else {
                        Arrangement.Start
                    }
            ) {

                Text(

                    text = symbol,

                    style =
                        MaterialTheme.typography.headlineSmall,

                    color = accentColor
                )

                if (!compact) {

                    Spacer(
                        modifier = Modifier.weight(1f)
                    )

                    if (selected) {

                        Text(
                            text = "✓",
                            color = accentColor,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }

            Text(

                text = title,

                style = if (compact) {

                    MaterialTheme.typography.labelSmall

                } else {

                    MaterialTheme.typography.titleMedium
                },

                fontWeight =
                    if (selected) {
                        FontWeight.Bold
                    } else {
                        FontWeight.Medium
                    },

                color = accentColor,

                textAlign =
                    if (compact) {

                        androidx.compose.ui.text.style.TextAlign.Center

                    } else {

                        androidx.compose.ui.text.style.TextAlign.Start
                    }
            )
        }
    }
}