package com.lostlib.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

import com.lostlib.data.database.dao.MediaDao
import com.lostlib.data.database.entity.*

@Database(
    entities = [
        MediaEntity::class,
        MediaFtsEntity::class
    ],
    version = 2,
    exportSchema = false
)
abstract class LostLibDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
}
