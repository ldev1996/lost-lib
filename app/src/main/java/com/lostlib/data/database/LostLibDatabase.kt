package com.lostlib.data.database

import androidx.room.Database
import androidx.room.RoomDatabase

import com.lostlib.data.database.dao.MediaDao
import com.lostlib.data.database.entity.MediaEntity

@Database(
    entities = [MediaEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LostLibDatabase : RoomDatabase() {
    abstract fun mediaDao(): MediaDao
}
