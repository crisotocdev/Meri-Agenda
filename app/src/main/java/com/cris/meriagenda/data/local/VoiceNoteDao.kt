package com.cris.meriagenda.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.cris.meriagenda.data.model.VoiceNote
import kotlinx.coroutines.flow.Flow

/*
 * MERI AGENDA
 *
 * Administración de las notas de voz
 * almacenadas en Room.
 */

@Dao
interface VoiceNoteDao {

    /*
     * OBTENER GRABACIONES DE UNA TAREA
     */

    @Query("""
        SELECT * FROM voice_notes
        WHERE taskId = :taskId
        ORDER BY createdAt DESC, id DESC
    """)
    fun getVoiceNotesForTask(
        taskId: Long
    ): Flow<List<VoiceNote>>

    /*
     * OBTENER UNA GRABACIÓN
     */

    @Query("""
        SELECT * FROM voice_notes
        WHERE id = :voiceNoteId
        LIMIT 1
    """)
    suspend fun getVoiceNoteById(
        voiceNoteId: Long
    ): VoiceNote?

    /*
     * OBTENER TODOS LOS AUDIOS
     *
     * Útil para administrar almacenamiento
     * y detectar archivos sin referencias.
     */

    @Query("""
        SELECT * FROM voice_notes
    """)
    suspend fun getAllVoiceNotes(): List<VoiceNote>

    /*
     * OBTENER NOMBRES DE ARCHIVOS
     */

    @Query("""
        SELECT fileName FROM voice_notes
    """)
    suspend fun getAllFileNames(): List<String>

    /*
     * GUARDAR NUEVA GRABACIÓN
     */

    @Insert
    suspend fun insertVoiceNote(
        voiceNote: VoiceNote
    ): Long

    /*
     * RENOMBRAR GRABACIÓN
     */

    @Query("""
        UPDATE voice_notes
        SET title = :newTitle
        WHERE id = :voiceNoteId
    """)
    suspend fun renameVoiceNote(
        voiceNoteId: Long,
        newTitle: String
    )

    /*
     * ELIMINAR UNA GRABACIÓN
     */

    @Delete
    suspend fun deleteVoiceNote(
        voiceNote: VoiceNote
    )

    /*
     * CONTAR GRABACIONES
     */

    @Query("""
        SELECT COUNT(*) FROM voice_notes
        WHERE taskId = :taskId
    """)
    fun getVoiceNoteCount(
        taskId: Long
    ): Flow<Int>
}