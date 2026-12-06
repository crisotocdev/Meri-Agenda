package com.cris.meriagenda.ui.screens

import androidx.compose.runtime.Composable
import com.cris.meriagenda.data.model.Task

@Composable
fun EditTaskScreen(
    task: Task,
    onBack: () -> Unit,
    onSave: (Task) -> Unit
) {

    TaskFormScreen(
        initialDate = task.dueDate,
        task = task,
        onBack = onBack,
        onSave = onSave
    )
}