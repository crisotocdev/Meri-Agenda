package com.cris.meriagenda.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cris.meriagenda.data.model.Task
import com.cris.meriagenda.data.model.VoiceNote

@Database(
    entities = [
        Task::class,
        VoiceNote::class
    ],
    version = 5,
    exportSchema = false
)
@TypeConverters(TaskConverters::class)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    abstract fun voiceNoteDao(): VoiceNoteDao

    companion object {

        /*
         * MIGRACIÓN 1 -> 2
         *
         * Incorporación de tareas recurrentes.
         */

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN recurrence " +
                            "TEXT NOT NULL DEFAULT 'NINGUNA'"
                )
            }
        }

        /*
         * MIGRACIÓN 2 -> 3
         *
         * Control de ocurrencias duplicadas.
         */

        private val MIGRATION_2_3 = object : Migration(2, 3) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN " +
                            "nextOccurrenceGenerated " +
                            "INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /*
         * MIGRACIÓN 3 -> 4
         *
         * Incorporación de notas escritas.
         */

        private val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN " +
                            "notes TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        /*
         * MIGRACIÓN 4 -> 5
         *
         * Incorporación de notas de voz.
         */

        private val MIGRATION_4_5 = object : Migration(4, 5) {

            override fun migrate(
                db: SupportSQLiteDatabase
            ) {

                /*
                 * CREAR TABLA DE GRABACIONES
                 */

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS voice_notes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        taskId INTEGER NOT NULL,
                        title TEXT NOT NULL,
                        fileName TEXT NOT NULL,
                        durationMillis INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL,
                        FOREIGN KEY(taskId)
                            REFERENCES tasks(id)
                            ON UPDATE NO ACTION
                            ON DELETE CASCADE
                    )
                    """.trimIndent()
                )

                /*
                 * ÍNDICE DE TAREAS
                 */

                db.execSQL(
                    """
                    CREATE INDEX IF NOT EXISTS
                    index_voice_notes_taskId
                    ON voice_notes(taskId)
                    """.trimIndent()
                )

                /*
                 * ÍNDICE ÚNICO DE ARCHIVOS
                 */

                db.execSQL(
                    """
                    CREATE UNIQUE INDEX IF NOT EXISTS
                    index_voice_notes_fileName
                    ON voice_notes(fileName)
                    """.trimIndent()
                )
            }
        }

        /*
         * INSTANCIA ÚNICA DE LA BASE DE DATOS
         */

        @Volatile
        private var INSTANCE: TaskDatabase? = null

        fun getDatabase(
            context: Context
        ): TaskDatabase {

            return INSTANCE ?: synchronized(this) {

                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    TaskDatabase::class.java,
                    "meri_agenda_database"
                ).addMigrations(
                    MIGRATION_1_2,
                    MIGRATION_2_3,
                    MIGRATION_3_4,
                    MIGRATION_4_5
                ).build().also {

                    INSTANCE = it
                }
            }
        }
    }
}