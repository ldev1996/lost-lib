package com.lostlib.data.database

import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

val MIGRATION_1_2 = object : Migration(1, 2) {
    override fun migrate(db: SupportSQLiteDatabase) {
        db.execSQL(
            """
            CREATE VIRTUAL TABLE IF NOT EXISTS `media_fts`
            USING FTS4(
                `name` TEXT,
                `alias` TEXT,
                content=`medias`,
                tokenize=unicode61 `remove_diacritics=2`
            )
            """.trimIndent()
        )

        db.execSQL(
            "INSERT INTO `media_fts`(`media_fts`) VALUES('rebuild')"
        )
    }
}
