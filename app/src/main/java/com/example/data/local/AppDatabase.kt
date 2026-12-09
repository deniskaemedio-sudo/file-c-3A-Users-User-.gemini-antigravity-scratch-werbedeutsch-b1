package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.example.data.model.CustomSectionEntity
import com.example.data.model.SectionWordCrossRef
import com.example.data.model.WordEntity

@Database(
    entities = [
        WordEntity::class,
        CustomSectionEntity::class,
        SectionWordCrossRef::class
    ],
    version = 6,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun wordDao(): WordDao
    abstract fun customSectionDao(): CustomSectionDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        /**
         * Non-destructive migration from v1 to v2:
         * Adds processStage (1..7), termTag (1..6), and imageSearchQuery columns,
         * and classifies all existing words without deleting data or losing progress.
         */
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE words ADD COLUMN processStage INTEGER NOT NULL DEFAULT 4")
                db.execSQL("ALTER TABLE words ADD COLUMN termTag TEXT NOT NULL DEFAULT 'MATERIAL'")
                db.execSQL("ALTER TABLE words ADD COLUMN imageSearchQuery TEXT NOT NULL DEFAULT ''")

                // 1) Generic fallback mapping from old category + wordType for any custom user words
                db.execSQL(
                    """
                    UPDATE words SET
                        processStage = CASE category
                            WHEN 'TOOLS' THEN 5
                            WHEN 'MATERIALS' THEN 4
                            WHEN 'EQUIPMENT' THEN 3
                            WHEN 'PRODUCTS' THEN 4
                            WHEN 'ELECTRICAL' THEN 4
                            WHEN 'PROCESSES' THEN 5
                            ELSE 4
                        END,
                        termTag = CASE
                            WHEN wordType = 'VERB' THEN 'ACTION'
                            WHEN category = 'TOOLS' THEN 'TOOL'
                            WHEN category = 'MATERIALS' THEN 'MATERIAL'
                            WHEN category = 'EQUIPMENT' THEN 'EQUIPMENT'
                            WHEN category = 'PRODUCTS' THEN 'PRODUCT'
                            WHEN category = 'ELECTRICAL' THEN 'PRODUCT'
                            WHEN category = 'PROCESSES' THEN 'ACTION'
                            ELSE 'MATERIAL'
                        END
                    """.trimIndent()
                )

                // 2) Exact mapping for the original 18 built-in Werbetechnik terms
                val exactMap = listOf(
                    Triple("ausmessen", 1, "ACTION"),
                    Triple("Schneideplotter", 3, "EQUIPMENT"),
                    Triple("Großformatdrucker", 3, "EQUIPMENT"),
                    Triple("Laminator", 3, "EQUIPMENT"),
                    Triple("Entgitterpinzette", 3, "TOOL"),
                    Triple("entgittern", 3, "ACTION"),
                    Triple("Übertragungsfolie", 3, "MATERIAL"),
                    Triple("Cuttermesser", 4, "TOOL"),
                    Triple("Acrylglas", 4, "MATERIAL"),
                    Triple("Alu-Verbundplatte", 4, "MATERIAL"),
                    Triple("Leuchtkasten", 4, "PRODUCT"),
                    Triple("Profilbuchstaben", 4, "PRODUCT"),
                    Triple("Banner", 4, "PRODUCT"),
                    Triple("LED-Modul", 4, "PRODUCT"),
                    Triple("Netzteil", 4, "PRODUCT"),
                    Triple("Rakel", 5, "TOOL"),
                    Triple("Heißluftpistole", 5, "TOOL"),
                    Triple("Selbstklebefolie", 5, "MATERIAL")
                )
                exactMap.forEach { (word, stage, tag) ->
                    db.execSQL(
                        "UPDATE words SET processStage = ?, termTag = ? WHERE LOWER(germanWord) = LOWER(?)",
                        arrayOf<Any>(stage, tag, word)
                    )
                }
            }
        }

        /**
         * Non-destructive migration from v2 to v3:
         * Adds disableAutoImage column while keeping all existing words and progress intact.
         */
        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE words ADD COLUMN disableAutoImage INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Non-destructive migration from v3 to v4:
         * Adds aiImageChecked column for AI Image Reranking without touching existing words or progress.
         */
        val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE words ADD COLUMN aiImageChecked INTEGER NOT NULL DEFAULT 0")
            }
        }

        /**
         * Non-destructive migration from v4 to v5:
         * Adds dynamic custom_sections and section_word_cross_ref tables while keeping
         * every existing word, progress metric, and user photo completely untouched.
         */
        val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `custom_sections` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `titleRu` TEXT NOT NULL,
                        `subtitleDe` TEXT NOT NULL,
                        `descriptionRu` TEXT NOT NULL,
                        `iconKey` TEXT NOT NULL,
                        `accentHex` TEXT NOT NULL,
                        `sourceTopic` TEXT NOT NULL,
                        `isAiGenerated` INTEGER NOT NULL,
                        `createdAt` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `section_word_cross_ref` (
                        `sectionId` INTEGER NOT NULL,
                        `wordId` INTEGER NOT NULL,
                        PRIMARY KEY(`sectionId`, `wordId`),
                        FOREIGN KEY(`sectionId`) REFERENCES `custom_sections`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE,
                        FOREIGN KEY(`wordId`) REFERENCES `words`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    "CREATE INDEX IF NOT EXISTS `index_section_word_cross_ref_wordId` ON `section_word_cross_ref` (`wordId`)"
                )
            }
        }

        /**
         * Non-destructive migration from v5 to v6:
         * Adds difficultyLevel column (BASIS / WERKSTATT / MEISTER) with a safe default so all
         * user custom words, photos, SRS progress, favorites, and settings are preserved intact.
         */
        val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE words ADD COLUMN difficultyLevel TEXT NOT NULL DEFAULT 'WERKSTATT'")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "werbedeutsch_b1.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5, MIGRATION_5_6)
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
