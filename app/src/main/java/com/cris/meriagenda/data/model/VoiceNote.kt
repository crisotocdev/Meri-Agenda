package com.cris.meriagenda.data.model

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

/*
 * MERI AGENDA
 *
 * Entidad que representa una nota de voz
 * asociada a una tarea.
 */

@Entity(
    tableName = "voice_notes",

    foreignKeys = [
        ForeignKey(
            entity = Task::class,
            parentColumns = ["id"],
            childColumns = ["taskId"],
            onDelete = ForeignKey.CASCADE
        )
    ],

    indices = [
        Index(value = ["taskId"]),
        Index(
            value = ["fileName"],
            unique = true
        )
    ]
)
data class VoiceNote(

    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val taskId: Long,

    val title: String,

    val fileName: String,

    val durationMillis: Long,

    val createdAt: Long = System.currentTimeMillis()
)