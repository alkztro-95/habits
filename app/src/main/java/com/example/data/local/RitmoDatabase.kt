package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [HabitEntity::class, HabitCompletionEntity::class, HabitSlipEntity::class],
    version = 5,
    exportSchema = false
)
abstract class RitmoDatabase : RoomDatabase() {
    abstract fun habitDao(): HabitDao

    companion object {
        @Volatile
        private var INSTANCE: RitmoDatabase? = null

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `habit_slips` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `habitId` INTEGER NOT NULL,
                        `epochDay` INTEGER NOT NULL,
                        `timestampMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        FOREIGN KEY(`habitId`) REFERENCES `habits`(`id`) ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_habit_slips_habitId_epochDay` ON `habit_slips` (`habitId`, `epochDay`)"
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_habit_slips_epochDay` ON `habit_slips` (`epochDay`)"
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE `habit_completions` ADD COLUMN `binaryStatus` TEXT NOT NULL DEFAULT 'NONE'"
                )
                db.execSQL(
                    """
                    UPDATE `habit_completions`
                    SET `binaryStatus` = 'COMPLETED'
                    WHERE `completedCount` >= 1
                      AND `habitId` IN (SELECT `id` FROM `habits` WHERE `habitType` = 'BINARY')
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): RitmoDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    RitmoDatabase::class.java,
                    "ritmo_habits.db"
                )
                    .addMigrations(MIGRATION_3_4, MIGRATION_4_5)
                    .fallbackToDestructiveMigration(true)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
