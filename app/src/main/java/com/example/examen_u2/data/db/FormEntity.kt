package com.example.examen_u2.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "form")
data class FormEntity(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val name: String,
    val email: String,
    val phone: String
)
