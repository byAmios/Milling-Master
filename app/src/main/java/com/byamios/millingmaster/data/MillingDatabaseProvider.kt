package com.byamios.millingmaster.data

import android.content.Context
import androidx.room.Room

object MillingDatabaseProvider {
    @Volatile
    private var instance: MillingDatabase? = null

    fun get(context: Context): MillingDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MillingDatabase::class.java,
                "milling_master.db"
            ).build().also { instance = it }
        }
}
