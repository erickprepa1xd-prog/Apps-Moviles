package com.example.examen_u2.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import androidx.room.Room
import com.example.examen_u2.data.datastore.ThemePreferences
import com.example.examen_u2.data.db.AppDatabase
import com.example.examen_u2.data.db.FormEntity
import com.example.examen_u2.data.repository.MainRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val prefs = ThemePreferences(app)
    private val db = Room.databaseBuilder(app, AppDatabase::class.java, "form.db").build()
    private val repo = MainRepository(prefs, db.formDao())

    val isDark = repo.isDarkMode.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), false)
    val forms = repo.allForms.stateIn(viewModelScope, SharingStarted.WhileSubscribed(), emptyList())

    fun setTheme(isDark: Boolean) {
        viewModelScope.launch {
            repo.setDarkMode(isDark)
        }
    }

    fun saveForm(name: String, email: String, phone: String) {
        viewModelScope.launch {
            repo.saveForm(FormEntity(name = name, email = email, phone = phone))
        }
    }
}
