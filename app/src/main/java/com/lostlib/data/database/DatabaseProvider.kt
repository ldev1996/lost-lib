package com.lostlib.data.database

import android.content.Context
import androidx.room.Room

object DatabaseProvider {
    @Volatile
    private var instance: LostLibDatabase? = null

    fun getDatabase(context: Context): LostLibDatabase {
        return instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                LostLibDatabase::class.java,
                "lost_lib.db"
            )
                .addMigrations(MIGRATION_1_2)
                .build().also {
                    instance = it
                }
        }
    }
}
