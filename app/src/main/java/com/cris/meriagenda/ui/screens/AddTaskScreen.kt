package com.cris.meriagenda.ui.screens

import androidx.compose.runtime.Composable
import com.cris.meriagenda.data.model.Task
import java.time.LocalDate

@Composable
fun AddTaskScreen(
    initialDate: LocalDate = LocalDate.now(),
    onBack: () -> Unit,
    onSave: (Task) -> Unit
) {

    TaskFormScreen(
        initialDate = initialDate,
        task = null,
        onBack = onBack,
        onSave = onSave
    )
}