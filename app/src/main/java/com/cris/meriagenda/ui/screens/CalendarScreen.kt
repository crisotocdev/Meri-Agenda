package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.R
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.TaskCategory
import com.cris.meriagenda.ui.theme.MeriSchool
import com.cris.meriagenda.ui.theme.MeriUniversity
import java.time.LocalDate
import java.time.LocalTime
import java.time.YearMonth
import java.time.format.DateTimeFormatter
import java.util.Locale

/*
 * MERI AGENDA
 * Pantalla de calendario mensual
 */

@Composable
fun CalendarScreen(
    tasks: List<Task>,
    onTaskChecked: (Task, Boolean) -> Unit,
    onAddTaskClick: (LocalDate) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val today = LocalDate.now()

    val locale = Locale.forLanguageTag("es-PE")

    /*
     * ESTADO DE LA FECHA SELECCIONADA
     */

    var selectedDateText by rememberSaveable {

        mutableStateOf(today.toString())
    }

    val selectedDate =
        LocalDate.parse(selectedDateText)

    val currentMonth =
        YearMonth.from(selectedDate)

    /*
     * AGRUPAR TAREAS POR FECHA
     */

    val tasksByDate = tasks.groupBy {

        it.dueDate
    }

    val selectedDateTasks =
        tasksByDate[selectedDate]
            .orEmpty()
            .sortedBy {

                it.dueTime ?: LocalTime.MAX
            }

    val pendingCount = selectedDateTasks.count {

        !it.isCompleted
    }

    val completedCount = selectedDateTasks.count {

        it.isCompleted
    }

    /*
     * COLORES DE CATEGORÍAS
     */

    val isDark =
        colors.background.luminance() < 0.5f

    val schoolColor = if (isDark) {

        Color(0xFFBBDDF8)

    } else {

        MeriSchool
    }

    val universityColor = if (isDark) {

        Color(0xFFF0A9DC)

    } else {

        MeriUniversity
    }

    /*
     * FORMATO DE LA FECHA SELECCIONADA
     */

    val selectedDateFormatter =
        DateTimeFormatter.ofPattern(
            "d 'de' MMMM",
            locale
        )

    val selectedDateTitle =
        selectedDate.format(selectedDateFormatter)

    /*
     * INTERFAZ PRINCIPAL
     */

    LazyColumn(

        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),

        contentPadding = PaddingValues(
            start = 20.dp,
            end = 20.dp,
            top = 20.dp,
            bottom = 24.dp
        ),

        verticalArrangement =
            Arrangement.spacedBy(14.dp)

    ) {

        /*
         * ENCABEZADO
         */

        item(key = "calendar_header") {

            Column(
                verticalArrangement =
                    Arrangement.spacedBy(4.dp)
            ) {

                Text(
                    text = "Mi calendario",

                    style =
                        MaterialTheme.typography.headlineLarge,

                    color = colors.onBackground
                )

                Text(
                    text =
                        "Organiza tus días con tranquilidad.",

                    style =
                        MaterialTheme.typography.bodyMedium,

                    color = colors.onSurfaceVariant
                )
            }
        }

        /*
         * CALENDARIO MENSUAL
         */

        item(key = "monthly_calendar") {

            MonthlyCalendarCard(

                currentMonth = currentMonth,

                selectedDate = selectedDate,

                today = today,

                tasksByDate = tasksByDate,

                schoolColor = schoolColor,

                universityColor = universityColor,

                onPreviousMonth = {

                    selectedDateText =
                        currentMonth
                            .minusMonths(1)
                            .atDay(1)
                            .toString()
                },

                onNextMonth = {

                    selectedDateText =
                        currentMonth
                            .plusMonths(1)
                            .atDay(1)
                            .toString()
                },

                onDateSelected = { date ->

                    selectedDateText =
                        date.toString()
                }
            )
        }

        /*
         * INFORMACIÓN DEL DÍA SELECCIONADO
         */

        item(key = "selected_date_header") {

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                Column(

                    modifier = Modifier.weight(1f),

                    verticalArrangement =
                        Arrangement.spacedBy(4.dp)
                ) {

                    Text(

                        text = when {

                            selectedDate == today ->
                                "Hoy, $selectedDateTitle"

                            selectedDate == today.plusDays(1) ->
                                "Mañana, $selectedDateTitle"

                            else ->
                                selectedDateTitle
                        },

                        style =
                            MaterialTheme.typography.titleLarge,

                        color = colors.onBackground
                    )

                    Text(

                        text =
                            if (selectedDateTasks.size == 1) {

                                "1 tarea programada"

                            } else {

                                "${selectedDateTasks.size} tareas programadas"
                            },

                        style =
                            MaterialTheme.typography.bodySmall,

                        color = colors.onSurfaceVariant
                    )
                }

                TextButton(
                    onClick = {

                        selectedDateText =
                            LocalDate.now().toString()
                    }
                ) {

                    Text(
                        text = "Ir a hoy",
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        /*
         * RESUMEN DEL DÍA
         */

        if (selectedDateTasks.isNotEmpty()) {

            item(key = "daily_summary") {

                Surface(

                    modifier = Modifier.fillMaxWidth(),

                    shape = RoundedCornerShape(12.dp),

                    color = colors.surfaceVariant

                ) {

                    Row(

                        modifier = Modifier.padding(12.dp),

                        horizontalArrangement =
                            Arrangement.spacedBy(12.dp),

                        verticalAlignment =
                            Alignment.CenterVertically

                    ) {

                        Text(

                            text =
                                "$pendingCount pendientes",

                            modifier = Modifier.weight(1f),

                            style =
                                MaterialTheme.typography.labelMedium,

                            color = colors.onSurfaceVariant
                        )

                        Text(

                            text =
                                "$completedCount completadas",

                            modifier = Modifier.weight(1f),

                            style =
                                MaterialTheme.typography.labelMedium,

                            color = colors.primary,

                            textAlign = TextAlign.End
                        )
                    }
                }
            }
        }

        /*
         * CREAR TAREA PARA LA FECHA SELECCIONADA
         */

        item(key = "add_task") {

            Button(

                onClick = {

                    onAddTaskClick(selectedDate)
                },

                modifier = Modifier.fillMaxWidth(),

                shape = RoundedCornerShape(14.dp),

                contentPadding = PaddingValues(
                    horizontal = 16.dp,
                    vertical = 14.dp
                )

            ) {

                Text(
                    text = "＋ Nueva tarea para esta fecha",

                    style =
                        MaterialTheme.typography.labelLarge
                )
            }
        }

        /*
         * TAREAS DEL DÍA SELECCIONADO
         */

        if (selectedDateTasks.isEmpty()) {

            item(key = "empty_calendar") {

                CalendarEmptyState()
            }

        } else {

            items(

                items = selectedDateTasks,

                key = { task -> task.id }

            ) { task ->

                TaskCard(

                    task = task,

                    onCheckedChange = { checked ->

                        onTaskChecked(
                            task,
                            checked
                        )
                    }
                )
            }
        }
    }
}

/*
 * TARJETA DEL CALENDARIO MENSUAL
 */

@Composable
private fun MonthlyCalendarCard(
    currentMonth: YearMonth,
    selectedDate: LocalDate,
    today: LocalDate,
    tasksByDate: Map<LocalDate, List<Task>>,
    schoolColor: Color,
    universityColor: Color,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onDateSelected: (LocalDate) -> Unit
) {

    val colors = MaterialTheme.colorScheme

    val locale = Locale.forLanguageTag("es-PE")

    val monthFormatter =
        DateTimeFormatter.ofPattern(
            "MMMM yyyy",
            locale
        )

    val monthTitle =
        currentMonth
            .atDay(1)
            .format(monthFormatter)
            .replaceFirstChar {

                it.titlecase(locale)
            }

    val calendarCells =
        buildCalendarCells(currentMonth)

    Card(

        modifier = Modifier.fillMaxWidth(),

        shape = RoundedCornerShape(24.dp),

        colors = CardDefaults.cardColors(

            containerColor = colors.surface,

            contentColor = colors.onSurface
        ),

        border = BorderStroke(
            width = 1.dp,

            color =
                colors.outline.copy(alpha = 0.25f)
        ),

        elevation = CardDefaults.cardElevation(
            defaultElevation = 1.dp
        )

    ) {

        Column(

            modifier = Modifier.padding(12.dp),

            verticalArrangement =
                Arrangement.spacedBy(6.dp)

        ) {

            /*
             * NAVEGACIÓN ENTRE MESES
             */

            Row(

                modifier = Modifier.fillMaxWidth(),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                IconButton(

                    onClick = onPreviousMonth,

                    modifier = Modifier.semantics {

                        contentDescription = "Mes anterior"
                    }

                ) {

                    Text(

                        text = "‹",

                        style =
                            MaterialTheme.typography.headlineLarge,

                        color = colors.primary
                    )
                }

                Text(

                    text = monthTitle,

                    modifier = Modifier.weight(1f),

                    style =
                        MaterialTheme.typography.titleLarge,

                    color = colors.onSurface,

                    textAlign = TextAlign.Center
                )

                IconButton(

                    onClick = onNextMonth,

                    modifier = Modifier.semantics {

                        contentDescription = "Mes siguiente"
                    }

                ) {

                    Text(

                        text = "›",

                        style =
                            MaterialTheme.typography.headlineLarge,

                        color = colors.primary
                    )
                }
            }

            /*
             * DÍAS DE LA SEMANA
             */

            WeekHeader()

            /*
             * CUADRÍCULA DEL MES
             */

            calendarCells
                .chunked(7)
                .forEach { week ->

                    Row(

                        modifier = Modifier.fillMaxWidth(),

                        horizontalArrangement =
                            Arrangement.spacedBy(3.dp)

                    ) {

                        week.forEach { date ->

                            if (date == null) {

                                Spacer(
                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                )

                            } else {

                                CalendarDay(

                                    date = date,

                                    tasks =
                                        tasksByDate[date].orEmpty(),

                                    isToday =
                                        date == today,

                                    isSelected =
                                        date == selectedDate,

                                    schoolColor = schoolColor,

                                    universityColor =
                                        universityColor,

                                    onClick = {

                                        onDateSelected(date)
                                    },

                                    modifier = Modifier
                                        .weight(1f)
                                        .height(46.dp)
                                )
                            }
                        }
                    }
                }

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            HorizontalDivider(

                color =
                    colors.outline.copy(alpha = 0.2f)
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            /*
             * LEYENDA DE CATEGORÍAS
             */

            CalendarLegend(
                schoolColor = schoolColor,
                universityColor = universityColor
            )
        }
    }
}

/*
 * ENCABEZADO DE LOS DÍAS DE LA SEMANA
 */

@Composable
private fun WeekHeader() {

    val colors = MaterialTheme.colorScheme

    val days = listOf(
        "Lun",
        "Mar",
        "Mié",
        "Jue",
        "Vie",
        "Sáb",
        "Dom"
    )

    Row(

        modifier = Modifier.fillMaxWidth(),

        horizontalArrangement =
            Arrangement.spacedBy(3.dp)

    ) {

        days.forEach { day ->

            Text(

                text = day,

                modifier = Modifier.weight(1f),

                style =
                    MaterialTheme.typography.labelSmall,

                fontWeight = FontWeight.SemiBold,

                color = colors.onSurfaceVariant,

                textAlign = TextAlign.Center
            )
        }
    }
}

/*
 * COMPONENTE INDIVIDUAL DE CADA DÍA
 */

@Composable
private fun CalendarDay(
    date: LocalDate,
    tasks: List<Task>,
    isToday: Boolean,
    isSelected: Boolean,
    schoolColor: Color,
    universityColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {

    val colors = MaterialTheme.colorScheme

    val isDark =
        colors.background.luminance() < 0.5f

    /*
     * DETECTAR CATEGORÍAS
     */

    val hasSchoolTasks = tasks.any {

        it.category == TaskCategory.COLEGIO
    }

    val hasUniversityTasks = tasks.any {

        it.category == TaskCategory.UNIVERSIDAD
    }

    /*
     * APARIENCIA DEL DÍA
     */

    val containerColor = when {

        isSelected -> colors.primary

        isToday -> colors.primaryContainer

        else -> colors.surface
    }

    val textColor = when {

        isSelected -> colors.onPrimary

        isToday -> colors.onPrimaryContainer

        else -> colors.onSurface
    }

    val border = if (isToday && !isSelected) {

        BorderStroke(
            width = 1.dp,
            color = colors.primary
        )

    } else {

        null
    }

    /*
     * COLORES CONTRASTANTES PARA LOS INDICADORES
     */

    val schoolDotColor = if (isSelected) {

        if (isDark) {
            Color(0xFF315D83)
        } else {
            Color(0xFFA8D9FF)
        }

    } else {

        schoolColor
    }

    val universityDotColor = if (isSelected) {

        if (isDark) {
            Color(0xFF8D4680)
        } else {
            Color(0xFFFFC6E6)
        }

    } else {

        universityColor
    }

    Surface(

        modifier = modifier
            .clickable(
                role = Role.Button,
                onClick = onClick
            )
            .semantics {

                selected = isSelected
            },

        shape = RoundedCornerShape(12.dp),

        color = containerColor,

        contentColor = textColor,

        border = border

    ) {

        Column(

            modifier = Modifier
                .fillMaxSize()
                .padding(3.dp),

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.Center

        ) {

            Text(

                text = date.dayOfMonth.toString(),

                style =
                    MaterialTheme.typography.bodyMedium,

                fontWeight =
                    if (isSelected || isToday) {

                        FontWeight.Bold

                    } else {

                        FontWeight.Normal
                    },

                color = textColor
            )

            Spacer(
                modifier = Modifier.height(4.dp)
            )

            /*
             * INDICADORES DE CATEGORÍAS
             */

            Row(

                modifier = Modifier.height(6.dp),

                horizontalArrangement =
                    Arrangement.spacedBy(3.dp),

                verticalAlignment =
                    Alignment.CenterVertically

            ) {

                if (hasSchoolTasks) {

                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                schoolDotColor,
                                CircleShape
                            )
                    )
                }

                if (hasUniversityTasks) {

                    Box(
                        modifier = Modifier
                            .size(6.dp)
                            .background(
                                universityDotColor,
                                CircleShape
                            )
                    )
                }
            }
        }
    }
}

/*
 * LEYENDA DEL CALENDARIO
 */

@Composable
private fun CalendarLegend(
    schoolColor: Color,
    universityColor: Color
) {

    Row(

        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),

        horizontalArrangement =
            Arrangement.SpaceEvenly,

        verticalAlignment =
            Alignment.CenterVertically

    ) {

        LegendItem(
            label = "Colegio",
            color = schoolColor
        )

        LegendItem(
            label = "Universidad",
            color = universityColor
        )
    }
}

@Composable
private fun LegendItem(
    label: String,
    color: Color
) {

    Row(

        verticalAlignment =
            Alignment.CenterVertically,

        horizontalArrangement =
            Arrangement.spacedBy(6.dp)

    ) {

        Box(

            modifier = Modifier
                .size(8.dp)
                .background(
                    color,
                    CircleShape
                )
        )

        Text(

            text = label,

            style =
                MaterialTheme.typography.labelMedium,

            color =
                MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

/*
 * ESTADO VACÍO DEL CALENDARIO
 */

@Composable
private fun CalendarEmptyState() {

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

            horizontalAlignment =
                Alignment.CenterHorizontally,

            verticalArrangement =
                Arrangement.spacedBy(10.dp)

        ) {

            Icon(

                painter = painterResource(
                    id = R.drawable.ic_nav_calendar
                ),

                contentDescription = null,

                modifier = Modifier.size(40.dp),

                tint = colors.primary
            )

            Text(

                text = "Un día tranquilo",

                style =
                    MaterialTheme.typography.titleMedium,

                color = colors.onSurface
            )

            Text(

                text =
                    "No tienes tareas programadas para esta fecha.",

                style =
                    MaterialTheme.typography.bodyMedium,

                color = colors.onSurfaceVariant,

                textAlign = TextAlign.Center
            )
        }
    }
}

/*
 * GENERAR LAS CELDAS DEL MES
 *
 * Lunes = 1
 * Domingo = 7
 */

private fun buildCalendarCells(
    month: YearMonth
): List<LocalDate?> {

    val firstDay = month.atDay(1)

    val startOffset =
        firstDay.dayOfWeek.value - 1

    val daysInMonth =
        month.lengthOfMonth()

    val requiredCells =
        startOffset + daysInMonth

    val totalCells =
        ((requiredCells + 6) / 7) * 7

    return List(totalCells) { index ->

        val day =
            index - startOffset + 1

        if (day in 1..daysInMonth) {

            month.atDay(day)

        } else {

            null
        }
    }
}