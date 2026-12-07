package com.cris.meriagenda.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.cris.meriagenda.data.model.Task

@Database(
    entities = [Task::class],
    version = 4,
    exportSchema = false
)
@TypeConverters(TaskConverters::class)
abstract class TaskDatabase : RoomDatabase() {

    abstract fun taskDao(): TaskDao

    companion object {

        /*
         * MIGRACIÓN 1 -> 2
         *
         * Incorporación de tareas recurrentes.
         */

        private val MIGRATION_1_2 = object : Migration(1, 2) {

            override fun migrate(db: SupportSQLiteDatabase) {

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

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN " +
                            "nextOccurrenceGenerated INTEGER NOT NULL DEFAULT 0"
                )
            }
        }

        /*
         * MIGRACIÓN 3 -> 4
         *
         * Incorporación de notas adicionales.
         * Conserva todas las tareas existentes.
         */

        private val MIGRATION_3_4 = object : Migration(3, 4) {

            override fun migrate(db: SupportSQLiteDatabase) {

                db.execSQL(
                    "ALTER TABLE tasks ADD COLUMN " +
                            "notes TEXT NOT NULL DEFAULT ''"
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
                    MIGRATION_3_4
                ).build().also {

                    INSTANCE = it
                }
            }
        }
    }
}