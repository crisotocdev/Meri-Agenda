package com.cris.meriagenda.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.height
import androidx.compose.material3.FilterChip
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.cris.meriagenda.data.model.TaskRecurrence

@Composable
fun TaskRecurrenceSelector(
    recurrence: TaskRecurrence,
    onRecurrenceChange: (TaskRecurrence) -> Unit
) {

    Column {

        Text(
            text = "Repetición",
            fontWeight = FontWeight.Bold
        )

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = recurrence == TaskRecurrence.NINGUNA,
                onClick = {
                    onRecurrenceChange(TaskRecurrence.NINGUNA)
                },
                label = {
                    Text("No repetir")
                }
            )

            FilterChip(
                selected = recurrence == TaskRecurrence.DIARIA,
                onClick = {
                    onRecurrenceChange(TaskRecurrence.DIARIA)
                },
                label = {
                    Text("Diariamente")
                }
            )
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {

            FilterChip(
                selected = recurrence == TaskRecurrence.SEMANAL,
                onClick = {
                    onRecurrenceChange(TaskRecurrence.SEMANAL)
                },
                label = {
                    Text("Semanalmente")
                }
            )

            FilterChip(
                selected = recurrence == TaskRecurrence.MENSUAL,
                onClick = {
                    onRecurrenceChange(TaskRecurrence.MENSUAL)
                },
                label = {
                    Text("Mensualmente")
                }
            )
        }

        Spacer(
            modifier = Modifier.height(6.dp)
        )

        Text(
            text = when (recurrence) {

                TaskRecurrence.NINGUNA ->
                    "Tarea de una sola vez."

                TaskRecurrence.DIARIA ->
                    "Repetición cada día."

                TaskRecurrence.SEMANAL ->
                    "Repetición cada semana."

                TaskRecurrence.MENSUAL ->
                    "Repetición cada mes."
            },

            style = MaterialTheme.typography.bodySmall,

            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}