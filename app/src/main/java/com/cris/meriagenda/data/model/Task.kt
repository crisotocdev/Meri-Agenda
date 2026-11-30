package com.cris.meriagenda.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.LocalTime
import androidx.room.ColumnInfo

enum class TaskCategory {
    COLEGIO,
    UNIVERSIDAD
}

enum class TaskPriority {
    NORMAL,
    IMPORTANTE,
    URGENTE
}

enum class TaskRecurrence {
    NINGUNA,
    DIARIA,
    SEMANAL,
    MENSUAL
}

@Entity(tableName = "tasks")
data class Task(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val title: String,
    val category: TaskCategory,
    val dueDate: LocalDate,
    val dueTime: LocalTime? = null,
    val priority: TaskPriority = TaskPriority.NORMAL,
    val isCompleted: Boolean = false,

    @ColumnInfo(defaultValue = "'NINGUNA'")
    val recurrence: TaskRecurrence = TaskRecurrence.NINGUNA
)