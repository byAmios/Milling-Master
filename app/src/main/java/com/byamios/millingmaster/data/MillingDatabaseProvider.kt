package com.byamios.millingmaster.data

import android.content.Context
import androidx.room.Room
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

object MillingDatabaseProvider {
    private val MIGRATION_1_2 = object : Migration(1, 2) {
        override fun migrate(db: SupportSQLiteDatabase) {
            db.execSQL("ALTER TABLE work_materials ADD COLUMN hardnessHB INTEGER")
        }
    }

    @Volatile
    private var instance: MillingDatabase? = null

    fun get(context: Context): MillingDatabase =
        instance ?: synchronized(this) {
            instance ?: Room.databaseBuilder(
                context.applicationContext,
                MillingDatabase::class.java,
                "milling_master.db"
            ).addMigrations(MIGRATION_1_2).build().also { instance = it }
        }
}
