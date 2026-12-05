package com.lostlib.data.database.entity

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "medias")
data class MediaEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,

    val kind: String,
    val name: String,
    val coverUrl: String,
    val status: String,
    val rating: Int? = null,
    val alias: String? = null
)
