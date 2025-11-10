package com.example.examen_u2.data.db

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(entities = [FormEntity::class], version = 1)
abstract class AppDatabase : RoomDatabase() {
    abstract fun formDao(): FormDao
}
