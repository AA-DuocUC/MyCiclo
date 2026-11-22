package com.example.myciclo.data.room

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        UsuarioEntity::class,
        RegistroDiarioEntity::class,
        EventoCicloEntity::class,
        GuiaEntity::class,
        FaqEntity::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun usuarioDao(): UsuarioDao
    abstract fun registroDiarioDao(): RegistroDiarioDao
    abstract fun eventoCicloDao(): EventoCicloDao
    abstract fun educacionDao(): EducacionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        // Agrega la tabla del calendario sin borrar usuarios ni registros existentes.
        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `eventos_ciclo` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `usuarioId` INTEGER NOT NULL,
                        `fecha` INTEGER NOT NULL,
                        `tipo` TEXT NOT NULL,
                        `nota` TEXT NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        // Agrega las tablas de contenido educativo (guías y FAQ) sin borrar nada existente.
        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `guias` (`id` INTEGER NOT NULL, `titulo` TEXT NOT NULL, " +
                        "`resumen` TEXT NOT NULL, `contenido` TEXT NOT NULL, `categoria` TEXT NOT NULL, " +
                        "PRIMARY KEY(`id`))"
                )
                db.execSQL(
                    "CREATE TABLE IF NOT EXISTS `faqs` (`id` INTEGER NOT NULL, `pregunta` TEXT NOT NULL, " +
                        "`respuesta` TEXT NOT NULL, PRIMARY KEY(`id`))"
                )
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_database_v2"
                )
                    .addMigrations(MIGRATION_4_5, MIGRATION_5_6)
                    .fallbackToDestructiveMigration()
                    .build()
                INSTANCE = instance
                instance
            }
        }
    }
}