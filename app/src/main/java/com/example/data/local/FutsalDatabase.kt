package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.toArgbCompat
import com.example.ui.theme.BenchZebraStripe
import com.example.ui.theme.CourtWoodLight
import com.example.ui.theme.JerseyBenchRed
import com.example.ui.theme.JerseyFieldGreen
import com.example.ui.theme.JerseyGkGold
import com.example.ui.theme.LedGreen

@Database(
    entities = [
        MatchPlayerEntity::class,
        MatchStateEntity::class,
        GoalLogEntity::class,
        HomeGoalEventEntity::class,
        AttendancePlayerEntity::class,
        AttendanceRecordEntity::class,
        ContactEntity::class,
        TacticalSchemeEntity::class
    ],
    version = 11,
    exportSchema = false
)
abstract class FutsalDatabase : RoomDatabase() {
    abstract fun futsalDao(): FutsalDao

    companion object {
        @Volatile
        private var INSTANCE: FutsalDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN courtColorHex INTEGER NOT NULL DEFAULT ${CourtWoodLight.toArgbCompat()}")
                db.execSQL("ALTER TABLE match_state ADD COLUMN fieldJerseyColorHex INTEGER NOT NULL DEFAULT ${JerseyFieldGreen.toArgbCompat()}")
                db.execSQL("ALTER TABLE match_state ADD COLUMN gkJerseyColorHex INTEGER NOT NULL DEFAULT ${JerseyGkGold.toArgbCompat()}")
                db.execSQL("ALTER TABLE match_state ADD COLUMN benchJerseyColorHex INTEGER NOT NULL DEFAULT ${JerseyBenchRed.toArgbCompat()}")
                db.execSQL("ALTER TABLE match_state ADD COLUMN ledColorHex INTEGER NOT NULL DEFAULT ${LedGreen.toArgbCompat()}")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN isPlayingAway INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE match_state ADD COLUMN benchZebraColorHex INTEGER NOT NULL DEFAULT ${BenchZebraStripe.toArgbCompat()}")
                db.execSQL("ALTER TABLE match_state ADD COLUMN syncZebraWithBackground INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN jornada TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN matchDate TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE match_state ADD COLUMN scoreboardDesign TEXT NOT NULL DEFAULT 'LED_CLASSIC'")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS tactical_schemes (
                        id INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        title TEXT NOT NULL,
                        category TEXT NOT NULL,
                        notes TEXT NOT NULL,
                        filePath TEXT NOT NULL,
                        format TEXT NOT NULL,
                        originalBytes INTEGER NOT NULL,
                        compressedBytes INTEGER NOT NULL,
                        createdAt INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN showCourtAsList INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE match_state ADD COLUMN scoreboardTextFont TEXT NOT NULL DEFAULT 'SPACE_GROTESK'")
                db.execSQL("ALTER TABLE match_state ADD COLUMN scoreboardNumberFont TEXT NOT NULL DEFAULT 'JETBRAINS_MONO'")
                db.execSQL("ALTER TABLE match_state ADD COLUMN playerTextFont TEXT NOT NULL DEFAULT 'SPACE_GROTESK'")
                db.execSQL("ALTER TABLE match_state ADD COLUMN playerNumberFont TEXT NOT NULL DEFAULT 'SPACE_GROTESK'")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN tacticalFormation TEXT NOT NULL DEFAULT 'LOSANGO_1_2_1'")
            }
        }

        private val MIGRATION_8_9 = object : Migration(8, 9) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE match_state ADD COLUMN customFormation1 TEXT NOT NULL DEFAULT ''")
                db.execSQL("ALTER TABLE match_state ADD COLUMN customFormation2 TEXT NOT NULL DEFAULT ''")
            }
        }

        private val MIGRATION_9_10 = object : Migration(9, 10) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE attendance_players ADD COLUMN shiftLimitSec INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE match_players ADD COLUMN shiftLimitSec INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE match_players ADD COLUMN stintSec INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_10_11 = object : Migration(10, 11) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS attendance_records (
                        weekStartIso TEXT NOT NULL,
                        slot INTEGER NOT NULL,
                        dayIndex INTEGER NOT NULL,
                        markSymbol TEXT NOT NULL,
                        PRIMARY KEY(weekStartIso, slot, dayIndex)
                    )
                    """.trimIndent()
                )
            }
        }

        fun getInstance(context: Context): FutsalDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    FutsalDatabase::class.java,
                    "futsal_tatico_pro.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8,
                        MIGRATION_8_9,
                        MIGRATION_9_10,
                        MIGRATION_10_11
                    )
                    .build().also { INSTANCE = it }
            }
        }
    }
}
