package com.example.examen_u2.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface FormDao {
    @Insert
    suspend fun insert(form: FormEntity)

    @Query("SELECT * FROM form ORDER BY id DESC")
    fun getAll(): Flow<List<FormEntity>>
}
