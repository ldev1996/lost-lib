package com.lostlib.data.database.entity

import androidx.room.*

@Entity(tableName = "media_fts")
@Fts4(
    contentEntity = MediaEntity::class,
    tokenizer = FtsOptions.TOKENIZER_UNICODE61,
    tokenizerArgs = ["remove_diacritics=2"]
)
data class MediaFtsEntity(
    @PrimaryKey
    @ColumnInfo(name = "rowid")
    val rowId: Long,

    val name: String,
    val alias: String?
)
